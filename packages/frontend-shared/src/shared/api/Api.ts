import type { paths } from "./generated/schema";
import type { ApiRequest, HttpMethod, Transport } from "./ApiRequest";
import { IDEMPOTENCY_KEY_HEADER } from "./IdempotentTransport";

type Verb = "get" | "post" | "put" | "delete";

/** The paths of `docs/openapi.yaml` that have an operation for the verb. A typo in a path is a compile error. */
type PathsWith<V extends Verb> = {
    [P in keyof paths]: [NonNullable<paths[P][V]>] extends [never] ? never : P;
}[keyof paths];

type Operation<P extends keyof paths, V extends Verb> = NonNullable<paths[P][V]>;

type SuccessResponse<Op> = Op extends { responses: infer R }
    ? R[Extract<keyof R, 200 | 201 | 202 | 204>]
    : never;

/**
 * What the server answers with on success: the JSON the specification names, or nothing. An operation that
 * can succeed in more than one way (`200` with a body, `204` without) is the union of its answers, because
 * the check is made on each success response in turn.
 */
type ResponseBody<Op> = SuccessResponse<Op> extends infer Success
    ? Success extends { content: { "application/json": infer Body } }
        ? Body
        : undefined
    : never;

/** What `get` gives for a path. */
export type ApiGetAnswer<P extends PathsWith<"get">> = ResponseBody<Operation<P, "get">>;

/** What `post` or `trigger` gives for a path. */
export type ApiPostAnswer<P extends PathsWith<"post">> = ResponseBody<Operation<P, "post">>;

type RequestBody<Op> = Op extends { requestBody: { content: { "application/json": infer Body } } } ? Body : never;

export interface CallOptions {
    /** For a caller repeating its own intention, e.g. after the network dropped: the key of the first try. */
    readonly idempotencyKey?: string;
}

/** The values of the `{name}` segments of a path, which the operation requires and no other operation takes. */
type PathParams<Op> = Op extends { parameters: { path: infer Named extends Params } } ? Named : never;

/** What follows the path (and the body): the options, which must carry `params` for a path that has segments to fill. */
type Options<Op> = [PathParams<Op>] extends [never]
    ? [options?: CallOptions]
    : [options: CallOptions & { readonly params: PathParams<Op> }];

/** The query names the operation takes. An operation with none cannot be given a `query` at all. */
type QueryParams<Op> = Op extends { parameters: { query?: infer Named extends Query } } ? NonNullable<Named> : never;

/** What follows the path of a `GET`: `params` for a path that has segments to fill, and a `query` only for an operation that has one. */
type ReadOptions<Op> = [PathParams<Op>] extends [never]
    ? [QueryParams<Op>] extends [never]
        ? []
        : [options?: { readonly query?: QueryParams<Op> }]
    : [options: { readonly params: PathParams<Op>; readonly query?: QueryParams<Op> }];

type Params = Readonly<Record<string, string>>;
type Query = Readonly<Record<string, string | number | boolean | undefined>>;

type BodiedPostPaths = {
    [P in PathsWith<"post">]: [RequestBody<Operation<P, "post">>] extends [never] ? never : P;
}[PathsWith<"post">];

type BodilessPostPaths = Exclude<PathsWith<"post">, BodiedPostPaths>;

/**
 * What a feature holds to talk to the server: one method per HTTP verb, typed from the specification, and
 * nothing else. It builds a request and hands it to the chain of transports; what happens on the way
 * (keys, failures, an ended session) is not its business and not the feature's.
 */
export class Api {
    private readonly transport: Transport;

    public constructor(transport: Transport) {
        this.transport = transport;
    }

    public get<P extends PathsWith<"get">>(
        path: P,
        ...options: ReadOptions<Operation<P, "get">>
    ): Promise<ResponseBody<Operation<P, "get">>> {
        return this.call("GET", path, undefined, options[0]);
    }

    public post<P extends BodiedPostPaths>(
        path: P,
        body: RequestBody<Operation<P, "post">>,
        ...options: Options<Operation<P, "post">>
    ): Promise<ResponseBody<Operation<P, "post">>> {
        return this.call("POST", path, body, options[0]);
    }

    /** A `POST` that carries no body: the request is the intention. */
    public trigger<P extends BodilessPostPaths>(
        path: P,
        ...options: Options<Operation<P, "post">>
    ): Promise<ResponseBody<Operation<P, "post">>> {
        return this.call("POST", path, undefined, options[0]);
    }

    public put<P extends PathsWith<"put">>(
        path: P,
        body: RequestBody<Operation<P, "put">>,
        ...options: Options<Operation<P, "put">>
    ): Promise<ResponseBody<Operation<P, "put">>> {
        return this.call("PUT", path, body, options[0]);
    }

    public delete<P extends PathsWith<"delete">>(
        path: P,
        ...options: Options<Operation<P, "delete">>
    ): Promise<ResponseBody<Operation<P, "delete">>> {
        return this.call("DELETE", path, undefined, options[0]);
    }

    private async call<Body>(
        method: HttpMethod,
        path: string,
        body: unknown,
        options: (CallOptions & { readonly params?: Params; readonly query?: Query }) | undefined,
    ): Promise<Body> {
        const request: ApiRequest = {
            method,
            path: Api.queried(Api.filled(path, options?.params ?? {}), options?.query ?? {}),
            ...(body !== undefined ? { body } : {}),
            headers: options?.idempotencyKey !== undefined ? { [IDEMPOTENCY_KEY_HEADER]: options.idempotencyKey } : {},
        };
        return (await this.transport.send(request)).body as Body;
    }

    /** Appends the names that have a value, escaped, as the query of the path. A name left `undefined` is not sent. */
    private static queried(path: string, query: Query): string {
        const search = new URLSearchParams();
        for (const [name, value] of Object.entries(query)) {
            if (value !== undefined) {
                search.append(name, String(value));
            }
        }
        const text = search.toString();
        return text === "" ? path : `${path}?${text}`;
    }

    /** Puts each value, escaped, where the specification's path has its `{name}`. A segment nobody gave a value is a bug, not a request. */
    private static filled(path: string, params: Params): string {
        return path.replace(/\{(\w+)\}/g, (_segment, name: string) => {
            const value = params[name];
            if (value === undefined) {
                throw new Error(`The path ${path} needs a value for {${name}}.`);
            }
            return encodeURIComponent(value);
        });
    }
}
