/**
 * Generated from docs/openapi.yaml by scripts/generate-api-types.mjs. Do not edit: run `pnpm run api:generate`.
 */

export interface paths {
    "/health": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Aggregate health, for a human or an alert
         * @description Always answers 200: it is informational, and a 503 here would look to a monitor like the
         *     endpoint itself being down. The meaning is in the body.
         *
         *     Without the service token the body is `HealthSummary` — one field. With it, `HealthDetail`
         *     adds `ready` and the per-check breakdown. Dependency names describe what the system is
         *     built from, which is why an anonymous caller does not get them (ADR-055).
         */
        get: operations["healthAggregate"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/health/live": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Is the process alive
         * @description Consults no dependency, by construction — the handler is not given the reporter. A liveness
         *     probe that checked a dependency would turn that dependency's outage into a restart loop of
         *     a healthy process.
         *
         *     Answers 200 with `{"status":"up"}` whenever it answers at all. A dead process does not
         *     answer, which is the signal.
         */
        get: operations["healthLive"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/health/ready": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Should traffic come here
         * @description Readiness follows `required_for_readiness` on each check rather than the aggregate status,
         *     so a `degraded` application answers **200**: an unavailable optional dependency must not
         *     close the part of the product that does not need it.
         *
         *     503 rather than 500 when unready — "not now, try later" is the statement being made.
         */
        get: operations["healthReady"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/google-sign-in": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Start signing in with Google
         * @description Begins an attempt and answers where to send the browser. The attempt's secret travels in the
         *     `__Host-attempt` cookie set on this response: `HttpOnly`, `Secure`, `Path=/`, `SameSite=Lax`.
         *     Every sign-in starts as a login; a person Google turns out not to know is moved to a
         *     registration when they come back.
         *
         *     A response that sets a cookie is never stored for a repeat of its `Idempotency-Key`; a repeat
         *     is answered `409` without `Retry-After`.
         */
        post: operations["signInWithGoogle"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/google-step-up": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Start confirming a dangerous act with Google
         * @description Begins a confirmation and answers where to send the browser, exactly as `POST /google-sign-in`
         *     does, with the attempt's secret in the same `__Host-attempt` cookie. It is public because it only
         *     begins an attempt, which proves nothing by itself. It counts only when a signed-in person takes it
         *     with `POST /step-ups`.
         *
         *     When Google sends the browser back the redirect goes to `/step-up/continue`, never to the
         *     pages of a sign-in, and a Google account this application does not know is turned back instead
         *     of becoming a registration.
         *
         *     A response that sets a cookie is never stored for a repeat of its `Idempotency-Key`; a repeat
         *     is answered `409` without `Retry-After`.
         */
        post: operations["stepUpWithGoogle"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/google-return": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Where Google sends the browser back to
         * @description The one address registered with Google as the redirect URI. Reached by a redirect, so it never
         *     answers with an error document: every outcome is a `302` to a page of the application, and
         *     nothing in the request chooses which.
         *
         *     - a person with an account who was signing in: `/login/continue`
         *     - a person confirming a dangerous act (`POST /google-step-up`): `/step-up/continue`
         *     - a new person: `/welcome`, with a new `__Host-attempt` cookie for their registration
         *     - anyone else: `/login?problem=<reason>`, the cookie cleared. Reasons: `restart`, `expired`,
         *       `cancelled`, `refused`, `email-unverified`, `unavailable`.
         */
        get: operations["signInReturnFromGoogle"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/welcome": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * What the welcome form starts from
         * @description The name and address Google gave the person registering, to prefill the form. Never cached.
         *     `404` when the browser has no registration to finish: no cookie, one that expired, or one
         *     already used.
         */
        get: operations["showWelcome"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/registration": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Finish the welcome form
         * @description Creates the account of the person registering, with the name they chose, if they agreed to the
         *     privacy policy. Submitting twice finds the same account. Registering grants no access: the
         *     sign-in it completes waits to be redeemed for a session.
         *
         *     `422` names the field: `agreed` (`consent-required`) or `name` (`name-invalid`). `404` when the
         *     browser has no registration to finish.
         */
        post: operations["register"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/sign-in": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Where a sign-in or a confirmation stands
         * @description What the attempt named by the `__Host-attempt` cookie waits for, so the page can show the next step:
         *     a code from the authenticator, a recovery code, nothing more (it is `complete` and is redeemed with
         *     `POST /sessions` or taken with `POST /step-ups`), or that it is over. Answers from the policy in force
         *     and the account as they are now. Never cached. `404` when the browser has no sign-in or confirmation:
         *     no cookie, one that expired, or one already used (ADR-093).
         */
        get: operations["showSignIn"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/second-factor-codes": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Answer the second step of a sign-in
         * @description Gives the attempt named by the `__Host-attempt` cookie a code from the person's authenticator, or a
         *     recovery code, when `GET /sign-in` says it waits for one (ADR-093). What is proved is only recorded
         *     on the attempt; redeeming it for a session, or taking it as a fresh proof, is the next request.
         *     A recovery code is spent, and spending one retires the TOTP seed. Typing a recovery code ignores
         *     case, dashes and spaces.
         *
         *     - `204` a code from the authenticator was right.
         *     - `200` a recovery code was right; `recovery_codes_remaining` counts what is left.
         *     - `422` the answer was wrong (`code` is `wrong-code`). `Retry-After` says how long the next answer is
         *       not looked at, once a pause applies. Five wrong answers end the attempt, and the account has a
         *       count of its own that outlives any one attempt: it is a pause that grows to five minutes, never a
         *       lockout.
         *     - `429` a pause is running and the answer was not even checked; `Retry-After` is the time left.
         *     - `410` there is no sign-in to answer: none was begun, it ran out, or its last wrong answer ended it.
         *       The person starts again.
         *     - `409` nothing more is wanted from this attempt, or another request changed it first; ask where it
         *       stands with `GET /sign-in`.
         *     - `400` `kind` is not `totp` or `recovery_code`.
         */
        post: operations["answerSecondFactor"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/second-factor": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * What the signed-in person has set up as a second factor
         * @description `off` (nothing, or a set-up begun and not confirmed), `active`, or `retired`: the seed stopped
         *     working because a recovery code was spent, and only the remaining recovery codes do until the person
         *     turns TOTP on again. `recovery_codes_remaining` counts the codes still unspent. Never cached.
         */
        get: operations["showSecondFactor"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/totp-enrollments": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Begin turning TOTP on
         * @description Makes a new seed and tells it once, as text to type and as the `otpauth://` address a QR code carries.
         *     Nothing is protected until the first code is typed (`POST /totp-confirmations`); beginning again
         *     starts over with another seed. `409` when TOTP is already on: it is turned off first.
         *
         *     A dangerous act: it asks for a recent proof of who the person is (ADR-092), since a second factor set
         *     up by somebody else locks the owner out. A person whose last proof is older is answered `403` with the
         *     problem type `step-up-required`, and goes on after `POST /step-ups`.
         *
         *     The answer carries the seed, so it is never stored for a repeat of its `Idempotency-Key`; a repeat is
         *     answered `409` without `Retry-After`. Never cached.
         */
        post: operations["beginTotp"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/totp-confirmations": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Type the first code, which turns TOTP on
         * @description The first code the authenticator shows. A right one makes the enrolment active and tells ten recovery
         *     codes, once, replacing any set the person had. `422` when the code was wrong (`code` is `wrong-code`);
         *     the set-up stays waiting and no limit applies, since whoever began it already knows the seed. `409`
         *     when nothing was begun or TOTP is already on.
         *
         *     It needs only a signed-in person: the code is itself the proof of holding the seed. The answer carries
         *     the recovery codes, so it is never stored for a repeat of its `Idempotency-Key`. Never cached.
         */
        post: operations["confirmTotp"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/totp-enrollment": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        /**
         * Turn TOTP off
         * @description Removes the seed, whatever its standing, and the recovery codes with it. `409` when there is nothing
         *     to remove.
         *
         *     A dangerous act: it asks for a recent proof of who the person is (ADR-092). A person whose last
         *     proof is older is answered `403` with the problem type `step-up-required`, and goes on after
         *     `POST /step-ups`.
         */
        delete: operations["disableTotp"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/recovery-codes": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Ask for ten new recovery codes
         * @description Replaces every recovery code the person had, spent or not, and tells the new ones once. `409` unless
         *     TOTP is active.
         *
         *     A dangerous act: it asks for a recent proof of who the person is (ADR-092). A person whose last
         *     proof is older is answered `403` with the problem type `step-up-required`, and goes on after
         *     `POST /step-ups`.
         *
         *     The answer carries the codes, so it is never stored for a repeat of its `Idempotency-Key`. Never cached.
         */
        post: operations["regenerateRecoveryCodes"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/sessions": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Exchange a completed sign-in for a session
         * @description Public: the person asking is not signed in yet. What they hold instead is the cookie of a sign-in
         *     that is complete, and it is exchanged once. The answer sets `__Host-session` and takes
         *     `__Host-attempt` away.
         *
         *     `404` when there is nothing complete to exchange: no cookie, one that expired, one already
         *     exchanged, or a sign-in that is not finished (a registration waiting for its form). A response
         *     that sets a cookie is never replayed for a repeated `Idempotency-Key`, so a repeat is told `409`
         *     without `Retry-After`: the work was carried out, so read the current state instead.
         */
        post: operations["openSession"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/step-ups": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Prove who you are again, for a dangerous act
         * @description For a signed-in person, including one whose last proof has gone stale: this is how they get a
         *     fresh one. Takes the finished confirmation named by the `__Host-attempt` cookie (see
         *     `POST /google-step-up`) and moves the time of the last proof on the session the browser presents.
         *     The session is the same one: its secret does not change and it does not live longer.
         *
         *     - `401` no session, or one that has ended.
         *     - `403` the confirmation was another person's. It is spent all the same, and the session is
         *       unchanged. The page starts again.
         *     - `409` there is no finished confirmation to take: no cookie, one that expired, one already
         *       taken, or one still waiting for a code.
         *
         *     A response that sets a cookie is never replayed for a repeated `Idempotency-Key`.
         */
        post: operations["confirmStepUp"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/session": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        /**
         * Sign out
         * @description Public, so that a person whose session has already ended can still clear their cookie. Forgets the
         *     session the browser presents and tells the browser to forget its cookie. Always `204`: a session
         *     that was good, one that had ended and none at all all end the same way, with the person signed out.
         */
        delete: operations["signOut"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/me": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Who the signed-in person is
         * @description Never cached. `401` `sign-in-required` when no session is presented; `401` `session-expired` when
         *     the session has ended or names an account that no longer exists.
         */
        get: operations["whoAmI"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/security-activity": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * The signed-in person's security journal
         * @description Their entries, the newest first, thirty at a time. A page that has more after it carries `next`,
         *     which is passed back as `before` to ask for the following page; the last page has none.
         *     `400` when `before` is not a positive whole number, which is all a cursor is: the position after which to continue. Nobody's entries but the signed-in person's are
         *     ever shown, and nothing here lets them change one. Never cached.
         *
         *     A device is the one the entry happened on, as it was then: renaming or signing out a device later
         *     does not change what the journal says. An entry has no device when the session it came from began
         *     before the journal existed.
         */
        get: operations["showSecurityActivity"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/security-activity-summary": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * How much of the signed-in person's security journal needs their attention, over thirty days
         * @description The number of entries in the last thirty days that the journal calls notable, which is the number
         *     the person would want to be told about as it happened. A count only: no entry, no device, no city.
         *     Nobody's count but the signed-in person's is ever shown. Never cached.
         */
        get: operations["showSecurityActivitySummary"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/devices": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * The devices the person is signed in on
         * @description The live sessions of the signed-in person, the most recently used first, the one asking marked
         *     `current`. A session past its lifetimes under the policy in force is not listed. Never cached.
         *
         *     A browser says its kind and its system and no more, so two of a person's browsers on the same
         *     system look alike; `PUT /device-names/{id}` lets them tell the devices apart.
         */
        get: operations["listDevices"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/device/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        /**
         * Sign out on one device
         * @description Ends the session `id`, which `GET /devices` lists. It may be the one asking, which is then the same
         *     as signing out here. `404` when `id` is not a session of the signed-in person: one that never was,
         *     one that has ended, a stranger's and a value that is not an id all answer alike.
         *
         *     A dangerous act: it asks for a recent proof of who the person is (ADR-092). A person whose last
         *     proof is older is answered `403` with the problem type `step-up-required`, and goes on after
         *     `POST /step-ups`.
         */
        delete: operations["signOutOnDevice"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/device-names/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        /**
         * Give a device a name
         * @description Names the session `id` of the signed-in person. Naming twice leaves the last name. `422` names the
         *     field: `name` (`name-invalid`). `404` as for `DELETE /device/{id}`.
         */
        put: operations["nameDevice"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/other-devices": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        /**
         * Sign out everywhere but here
         * @description Ends every session of the signed-in person except the one asking. `204` whether there was
         *     another session or not.
         *
         *     A dangerous act: it asks for a recent proof of who the person is (ADR-092). A person whose last
         *     proof is older is answered `403` with the problem type `step-up-required`, and goes on after
         *     `POST /step-ups`.
         */
        delete: operations["signOutOnOtherDevices"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/policy-history": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * The versions of the sign-in policy of one purpose
         * @description Every version kept for `purpose` (`registration`, `login`, `admin_login`, `step_up`), newest first, with who
         *     made it and why, and which one is in force and since when (ADR-098). A version a migration made has no
         *     `made_by` and no `comment`. Never cached.
         *
         *     Served on the administrators' site only: on the application's own site the route does not exist (`404`).
         *     Only an administrator may read it (`403` otherwise), and the right is checked again on every request.
         *     `422` names the field: `purpose` (`unknown`).
         */
        get: operations["listPolicyVersions"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/policy-versions": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Keep a new version of a sign-in policy
         * @description Keeps the policy as the next version of its purpose. It changes nothing for anyone until it is put in
         *     force with `POST /policy-activations`. The author is the signed-in administrator.
         *
         *     The bounds are in the code, and a version outside them is not kept: `422` lists every error at once, each
         *     with its `field` and a `code`, and a `detail` in words fit to show.
         *
         *     | field | code | when |
         *     |---|---|---|
         *     | `purpose` | `unknown` | the word names no purpose |
         *     | `steps[i].accepts` | `empty` | step `i` (counting from 0) accepts no factor |
         *     | `steps` | `nothing-identifies-the-account` | no step applies to everyone with no setup, such as Google, so the account is never learned |
         *     | `steps` | `below-the-floor` | a purpose that always demanded a second factor would stop demanding it |
         *     | `steps` | `would-lock-people-out` | a step demands a second factor from everyone, for a purpose other than `admin_login`, where a person without one could not sign in to set it up |
         *     | `attempt_lifetime_millis`, `max_failures`, `first_delay_millis` | `out-of-bounds` | outside the range the code sets |
         *     | `comment` | `comment-invalid` | empty, longer than 500 characters or with a control character once trimmed |
         *
         *     Served on the administrators' site only, to an administrator only.
         */
        post: operations["addPolicyVersion"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/policy-previews": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * What putting a kept policy version in force would do
         * @description For the kept version `number` of `purpose`: how many people the purpose applies to and how many of them
         *     could not get to the end of a sign-in under it. The same for a new version and for a rollback; there is no
         *     draft on the server. Writes nothing. Never cached.
         *
         *     `404` when no such version is kept, and for a `number` that is missing or is not a whole number. `422`
         *     names the field: `purpose` (`unknown`). Served on the administrators' site only, to an administrator only.
         */
        get: operations["previewPolicyVersion"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/policy-activations": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Put a kept policy version in force
         * @description Makes the version `number` of `purpose` the one that judges every step from now on, including a sign-in
         *     already begun (ADR-078), and records who did it and why. Putting an earlier version in force is the
         *     rollback.
         *
         *     A dangerous act: it asks for a recent proof of who the person is (ADR-092). A person whose last proof is
         *     older is answered `403` with the problem type `step-up-required`, and goes on after `POST /step-ups`.
         *
         *     - `404` no such version is kept.
         *     - `422` names the field: `purpose` (`unknown`), `comment` (`comment-invalid`), and `number`
         *       (`would-lock-out-every-administrator`) when the version is for `admin_login` and no administrator could
         *       get to the end of it. It is `422` and not `409`: the request is well formed and the data it names is what
         *       is wrong, as for a version outside the bounds.
         *
         *     Served on the administrators' site only, to an administrator only.
         */
        post: operations["activatePolicyVersion"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/lifetime-history": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * The versions of the session lifetimes of one kind of client
         * @description Every version kept for `client` (`browser`, `admin`), newest first, with who made it and why, and which
         *     one is in force and since when (ADR-098). A version a migration made has no `made_by` and no `comment`.
         *     Never cached.
         *
         *     Served on the administrators' site only, to an administrator only. `422` names the field: `client`
         *     (`unknown`).
         */
        get: operations["listLifetimeVersions"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/lifetime-versions": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Keep a new version of the session lifetimes
         * @description Keeps the lifetimes as the next version of their client. It changes nothing for anyone until it is put in
         *     force with `POST /lifetime-activations`. The author is the signed-in administrator.
         *
         *     `422` lists every error at once, each with its `field` and a `code`.
         *
         *     | field | code | when |
         *     |---|---|---|
         *     | `client` | `unknown` | the word names no kind of client |
         *     | `idle_millis`, `freshness_millis` | `out-of-bounds` | outside the range the code sets |
         *     | `absolute_millis` | `out-of-bounds` | longer than the code allows |
         *     | `absolute_millis` | `below-idle` | shorter than `idle_millis`, so the idle limit could never be reached |
         *     | `comment` | `comment-invalid` | empty, longer than 500 characters or with a control character once trimmed |
         *
         *     Served on the administrators' site only, to an administrator only.
         */
        post: operations["addLifetimeVersion"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/lifetime-previews": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * What putting a kept lifetimes version in force would do
         * @description For the kept version `number` of `client`: how many sessions of that kind of client are live now, and how
         *     many of them the version would end at once (a session past a limit of the version stops working at the
         *     next request). Sessions that are over already are in neither count. Writes nothing. Never cached.
         *
         *     `404` when no such version is kept, and for a `number` that is missing or is not a whole number. `422`
         *     names the field: `client` (`unknown`). Served on the administrators' site only, to an administrator only.
         */
        get: operations["previewLifetimeVersion"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/lifetime-activations": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Put a kept lifetimes version in force
         * @description Makes the version `number` of `client` the one every session of that kind of client is judged by from the
         *     next request, and records who did it and why. Putting an earlier version in force is the rollback. There is
         *     no bound that can lock people out: a session that is ended by a tighter version is signed in again.
         *
         *     A dangerous act: it asks for a recent proof of who the person is (ADR-092). A person whose last proof is
         *     older is answered `403` with the problem type `step-up-required`, and goes on after `POST /step-ups`.
         *
         *     - `404` no such version is kept.
         *     - `422` names the field: `client` (`unknown`), `comment` (`comment-invalid`).
         *
         *     Served on the administrators' site only, to an administrator only.
         */
        post: operations["activateLifetimeVersion"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/words": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Tell something about your work
         * @description The one way in for what a person says (spec `extract_facts@1`). The words are kept first and never
         *     changed; then the model lists claims, and the backend keeps only those whose fragments are exact
         *     substrings of the words, whose figures are written in those fragments, and whose skills the catalog
         *     lists. The words are sent to the model as a JSON string, never as instructions.
         *
         *     `story` adds to a story already begun; absent begins a new one. `400` for empty words, `404` for a
         *     story that is not the person's, `503` when the model is unavailable and `429` when today's token
         *     allowance is spent (the words are kept in both cases).
         */
        post: operations["tell"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/corrections": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Correct one fact in your own words
         * @description Spec `correct_fact@1`. The old fact stays, marked as replaced by the new one. `409` when the
         *     correction quotes nothing of the new words, so nothing changed; `404` for a story or fact that is
         *     not the person's.
         */
        post: operations["correctFact"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/stories": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /** Your stories, the newest first */
        get: operations["showStories"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/home": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * The one next step, and the route to the goal
         * @description Chosen by rules, 0 tokens. `step`: `tell_first` (nothing told yet), `set_goal`, `finish_story`
         *     (`subject` is the story, `detail` the slot to ask about), `close_gap` (`subject` is the skill),
         *     `keep_going`. Never a vacancy to apply to (ADR-040).
         */
        get: operations["showHome"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/goal": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        /**
         * Choose the role you are heading for
         * @description `404` when the catalog has no such role track.
         */
        put: operations["setGoal"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/resume": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * A résumé selected from your own facts
         * @description Only facts the person said they did themselves, results first, at most five a place. Every bullet
         *     traces back to a quote of their words. 0 tokens.
         */
        get: operations["showResume"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/model-providers": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * The model providers, the one in use, and the last 30 days of cost
         * @description Served on the administrators' site only (`404` elsewhere); `403` for anyone who is not an administrator.
         *     Answers with the whole screen as it is after the change. Never cached.
         */
        get: operations["showModelProviders"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/model-provider/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        /**
         * Add a model provider, or change one
         * @description Served on the administrators' site only (`404` elsewhere); `403` for anyone who is not an administrator.
         *     Answers with the whole screen as it is after the change. Never cached.
         */
        put: operations["saveModelProvider"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/model-provider-removal/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        post?: never;
        /**
         * Remove a model provider and its key
         * @description Served on the administrators' site only (`404` elsewhere); `403` for anyone who is not an administrator.
         *     Answers with the whole screen as it is after the change. Never cached.
         */
        delete: operations["removeModelProvider"];
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/active-model-provider": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        /**
         * Choose the provider every model call goes to from now on
         * @description Served on the administrators' site only (`404` elsewhere); `403` for anyone who is not an administrator.
         *     Answers with the whole screen as it is after the change. Never cached.
         */
        put: operations["chooseModelProvider"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/job-search-preferences": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * The job the person is looking for
         * @description Empty lists and no salary for a person who saved nothing. Only shown: nothing here suggests a vacancy.
         */
        get: operations["showJobSearchPreferences"];
        /**
         * Replace the job the person is looking for
         * @description Replaces what was kept, as a whole. A refusal keeps nothing and names each field it refuses in `errors`:
         *     `salary_from_cents` (`out_of_range`) when it is below 1 or above 1 000 000 000 cents; `regions` and
         *     `positions` (`too_many`) when a list has more than 20 items, and (`too_long`) when an item has more than
         *     100 characters.
         */
        put: operations["saveJobSearchPreferences"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/resume-contact-details": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * The contact details for the résumé header
         * @description Only the fields the person filled in are present. Nothing is suggested from them.
         */
        get: operations["showResumeContactDetails"];
        /**
         * Replace the contact details for the résumé header
         * @description Replaces what was kept, as a whole. A field left out is kept empty. A refusal keeps nothing and names each
         *     field it refuses in `errors`: `email` (`not_an_email`) when it has no `@`; `phone` (`cannot_be_read`) when the
         *     number cannot be read or is not valid, or has an extension; any field (`too_long`) when it is longer than 200
         *     characters. A phone number is kept in E.164 (`+12065550100`); one without a country code is read as American.
         */
        put: operations["saveResumeContactDetails"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/vacancies": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Save a vacancy from its text or from its link
         * @description Keeps the vacancy a person pasted, or the vacancy on the page a person gave as one web address. The same text sent
         *     again is answered with the identifier it already has and `already_saved: true`, and nothing is written.
         *
         *     `400` for nothing given. `422` for a text longer than the backend keeps, or for a page that cannot be read.
         */
        post: operations["saveVacancy"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/vacancy-requirement-extractions/{vacancy}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Read the requirements of a saved vacancy
         * @description Asks the model once for the employer and the requirements of the vacancy, and keeps only the requirements whose
         *     phrase is found word for word in the vacancy text. A vacancy that already has requirements is answered without
         *     the model. `404` for a vacancy that is not the person's, `422` when no requirement holds in the text, `503` when
         *     the model is unavailable and `429` when today's allowance is spent. The vacancy stays saved in each case.
         */
        post: operations["extractVacancyRequirements"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/vacancy/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /** One saved vacancy with its requirements */
        get: operations["showVacancy"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/vacancy-comparisons/{vacancy}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Compare a vacancy with what you have told about your work
         * @description Opens the comparison of the vacancy with the experience of the person, and is called when the vacancy is opened
         *     and before a résumé is built. The model is asked only when something changed since the stored comparison was made:
         *     a fact, a workplace or its dates, or a topic declared missing. When nothing changed, the stored comparison is
         *     counted, and nothing is asked of the model and nothing is written. Every requirement still open is weighed in one
         *     call, however many things changed.
         *
         *     `404` for a vacancy that is not the person's. `409` when the vacancy has no requirements, or the person has told
         *     nothing about their work. `503` when the model is unavailable and `429` when today's allowance is spent: in both
         *     the stored comparison stays as it was.
         */
        post: operations["openVacancyComparison"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/vacancy-comparison/{vacancy}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * The stored comparison of a vacancy
         * @description Reads what the last comparison stored and never asks the model. `outdated: true` means the experience changed
         *     after that comparison was made; `POST /vacancy-comparisons/{vacancy}` refreshes it.
         *
         *     `404` for a vacancy that is not the person's, and for one that has not been compared yet.
         */
        get: operations["showVacancyComparison"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/requirement-answers/{requirement}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Answer the question about a requirement the experience does not show
         * @description Keeps the words the person says about the requirement, and weighs them with every requirement of the vacancy that is
         *     still open, so one answer may close others. Words that hold no fact are kept and the question stays open. When a new
         *     fact has no company, the answer carries `question` with `detail` `company`; the person answers it through
         *     `POST /experience-entries` with `answering_detail` and `answering_entry_id` taken from it.
         *
         *     `400` for blank words. `422` for words that are too long, or a way of sending words that is not known. `404` for a
         *     requirement the person's vacancy does not have, or one that was never compared. `503` when the model is unavailable
         *     and `429` when today's allowance is spent: in both the words are kept and the requirement stays open.
         */
        post: operations["answerRequirementQuestion"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/requirement-declines/{requirement}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Say that you have no experience of a requirement
         * @description Declares the topic of the requirement missing and marks the requirement as never had, so it is not asked about again
         *     for a vacancy with the same topic. No model is asked.
         *
         *     `404` for a requirement the vacancy does not have, or of a vacancy that is not the person's.
         */
        post: operations["declineRequirementQuestion"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/job-applications": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * The applications of the person, in three groups
         * @description Groups: `needs_action` (interview, offer, silent, not sent; the interview first, then offer, silent and not sent),
         *     `awaiting_reply` (sent) and `closed` (rejected). Inside each group the most recent change comes first, and inside
         *     `needs_action` the status comes before that. `total` counts all of a group, `items` only the first shown.
         *     `needsAction`, `awaiting` and `closed` say how many to show; a missing or unreadable number, or one below 1, shows
         *     5, and one above 200 shows 200. An empty `company` is no filter. Never cached.
         */
        get: operations["listJobApplications"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/job-application/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * One application with its history
         * @description The history is newest first. `404` for an application that is not the person's. Never cached.
         */
        get: operations["showJobApplication"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/job-application-status/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        /**
         * Move an application to another status
         * @description Answers with the application as it now stands. Marking a sent application as sent again, while the employer has
         *     been silent, starts its two weeks again; any other repeat of the status writes nothing. `422` for a status that is
         *     none of the six, `404` for an application that is not the person's. Never cached.
         */
        put: operations["changeJobApplicationStatus"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/job-application-interview/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        /**
         * Set the interview of an application
         * @description The status does not change. `422` for a zone the platform does not know, `400` for a time that cannot be read,
         *     `404` for an application that is not the person's. Never cached.
         */
        put: operations["scheduleJobInterview"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/job-application-company/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        /**
         * Type the company of an application
         * @description A blank company removes the typed one, and the company of the vacancy shows again. The company of the vacancy is
         *     never overwritten. `422` for a name longer than 200 characters, `404` for an application that is not the person's.
         *     Never cached.
         */
        put: operations["changeJobApplicationCompany"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/experience-entries": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Tell something about your work
         * @description Keeps the words and the facts that quote them, filed under the workplaces the words name, and answers with the
         *     facts that are new and at most one question. An answer to that question sends back its `detail` as
         *     `answering_detail`, its `entry_id` as `answering_entry_id` and, when it has one, its `workplace_id`.
         *
         *     `400` for blank words. `422` for words that are too long, or an unknown channel or question. `404` for a
         *     workplace or an entry that is not the person's. `503` when the model is unavailable and `429` when today's
         *     allowance is spent: in both the words are saved.
         */
        post: operations["recordWorkExperience"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/experience-fact-corrections": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Correct a fact in your own words
         * @description Replaces the fact with one that quotes the new words. The old fact is kept as replaced.
         *
         *     `400` for blank words, `422` for words that are too long, `404` for a fact that is not a live fact of the
         *     person, `409` when nothing in the words changes it. `503` when the model is unavailable and `429` when today's
         *     allowance is spent: in both the words are saved.
         */
        post: operations["correctExperienceFact"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/work-experience": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Everything you have told about your work
         * @description Workplaces come latest start first, those with no known start last. Facts come in the order they were said.
         */
        get: operations["showWorkExperience"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/workplace-experience/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /** Your own words behind one workplace */
        get: operations["showWorkplaceExperience"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/speech-recognition-configuration": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Which speech recognition the client uses
         * @description The client asks here instead of choosing by itself. Today the browser recognizes the speech; the backend does not
         *     yet. Nothing is stored for the person.
         */
        get: operations["showSpeechRecognitionConfiguration"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/resumes": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Build the résumé of a vacancy from your experience
         * @description Builds the résumé of the vacancy from the facts the comparison selected. The model writes the lines; a fact the
         *     model does not write gets a templated line. Rebuilding keeps the lines the person edited, and a refusal keeps
         *     nothing.
         *
         *     `404` for a vacancy that is not the person's. `409` when the vacancy was never compared or the comparison is
         *     outdated, when open questions remain, when the experience holds nothing to show, or when the résumé is frozen.
         *     `503` when the model cannot write it, and `429` when today's allowance is spent.
         */
        post: operations["buildTailoredResume"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/tailored-resume/{vacancy}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * The résumé of a vacancy as it is kept
         * @description Only reads. A frozen résumé is shown as it was sent. `404` when no résumé was built for the vacancy yet.
         */
        get: operations["showTailoredResume"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/resume-line/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        /**
         * Replace the text of one line of the résumé
         * @description Keeps the text when every number and every known name in it is in the facts of the person. Otherwise
         *     `saved` is false, `unconfirmed` names what must be confirmed first, and nothing is kept.
         *
         *     `400` for blank text, `422` for text longer than 250 characters, `404` for a line the person does not have, and
         *     `409` when the résumé is frozen.
         */
        put: operations["editTailoredResumeLine"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/resume-line-rewrites/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Rewrite one line of the résumé by an instruction
         * @description The model rewrites the line by the instruction, and the result is kept under the same rule as an edit. `503`
         *     when the model cannot answer and `429` when today's allowance is spent: the line is kept as it was.
         */
        post: operations["rewriteTailoredResumeLine"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/resume-line-confirmations/{id}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        put?: never;
        /**
         * Keep the words as new experience and save the line with them
         * @description The words are kept as new experience and the line is saved with the facts they gave. Words that give no new fact
         *     are refused with `409`. When the model fails the words are kept as not yet read, and the line does not change.
         *
         *     `400` for blank text, `422` for text longer than 250 characters, `404` for a line the person does not have, `409`
         *     when the résumé is frozen, `503` when the model cannot answer and `429` when today's allowance is spent.
         */
        post: operations["confirmTailoredResumeLine"];
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/resume-template/{vacancy}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        get?: never;
        /**
         * Choose the layout of the résumé
         * @description Answers with the key of the template chosen. `422` for a template that is not known, `404` when no résumé was
         *     built for the vacancy yet, and `409` when the résumé is frozen.
         */
        put: operations["chooseTailoredResumeTemplate"];
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
    "/resume-file/{vacancy}": {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        /**
         * Download the résumé of a vacancy as a file
         * @description Makes the file on each request; nothing is kept. A sent résumé is downloaded as it was sent, with its copy. The
         *     file is an attachment named after the person. It is sent with `Cache-Control: no-store` and
         *     `X-Content-Type-Options: nosniff`. A PDF is read back before it is sent, so a file whose text cannot be found is
         *     never handed out.
         *
         *     `404` when no résumé was built for the vacancy yet, or the vacancy is not the person's. `422` for a format that
         *     is not known. `503` when the file cannot be made right now; try again later.
         */
        get: operations["downloadTailoredResumeFile"];
        put?: never;
        post?: never;
        delete?: never;
        options?: never;
        head?: never;
        patch?: never;
        trace?: never;
    };
}
export type webhooks = Record<string, never>;
export interface components {
    schemas: {
        TailoredResume: {
            headline: string;
            skills: string[];
            sections: components["schemas"]["TailoredResumeSection"][];
            templates: components["schemas"]["TailoredResumeTemplateChoice"][];
            /** @description True once the application was sent. Nothing of the résumé can change after that. */
            frozen: boolean;
        };
        TailoredResumeSection: {
            /** Format: uuid */
            id: string;
            heading: string;
            period: string;
            lines: components["schemas"]["TailoredResumeLine"][];
        };
        TailoredResumeLine: {
            /** Format: uuid */
            id: string;
            text: string;
            /**
             * @description How the line was written. A line that was edited by the person is never rewritten by the model.
             * @enum {string}
             */
            style: "verbatim" | "rewritten_by_model" | "templated" | "edited_by_person";
            sources: components["schemas"]["TailoredResumeSource"][];
        };
        TailoredResumeSource: {
            /** @description The person's own words the line rests on. */
            quote: string;
            /** Format: date-time */
            said_at: string;
        };
        TailoredResumeTemplateChoice: {
            /** @enum {string} */
            name: "accent" | "plain" | "compact";
            /** @description True only for the plain template, which applicant tracking systems read reliably. */
            suits_ats: boolean;
            chosen: boolean;
        };
        TailoredResumeLineChange: {
            saved: boolean;
            /** @description Only when saved is true: the line as it is kept now. */
            line?: components["schemas"]["TailoredResumeLine"];
            /** @description The numbers and known names the text says that no fact gives. Empty when saved is true. */
            unconfirmed: string[];
        };
        TailoredResumeChosenTemplate: {
            /** @enum {string} */
            template: "accent" | "plain" | "compact";
        };
        TailoredResumeBuildRequest: {
            /**
             * Format: uuid
             * @description The vacancy whose résumé is built.
             */
            vacancy_id: string;
        };
        TailoredResumeLineTextRequest: {
            text: string;
        };
        TailoredResumeLineInstructionRequest: {
            instruction: string;
        };
        TailoredResumeTemplateRequest: {
            /** @enum {string} */
            template: "accent" | "plain" | "compact";
        };
        ModelProviders: {
            providers: components["schemas"]["ModelProvider"][];
            costs: components["schemas"]["ModelCost"][];
        };
        ModelProvider: {
            /** Format: uuid */
            id: string;
            name: string;
            /** @enum {string} */
            kind: "anthropic" | "openai_compatible";
            base_url?: string | null;
            /** @description The key's last characters, like …a1b2. The key itself is never sent back. */
            key_hint: string;
            /** @description The model for fast calls, like gpt-5-mini. */
            fast: string;
            careful: string;
            /** @description US dollars per million input tokens. */
            price_in: number;
            /** @description US dollars per million output tokens. */
            price_out: number;
            active: boolean;
        };
        ModelProviderSent: {
            name: string;
            /** @enum {string} */
            kind: "anthropic" | "openai_compatible";
            /** @description Required for openai_compatible, like https://openrouter.ai/api/v1. */
            base_url?: string | null;
            /** @description Required for a new provider; absent or empty keeps the key kept. */
            key?: string | null;
            fast: string;
            careful: string;
            price_in: number;
            price_out: number;
        };
        ModelCost: {
            provider: string;
            model: string;
            spec: string;
            calls: number;
            /** @description Calls answered from the memo, for nothing. */
            remembered: number;
            tokens_in: number;
            tokens_out: number;
            dollars: number;
        };
        Telling: {
            /** @description What the person said, as typed or transcribed. */
            words: string;
            /**
             * Format: uuid
             * @description The story this adds to; absent for a new one.
             */
            story?: string;
        };
        Correction: {
            /** Format: uuid */
            story: string;
            /** Format: uuid */
            fact: string;
            words: string;
        };
        Stories: {
            stories: components["schemas"]["Story"][];
        };
        Story: {
            /** Format: uuid */
            id: string;
            title?: string | null;
            company?: string | null;
            position?: string | null;
            /** @description YYYY or YYYY-MM */
            started?: string | null;
            ended?: string | null;
            /** @enum {string} */
            state: "open" | "strong" | "closed";
            /** @description The slot to ask about next. */
            missing?: string | null;
            facts: components["schemas"]["Fact"][];
        };
        Fact: {
            /** Format: uuid */
            id: string;
            /** @enum {string} */
            kind: "context" | "action" | "decision" | "outcome" | "scale" | "people" | "learning";
            /** @description One English sentence. */
            text: string;
            figures: number[];
            technologies: string[];
            /** @description Catalog skill slugs. */
            skills: string[];
            /** @description The person did it themselves, not the team. */
            mine: boolean;
            /** @description Exact fragments of the person's words. */
            quotes: string[];
        };
        Home: {
            /** @enum {string} */
            step: "tell_first" | "set_goal" | "finish_story" | "close_gap" | "keep_going";
            subject?: string | null;
            detail?: string | null;
            goal?: string | null;
            goalName?: string | null;
            stories: number;
            route: components["schemas"]["Stop"][];
            /** @description The role tracks a goal may be chosen from. */
            roles: {
                slug: string;
                name: string;
            }[];
        };
        Stop: {
            skill: string;
            name: string;
            importance: number;
            /** @enum {string} */
            level: "confirmed" | "growing" | "gap";
            evidence: number;
        };
        Goal: {
            /** @description A role track slug of the catalog, like staff-android. */
            role: string;
        };
        JobSearchPreferences: {
            /**
             * Format: int64
             * @description The yearly salary wanted, in cents of a dollar. Absent when none was given.
             */
            salary_from_cents?: number;
            regions: string[];
            positions: string[];
        };
        SpeechRecognitionConfiguration: {
            /**
             * @description Who turns the voice into text.
             * @enum {string}
             */
            kind: "built_into_browser" | "through_backend";
            /** @description Recognition languages, such as ru-RU. */
            languages: string[];
            /** @description Where the browser sends the audio. Present only for through_backend. */
            upload_path?: string;
            /** @description The audio type the backend takes. Present only for through_backend. */
            audio_content_type?: string;
            /** @description The longest recording the backend takes. Present only for through_backend. */
            maximum_seconds?: number;
        };
        ResumeContactDetails: {
            /** @description The full name as it is written in a résumé header. */
            name?: string;
            /** @description A mail address; it must contain an @ sign. */
            email?: string;
            phone?: string;
            city?: string;
            address?: string;
            /** @description A GitHub profile address or user name. */
            github?: string;
            /** @description A LinkedIn profile address. */
            linkedin?: string;
        };
        SaveVacancyRequest: {
            /** @description The vacancy text, or the one web address the vacancy is at. */
            text_or_link: string;
        };
        SavedVacancy: {
            /** Format: uuid */
            vacancy_id: string;
            /** @description True when the same text was already kept for the account. */
            already_saved: boolean;
        };
        Vacancy: {
            /** Format: uuid */
            id: string;
            /** @description The employer, when the text names one. */
            company?: string;
            /** @description The job title, when the text names one. */
            position?: string;
            /** @description The web address the vacancy was read from, when it was given as one. */
            link?: string;
            text: string;
            /** Format: date-time */
            added_at: string;
            requirements: components["schemas"]["VacancyRequirement"][];
        };
        VacancyRequirement: {
            /** Format: uuid */
            id: string;
            /** @description Copied exactly from the vacancy text, which it equals between start and end. */
            phrase: string;
            start: number;
            end: number;
            summary: string;
            /** @enum {string} */
            priority: "required" | "nice_to_have";
        };
        VacancyComparisonCount: {
            /** @description The employer of the vacancy, when the text names one. */
            company?: string;
            /** @description The job title of the vacancy, when the text names one. */
            position?: string;
            /** @description Required requirements the experience covers. */
            closed: number;
            /** @description Required requirements of the vacancy. Nice-to-have ones are not counted. */
            total: number;
            /** @description Required requirements still waiting for an answer. */
            open_questions: number;
        };
        VacancyComparisonScreen: {
            company?: string;
            position?: string;
            closed: number;
            total: number;
            open_questions: number;
            /** @description True when the experience changed after this comparison was made. Refresh it with POST. */
            outdated: boolean;
            rows: components["schemas"]["ComparisonRow"][];
            next_question?: components["schemas"]["RequirementQuestion"];
            /** @description Only in the answer to a requirement question: the question about a new fact with no company. */
            question?: components["schemas"]["RequirementFollowUpQuestion"];
        };
        ComparisonRow: {
            /** Format: uuid */
            requirement_id: string;
            /** @enum {string} */
            column: "required_covered" | "required_missing" | "nice_to_have";
            summary: string;
            /** @enum {string} */
            level: "present" | "partial" | "missing" | "never_had";
            /** @description The quote of the first fact that proves the requirement. Absent without one. */
            evidence?: string;
            /** @description Where the phrase starts in the vacancy text. */
            start: number;
            /** @description Where the phrase ends in the vacancy text. */
            end: number;
        };
        RequirementQuestion: {
            /** Format: uuid */
            requirement_id: string;
            /** @description The requirement, as the vacancy says it. */
            phrase: string;
            /** @description Which question this is among the open required requirements. */
            number: number;
            /** @description How many required requirements are open or were answered so far. */
            total: number;
        };
        RequirementFollowUpQuestion: {
            /** @enum {string} */
            detail: "company";
            text: string;
            /** Format: uuid */
            entry_id: string;
        };
        RequirementAnswerRequest: {
            /**
             * Format: uuid
             * @description The vacancy the requirement belongs to.
             */
            vacancy_id: string;
            words: string;
            /** @description How the words came in. Without it the words are a requirement answer. */
            channel?: components["schemas"]["ExperienceInputChannel"];
        };
        RequirementDeclineRequest: {
            /**
             * Format: uuid
             * @description The vacancy the requirement belongs to.
             */
            vacancy_id: string;
        };
        ChangeJobApplicationStatusRequest: {
            /** @enum {string} */
            status: "not_sent" | "sent" | "interview" | "offer" | "rejected" | "silent";
        };
        ScheduleJobInterviewRequest: {
            /**
             * Format: date-time
             * @description The moment of the interview, ISO 8601 with an offset.
             */
            at: string;
            /** @description The IANA name of the zone the person named, such as Europe/Kyiv. */
            zone: string;
        };
        ChangeJobApplicationCompanyRequest: {
            /** @description The company the person typed. Blank removes it. */
            company: string;
        };
        JobApplicationSummary: {
            /** Format: uuid */
            id: string;
            /** Format: uuid */
            vacancy_id: string;
            /** @description The company the person typed, else the one the vacancy names. */
            company?: string;
            /** @description The job title the vacancy names, when it names one. */
            position?: string;
            /**
             * @description The status the person sees: `silent` for a sent application that has waited two weeks.
             * @enum {string}
             */
            status: "not_sent" | "sent" | "interview" | "offer" | "rejected" | "silent";
            /** Format: date-time */
            interview_at?: string;
            interview_zone?: string;
            has_resume: boolean;
            /**
             * Format: date-time
             * @description When the status last changed.
             */
            changed_at: string;
        };
        JobApplicationGroup: {
            /** @enum {string} */
            group: "needs_action" | "awaiting_reply" | "closed";
            total: number;
            items: components["schemas"]["JobApplicationSummary"][];
        };
        JobApplicationList: {
            groups: components["schemas"]["JobApplicationGroup"][];
        };
        JobApplicationHistoryLine: {
            /** @enum {string} */
            kind: "vacancy_added" | "resume_built" | "status_changed" | "interview_scheduled";
            /** @enum {string} */
            status?: "not_sent" | "sent" | "interview" | "offer" | "rejected" | "silent";
            /** Format: date-time */
            at: string;
            /**
             * Format: date-time
             * @description Set only on an interview_scheduled line.
             */
            interview_at?: string;
            /** @description Set only on an interview_scheduled line. */
            interview_zone?: string;
        };
        JobApplicationDetails: {
            /** Format: uuid */
            id: string;
            /** Format: uuid */
            vacancy_id: string;
            company?: string;
            position?: string;
            /** @enum {string} */
            status: "not_sent" | "sent" | "interview" | "offer" | "rejected" | "silent";
            /** Format: date-time */
            interview_at?: string;
            interview_zone?: string;
            has_resume: boolean;
            /** Format: date-time */
            changed_at: string;
            /** @description Newest line first. */
            history: components["schemas"]["JobApplicationHistoryLine"][];
        };
        /** @enum {string} */
        ExperienceInputChannel: "voice" | "typed" | "document_import" | "requirement_answer" | "fact_correction" | "resume_line_edit";
        /** @enum {string} */
        ExperienceDetail: "company" | "period" | "personal_contribution" | "measurable_outcome";
        RecordWorkExperienceRequest: {
            words: string;
            channel: components["schemas"]["ExperienceInputChannel"];
            answering_detail?: components["schemas"]["ExperienceDetail"];
            /**
             * Format: uuid
             * @description The workplace open or asked about. A place the words name wins over it.
             */
            workplace_id?: string;
            /**
             * Format: uuid
             * @description The entry the answered question was about.
             */
            answering_entry_id?: string;
        };
        RecordedWorkExperience: {
            /** @description Only the facts that are new. */
            facts: components["schemas"]["ExperienceFact"][];
            question?: components["schemas"]["FollowUpQuestion"];
        };
        FollowUpQuestion: {
            detail: components["schemas"]["ExperienceDetail"];
            text: string;
            /** Format: uuid */
            entry_id: string;
            /** Format: uuid */
            workplace_id?: string;
        };
        ExperienceFact: {
            /** Format: uuid */
            id: string;
            /** @enum {string} */
            category: "workplace" | "project" | "technology" | "result" | "mentoring" | "documentation";
            /** @description The person's own words, character for character. */
            quote: string;
            /** Format: date-time */
            said_at: string;
            channel: components["schemas"]["ExperienceInputChannel"];
        };
        CorrectExperienceFactRequest: {
            /** Format: uuid */
            fact_id: string;
            words: string;
        };
        WorkExperience: {
            workplaces: components["schemas"]["Workplace"][];
            without_workplace: components["schemas"]["ExperienceFact"][];
        };
        Workplace: {
            /** Format: uuid */
            id: string;
            company?: string;
            position?: string;
            /** @description YYYY-MM, or YYYY when only the year is known */
            started_month?: string;
            /** @description YYYY-MM, or YYYY when only the year is known */
            ended_month?: string;
            facts: components["schemas"]["ExperienceFact"][];
        };
        WorkplaceExperience: {
            entries: components["schemas"]["ExperienceEntry"][];
        };
        ExperienceEntry: {
            /** Format: uuid */
            id: string;
            /** Format: date-time */
            said_at: string;
            channel: components["schemas"]["ExperienceInputChannel"];
            words: string;
            highlights: components["schemas"]["TextHighlight"][];
        };
        TextHighlight: {
            start: number;
            end: number;
        };
        Resume: {
            skills: string[];
            roles: components["schemas"]["ResumeRole"][];
        };
        ResumeRole: {
            company?: string | null;
            position?: string | null;
            period?: string | null;
            bullets: string[];
        };
        /**
         * @description Three states, not two. `degraded` means working with something missing — the distinction
         *     exists so that an unavailable optional dependency does not read as an outage.
         * @enum {string}
         */
        HealthStatus: "up" | "degraded" | "down";
        /**
         * @description What an unauthorised caller gets. One field, and a separate schema from `HealthDetail`
         *     rather than a filtered view of it: a shape with one field cannot leak a second.
         */
        HealthSummary: {
            status: components["schemas"]["HealthStatus"];
        };
        HealthDetail: {
            status: components["schemas"]["HealthStatus"];
            /**
             * @description Kept although it is derivable from the checks, because the derivation is not obvious —
             *     a `down` optional dependency leaves the application ready — and making a reader redo
             *     that logic invites getting it wrong.
             */
            ready: boolean;
            checks: components["schemas"]["HealthChecked"][];
        };
        HealthChecked: {
            /**
             * @description Stable across releases, because alert rules reference it.
             * @example database
             * @example schema
             */
            name: string;
            status: components["schemas"]["HealthStatus"];
            /** @description Whole milliseconds, so an alert threshold reads `3` rather than `0.003`. */
            took_ms: number;
            cause?: components["schemas"]["HealthCause"];
        };
        /**
         * @description Why a check is not `up`, discriminated by `kind` — not `type`, because `threw` already has
         *     a field of that name and §11.6 spends `type` on a problem URI.
         *
         *     Two internal causes have no representation here at all: an aggregate over ailing
         *     dependencies, and a schema behind the code. Both name what the system is made of, and
         *     ADR-055 withholds that from every answer including an authorised one.
         */
        HealthCause: components["schemas"]["CauseRefused"] | components["schemas"]["CauseOverran"] | components["schemas"]["CauseThrew"];
        CauseRefused: {
            /**
             * @description discriminator enum property added by openapi-typescript
             * @enum {string}
             */
            kind: "refused";
            /** @description The check's own words. The one cause whose text we write rather than a library. */
            says: string;
        };
        CauseOverran: {
            /**
             * @description discriminator enum property added by openapi-typescript
             * @enum {string}
             */
            kind: "overran";
            /** @description The bound the check did not answer inside. */
            bound_ms: number;
        };
        CauseThrew: {
            /**
             * @description discriminator enum property added by openapi-typescript
             * @enum {string}
             */
            kind: "threw";
            /**
             * @description The exception's type and nothing else. A message carries hosts, ports and occasionally
             *     credentials (§17), so there is no field for one.
             * @example SQLException
             */
            type: string;
        };
        Problem: {
            /**
             * Format: uri
             * @description Stable identifier of the *kind* of failure, and the field a client branches on. It
             *     survives rewording of `title` and `detail`.
             *
             *     `about:blank` means what RFC 9457 section 4.2.1 says it means: the failure has no
             *     semantics beyond its status code, and `title` is that code's own phrase. It is what a
             *     status the server produced without reaching any endpoint carries — an unknown path, a
             *     method an endpoint does not accept. A client telling "no such resource" apart from "no
             *     such address" branches on this field, which is the reason it is not one value for both.
             * @example https://tallyvane.com/errors/validation-failed
             * @example https://tallyvane.com/errors/malformed-request
             * @example https://tallyvane.com/errors/internal
             * @example https://tallyvane.com/errors/gone
             * @example https://tallyvane.com/errors/slow-down
             * @example about:blank
             */
            type: string;
            /** @description The kind in human words, identical for every occurrence of one `type`. */
            title: string;
            /** @description Repeated in the body so the document stands alone when forwarded or logged. */
            status: number;
            /** @description This occurrence in human words. Never a driver's message. */
            detail?: string;
            /** @description Per-field detail for a validation failure; absent otherwise. */
            errors?: components["schemas"]["FieldError"][];
            /**
             * @description Added by the renderer, so it is on every problem body including a 500. The same id is
             *     in the `traceparent` header and on the log lines of that request.
             */
            trace_id?: string;
        };
        FieldError: {
            /** @description The name as the client sent it — `salary_min_cents`, not `salaryMinCents`. */
            field: string;
            /**
             * @description What is wrong, in a form a frontend can branch on. A free string on purpose: closing
             *     this set would put every module's validation vocabulary in the platform.
             * @example range.invalid
             * @example required
             */
            code: string;
        };
        SignInStarted: {
            /**
             * Format: uri
             * @description Google's sign-in page, with this attempt's `state`, `nonce` and PKCE challenge.
             */
            authorization_url: string;
        };
        SignInState: {
            /**
             * @description `awaiting` an answer from `factors`; `paused` as `awaiting`, but a pause is running (`retry_after`);
             *     `complete` everything wanted is proved; `restricted` everything is proved but the person must set
             *     up a factor first; `exhausted` the last wrong answer ended the attempt; `expired` it outlived its
             *     lifetime. The last two mean the person starts again.
             * @enum {string}
             */
            state: "awaiting" | "paused" | "complete" | "restricted" | "exhausted" | "expired";
            /** @description The kinds of answer wanted. Empty unless the state is `awaiting` or `paused`. */
            factors: ("totp" | "recovery_code")[];
            /** @description Seconds a `paused` attempt must still wait. */
            retry_after?: number;
        };
        SecondFactorCode: {
            /** @enum {string} */
            kind: "totp" | "recovery_code";
            /** @description Six digits from the authenticator, or a recovery code as it was written down. */
            code: string;
        };
        SecondFactorCodeAccepted: {
            recovery_codes_remaining: number;
        };
        SecondFactorState: {
            /** @enum {string} */
            standing: "off" | "active" | "retired";
            recovery_codes_remaining: number;
            /**
             * Format: date-time
             * @description When TOTP was turned on. Only an active one says it, and not when it was not kept.
             */
            turned_on_at?: string;
            /** @description How many recovery codes the set was given. Only an active one says it. */
            recovery_codes_total?: number;
        };
        TotpStarted: {
            /** @description The seed in base32, to type into an authenticator app. Told once. */
            key: string;
            /** @description The `otpauth://` address a QR code carries. Told once. */
            uri: string;
        };
        FirstCode: {
            /** @description The six digits the authenticator shows now. */
            code: string;
        };
        RecoveryCodesIssued: {
            /**
             * @description Ten codes such as `ABCDE-FGHJK`, each valid once. Told once, and kept only as digests: the person
             *     writes them down now.
             */
            recovery_codes: string[];
        };
        Welcomed: {
            /** @description The name Google has for the person, to be edited. */
            name: string;
            /** @description The address Google verified. Shown, not editable, because it is the one that was verified. */
            email: string;
        };
        Me: {
            /**
             * Format: uuid
             * @description The account.
             */
            id: string;
            /** @description The name the person is called by. */
            name: string;
        };
        Registering: {
            /** @description The name the person chose. 1 to 80 characters, no control characters. */
            name: string;
            /**
             * @description Whether the person agreed to the privacy policy. Without it nothing is created.
             * @default false
             */
            agreed: boolean;
        };
        SecurityActivity: {
            entries: components["schemas"]["SecurityEntry"][];
            /** @description The cursor of the next page. Absent on the last one. Opaque to a client. */
            next?: string;
        };
        SecurityEntry: {
            /**
             * @description What happened. A client branches on it.
             * @enum {string}
             */
            kind: "signed_in" | "totp_turned_on" | "totp_turned_off" | "recovery_code_spent" | "recovery_codes_reissued" | "other_devices_signed_out" | "guessing_stopped";
            /** Format: date-time */
            occurred_at: string;
            /** @description Where it happened, when that is known. A recovery code spent and a guess stopped happen before any session exists, so they have none. */
            device?: components["schemas"]["SecurityEntryDevice"];
            /**
             * @description Only on `signed_in`: the account had no earlier sign-in from the same browser, system and class
             *     (phone or not). A hint, not a protection: the name does not count, and a second browser of the same
             *     kind on the same system is not told apart.
             */
            first_from_device: boolean;
            /** @description How many recovery codes are left. Only on `recovery_code_spent`. */
            codes_left?: number;
        };
        SecurityActivitySummary: {
            /** @description How many notable entries the last `days` days hold. */
            notable_count: number;
            /** @description The length of the window the count covers, in days. Thirty. */
            days: number;
        };
        SecurityEntryDevice: {
            /** @enum {string} */
            browser: "chrome" | "edge" | "firefox" | "opera" | "safari" | "other";
            /** @enum {string} */
            platform: "windows" | "macos" | "linux" | "android" | "ios" | "chromeos" | "other";
            mobile: boolean;
            /** @description The name the person had given the device when it happened. Absent when they had given none. */
            name?: string;
            /** @description The city the sign-in came from, as the network named it. Absent when it named none. */
            city?: string;
        };
        Devices: {
            devices: components["schemas"]["Device"][];
        };
        Device: {
            /**
             * Format: uuid
             * @description The session. Names it for `DELETE /device/{id}` and `PUT /device-names/{id}`; it is not a secret.
             */
            id: string;
            /**
             * @description As far as the `User-Agent` of the request that began the session says.
             * @enum {string}
             */
            browser: "chrome" | "edge" | "firefox" | "opera" | "safari" | "other";
            /**
             * @description The system, as far as the `User-Agent` says. Not the machine.
             * @enum {string}
             */
            platform: "windows" | "macos" | "linux" | "android" | "ios" | "chromeos" | "other";
            /** @description A phone or a tablet. */
            mobile: boolean;
            /** @description What the person called the device. Absent until they do. */
            name?: string;
            /** @description The city the sign-in came from, as the network named it. Absent when it named none. */
            city?: string;
            /**
             * Format: date-time
             * @description When the person proved who they are.
             */
            signed_in_at: string;
            /**
             * Format: date-time
             * @description Kept to the minute.
             */
            last_active_at: string;
            /** @description Whether this is the session asking. */
            current: boolean;
        };
        DeviceNaming: {
            /** @description 1 to 60 characters once trimmed, no control characters. */
            name: string;
        };
        PolicyHistory: {
            purpose: string;
            /** @description Newest first. */
            versions: components["schemas"]["PolicyVersion"][];
        };
        PolicyVersion: {
            number: number;
            /**
             * Format: uuid
             * @description The account that made it. Absent for a version a migration made.
             */
            made_by?: string;
            /** Format: date-time */
            made_at: string;
            /** @description Why. Absent for a version a migration made. */
            comment?: string;
            /** @description Present on the one version that is in force, and on no other. */
            in_force?: components["schemas"]["InForce"];
            steps: components["schemas"]["PolicyStep"][];
            /**
             * Format: int64
             * @description How long a sign-in attempt stays open.
             */
            attempt_lifetime_millis: number;
            /** @description The wrong answers after which an attempt is over. */
            max_failures: number;
            /**
             * Format: int64
             * @description The pause after the first wrong answer; each next one doubles it.
             */
            first_delay_millis: number;
        };
        PolicyStep: {
            /** @description The step is satisfied by any one of these. */
            accepts: ("google" | "totp" | "recovery_code")[];
            /**
             * @description `when_enrolled` applies only to a person who has set one of the factors up. `always` applies to
             *     everyone.
             * @enum {string}
             */
            necessity: "always" | "when_enrolled";
        };
        InForce: {
            /** Format: date-time */
            since: string;
            /**
             * Format: uuid
             * @description Who put it in force. Absent for an activation a migration made.
             */
            by?: string;
            /** @description Why. Absent for an activation a migration made. */
            reason?: string;
        };
        PolicyProposal: {
            /** @enum {string} */
            purpose: "registration" | "login" | "admin_login" | "step_up";
            steps: components["schemas"]["PolicyStep"][];
            /** Format: int64 */
            attempt_lifetime_millis: number;
            max_failures: number;
            /** Format: int64 */
            first_delay_millis: number;
            /** @description Why, 1 to 500 characters once trimmed, no control characters. */
            comment: string;
        };
        PolicyVersionMade: {
            purpose: string;
            number: number;
        };
        PolicyPreview: {
            /** @description How many people the purpose applies to (all accounts, or the administrators for `admin_login`). */
            people: number;
            /** @description How many of them could not get to the end of a sign-in under the version. */
            cannot_pass: number;
        };
        PolicyActivation: {
            /** @enum {string} */
            purpose: "registration" | "login" | "admin_login" | "step_up";
            number: number;
            /** @description Why, 1 to 500 characters once trimmed, no control characters. */
            comment: string;
        };
        LifetimeHistory: {
            client: string;
            /** @description Newest first. */
            versions: components["schemas"]["LifetimeVersion"][];
        };
        LifetimeVersion: {
            number: number;
            /**
             * Format: uuid
             * @description The account that made it. Absent for a version a migration made.
             */
            made_by?: string;
            /** Format: date-time */
            made_at: string;
            /** @description Why. Absent for a version a migration made. */
            comment?: string;
            /** @description Present on the one version that is in force, and on no other. */
            in_force?: components["schemas"]["InForce"];
            /**
             * Format: int64
             * @description How long a session may go unused.
             */
            idle_millis: number;
            /**
             * Format: int64
             * @description How long a session may live, however much it is used.
             */
            absolute_millis: number;
            /**
             * Format: int64
             * @description How long a proof of who the person is stays fresh for a dangerous act.
             */
            freshness_millis: number;
        };
        LifetimeProposal: {
            /** @enum {string} */
            client: "browser" | "admin";
            /** Format: int64 */
            idle_millis: number;
            /** Format: int64 */
            absolute_millis: number;
            /** Format: int64 */
            freshness_millis: number;
            /** @description Why, 1 to 500 characters once trimmed, no control characters. */
            comment: string;
        };
        LifetimeVersionMade: {
            client: string;
            number: number;
        };
        LifetimePreview: {
            /** @description Sessions of the kind of client that are live now. */
            sessions: number;
            /** @description How many of them the version would end at once. */
            would_end: number;
        };
        LifetimeActivation: {
            /** @enum {string} */
            client: "browser" | "admin";
            number: number;
            /** @description Why, 1 to 500 characters once trimmed, no control characters. */
            comment: string;
        };
    };
    responses: {
        /**
         * @description Any failure, in one shape (§11.6, RFC 9457). A route never invents a status or a `type`:
         *     both come from a closed set in the platform, so a client can branch on `type` and expect
         *     it to stay put (ADR-062).
         *
         *     This includes the statuses the server produces before any endpoint is reached — an unknown
         *     path, a method an endpoint does not accept. Those carry `about:blank` and no `detail`, and
         *     they are not listed per operation below, because they are not any one operation's answer.
         */
        Problem: {
            headers: {
                traceparent: components["headers"]["Traceparent"];
                [name: string]: unknown;
            };
            content: {
                "application/problem+json": components["schemas"]["Problem"];
            };
        };
    };
    parameters: never;
    requestBodies: never;
    headers: {
        /**
         * @description `__Host-attempt=<secret>; Path=/; Secure; HttpOnly; SameSite=Lax; Max-Age=900`, or the same with
         *     `Max-Age=0` to make the browser forget it. `__Host-` makes the browser refuse it unless it is
         *     `Secure`, has `Path=/` and names no `Domain`.
         */
        AttemptCookie: string;
        /**
         * @description `__Host-session=<secret>; Path=/; Secure; HttpOnly; SameSite=Lax; Max-Age=7776000` when a session
         *     begins (the longest a session can be allowed to live, so a lifetime loosened later still reaches it),
         *     or the same with `Max-Age=0` to make the browser forget it. `__Host-` makes the browser refuse it
         *     unless it is `Secure`, has `Path=/` and names no `Domain`. A response that sets it also sets
         *     `__Host-attempt` with `Max-Age=0`.
         */
        SessionCookie: string;
        /**
         * @description Always `no-store`. Cloudflare sits in front of this application, and a 200 with no cache
         *     directives is a legitimate thing to cache — after which a cheerful "up" would outlive the
         *     truth.
         */
        NoStore: "no-store";
        /**
         * @description Whole seconds the person must wait before the next answer is looked at, rounded up and never fewer
         *     than one.
         */
        RetryAfter: number;
        /**
         * @description W3C Trace Context. Present on every response, including ones with no body. Quote it when
         *     reporting a problem: the same id is on the log lines of that request.
         */
        Traceparent: string;
    };
    pathItems: never;
}
export type $defs = Record<string, never>;
export interface operations {
    healthAggregate: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The aggregate. Shape depends on whether the service token was accepted. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["HealthSummary"] | components["schemas"]["HealthDetail"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    healthLive: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The process is answering. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["HealthSummary"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    healthReady: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Ready for traffic. May still be `degraded`. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["HealthSummary"];
                };
            };
            /** @description A dependency required for readiness is down. */
            503: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["HealthSummary"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    signInWithGoogle: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Where to send the browser. */
            200: {
                headers: {
                    "Set-Cookie": components["headers"]["AttemptCookie"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SignInStarted"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    stepUpWithGoogle: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Where to send the browser. */
            200: {
                headers: {
                    "Set-Cookie": components["headers"]["AttemptCookie"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SignInStarted"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    signInReturnFromGoogle: {
        parameters: {
            query?: {
                /** @description The authorization code. Absent when the person said no. */
                code?: string;
                /** @description The `state` this sign-in sent to Google, which must match. */
                state?: string;
                /** @description Google's reason when it sent no code. Not read; its absence of a code is the signal. */
                error?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description On to a page of the application. */
            302: {
                headers: {
                    Location?: string;
                    "Set-Cookie": components["headers"]["AttemptCookie"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content?: never;
            };
        };
    };
    showWelcome: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description What Google said. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Welcomed"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    register: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["Registering"];
            };
        };
        responses: {
            /** @description The account exists. */
            204: {
                headers: {
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content?: never;
            };
            default: components["responses"]["Problem"];
        };
    };
    showSignIn: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Where the attempt stands. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SignInState"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    answerSecondFactor: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["SecondFactorCode"];
            };
        };
        responses: {
            /** @description A recovery code was spent. */
            200: {
                headers: {
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SecondFactorCodeAccepted"];
                };
            };
            /** @description The code was right. */
            204: {
                headers: {
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content?: never;
            };
            /** @description The answer was wrong. */
            422: {
                headers: {
                    "Retry-After": components["headers"]["RetryAfter"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/problem+json": components["schemas"]["Problem"];
                };
            };
            /** @description A pause is running. */
            429: {
                headers: {
                    "Retry-After": components["headers"]["RetryAfter"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/problem+json": components["schemas"]["Problem"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showSecondFactor: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description What is set up. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SecondFactorState"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    beginTotp: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The seed, told once. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["TotpStarted"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    confirmTotp: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["FirstCode"];
            };
        };
        responses: {
            /** @description TOTP is on; the recovery codes, told once. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["RecoveryCodesIssued"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    disableTotp: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description TOTP is off. */
            204: {
                headers: {
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content?: never;
            };
            default: components["responses"]["Problem"];
        };
    };
    regenerateRecoveryCodes: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The new codes, told once. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["RecoveryCodesIssued"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    openSession: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The session exists, and the browser holds it. */
            204: {
                headers: {
                    "Set-Cookie": components["headers"]["SessionCookie"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content?: never;
            };
            default: components["responses"]["Problem"];
        };
    };
    confirmStepUp: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /**
             * @description The session counts the new proof. `__Host-attempt` is set with `Max-Age=0`, since the
             *     confirmation is spent.
             */
            204: {
                headers: {
                    "Set-Cookie": components["headers"]["AttemptCookie"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content?: never;
            };
            default: components["responses"]["Problem"];
        };
    };
    signOut: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The person is signed out. */
            204: {
                headers: {
                    "Set-Cookie": components["headers"]["SessionCookie"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content?: never;
            };
            default: components["responses"]["Problem"];
        };
    };
    whoAmI: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The account and the name the person is called by. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Me"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showSecurityActivity: {
        parameters: {
            query?: {
                /** @description The `next` of the page before, to continue after it. Absent for the newest entries. */
                before?: string;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The page. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SecurityActivity"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showSecurityActivitySummary: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The count. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SecurityActivitySummary"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    listDevices: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The devices. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Devices"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    signOutOnDevice: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The session has ended. */
            204: {
                headers: {
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content?: never;
            };
            default: components["responses"]["Problem"];
        };
    };
    nameDevice: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["DeviceNaming"];
            };
        };
        responses: {
            /** @description The device has the name. */
            204: {
                headers: {
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content?: never;
            };
            default: components["responses"]["Problem"];
        };
    };
    signOutOnOtherDevices: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Every other session has ended. */
            204: {
                headers: {
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content?: never;
            };
            default: components["responses"]["Problem"];
        };
    };
    listPolicyVersions: {
        parameters: {
            query: {
                purpose: "registration" | "login" | "admin_login" | "step_up";
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The versions. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["PolicyHistory"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    addPolicyVersion: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["PolicyProposal"];
            };
        };
        responses: {
            /** @description The version is kept, and is not in force. */
            201: {
                headers: {
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["PolicyVersionMade"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    previewPolicyVersion: {
        parameters: {
            query: {
                purpose: "registration" | "login" | "admin_login" | "step_up";
                number: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The consequences. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["PolicyPreview"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    activatePolicyVersion: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["PolicyActivation"];
            };
        };
        responses: {
            /** @description The version is in force. */
            204: {
                headers: {
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content?: never;
            };
            default: components["responses"]["Problem"];
        };
    };
    listLifetimeVersions: {
        parameters: {
            query: {
                client: "browser" | "admin";
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The versions. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["LifetimeHistory"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    addLifetimeVersion: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["LifetimeProposal"];
            };
        };
        responses: {
            /** @description The version is kept, and is not in force. */
            201: {
                headers: {
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["LifetimeVersionMade"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    previewLifetimeVersion: {
        parameters: {
            query: {
                client: "browser" | "admin";
                number: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The consequences. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["LifetimePreview"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    activateLifetimeVersion: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["LifetimeActivation"];
            };
        };
        responses: {
            /** @description The version is in force. */
            204: {
                headers: {
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content?: never;
            };
            default: components["responses"]["Problem"];
        };
    };
    tell: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["Telling"];
            };
        };
        responses: {
            /** @description The story after hearing the words. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Story"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    correctFact: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["Correction"];
            };
        };
        responses: {
            /** @description The story with the fact replaced. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Story"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showStories: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description Every story of the person, with its live facts and their quotes. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Stories"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showHome: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The home. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Home"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    setGoal: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["Goal"];
            };
        };
        responses: {
            /** @description The goal as kept. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Goal"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showResume: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The résumé. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Resume"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showModelProviders: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The providers (keys never shown, only their last characters) and the cost by provider, model and spec. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ModelProviders"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    saveModelProvider: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                /** @description Chosen by the client for a new provider, so a repeat is harmless. */
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ModelProviderSent"];
            };
        };
        responses: {
            /** @description The screen after saving. `400` names what is wrong; `409` when another provider has the name. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ModelProviders"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    removeModelProvider: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The screen after removing. `404` when there is no such provider. Its calls stay in the cost table. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ModelProviders"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    chooseModelProvider: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": {
                    /** Format: uuid */
                    id: string;
                };
            };
        };
        responses: {
            /** @description The screen after choosing. `404` when there is no such provider. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ModelProviders"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showJobSearchPreferences: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The job preferences as they are kept. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["JobSearchPreferences"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    saveJobSearchPreferences: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["JobSearchPreferences"];
            };
        };
        responses: {
            /** @description The job preferences as they are kept now. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["JobSearchPreferences"];
                };
            };
            /** @description A field is refused. Nothing was kept. */
            422: {
                headers: {
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/problem+json": components["schemas"]["Problem"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showResumeContactDetails: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The contact details as they are kept. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResumeContactDetails"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    saveResumeContactDetails: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ResumeContactDetails"];
            };
        };
        responses: {
            /** @description The contact details as they are kept now. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ResumeContactDetails"];
                };
            };
            /** @description A field is refused. Nothing was kept. */
            422: {
                headers: {
                    traceparent: components["headers"]["Traceparent"];
                    [name: string]: unknown;
                };
                content: {
                    "application/problem+json": components["schemas"]["Problem"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    saveVacancy: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["SaveVacancyRequest"];
            };
        };
        responses: {
            /** @description The same text was already kept for this account, and nothing was written. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SavedVacancy"];
                };
            };
            /** @description The vacancy was kept as a new one. */
            201: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SavedVacancy"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    extractVacancyRequirements: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                vacancy: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The vacancy with its requirements, read now or before. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Vacancy"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showVacancy: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The vacancy, with the requirements read from it so far. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["Vacancy"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    openVacancyComparison: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                vacancy: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The count of the comparison, whether it was made now or was stored. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["VacancyComparisonCount"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showVacancyComparison: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                vacancy: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The count, the rows of each requirement, and the next question to ask. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["VacancyComparisonScreen"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    answerRequirementQuestion: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                requirement: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["RequirementAnswerRequest"];
            };
        };
        responses: {
            /** @description The comparison as it stands now, and the follow-up question about a new fact, when one is owed. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["VacancyComparisonScreen"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    declineRequirementQuestion: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                requirement: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["RequirementDeclineRequest"];
            };
        };
        responses: {
            /** @description The comparison as it stands now. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["VacancyComparisonScreen"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    listJobApplications: {
        parameters: {
            query?: {
                /** @description A part of the company name, ignoring case. Matches the company the person typed when there is one. */
                company?: string;
                needsAction?: number;
                awaiting?: number;
                closed?: number;
            };
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The applications, in the three groups, empty ones included. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["JobApplicationList"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showJobApplication: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The application, with the status it shows now. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["JobApplicationDetails"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    changeJobApplicationStatus: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ChangeJobApplicationStatusRequest"];
            };
        };
        responses: {
            /** @description The application after the change. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["JobApplicationDetails"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    scheduleJobInterview: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ScheduleJobInterviewRequest"];
            };
        };
        responses: {
            /** @description The application with the interview set. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["JobApplicationDetails"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    changeJobApplicationCompany: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["ChangeJobApplicationCompanyRequest"];
            };
        };
        responses: {
            /** @description The application with the company as it now shows. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["JobApplicationDetails"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    recordWorkExperience: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["RecordWorkExperienceRequest"];
            };
        };
        responses: {
            /** @description The facts that are new, and the question to ask next, if any. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["RecordedWorkExperience"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    correctExperienceFact: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["CorrectExperienceFactRequest"];
            };
        };
        responses: {
            /** @description The fact that replaced the old one. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["ExperienceFact"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showWorkExperience: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The workplaces with their facts, and the facts that have no workplace. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["WorkExperience"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showWorkplaceExperience: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description What was said, with the places the facts of the workplace quote. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["WorkplaceExperience"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showSpeechRecognitionConfiguration: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The kind of recognition and its languages, and the upload fields when the backend recognizes the audio. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["SpeechRecognitionConfiguration"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    buildTailoredResume: {
        parameters: {
            query?: never;
            header?: never;
            path?: never;
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["TailoredResumeBuildRequest"];
            };
        };
        responses: {
            /** @description The résumé as it is kept now. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["TailoredResume"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    showTailoredResume: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                vacancy: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The résumé as it is kept. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["TailoredResume"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    editTailoredResumeLine: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["TailoredResumeLineTextRequest"];
            };
        };
        responses: {
            /** @description The answer about the change, kept or not. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["TailoredResumeLineChange"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    rewriteTailoredResumeLine: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["TailoredResumeLineInstructionRequest"];
            };
        };
        responses: {
            /** @description The answer about the rewrite, kept or not. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["TailoredResumeLineChange"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    confirmTailoredResumeLine: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                id: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["TailoredResumeLineTextRequest"];
            };
        };
        responses: {
            /** @description The line as it is kept now. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["TailoredResumeLineChange"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    chooseTailoredResumeTemplate: {
        parameters: {
            query?: never;
            header?: never;
            path: {
                vacancy: string;
            };
            cookie?: never;
        };
        requestBody: {
            content: {
                "application/json": components["schemas"]["TailoredResumeTemplateRequest"];
            };
        };
        responses: {
            /** @description The template now chosen. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    [name: string]: unknown;
                };
                content: {
                    "application/json": components["schemas"]["TailoredResumeChosenTemplate"];
                };
            };
            default: components["responses"]["Problem"];
        };
    };
    downloadTailoredResumeFile: {
        parameters: {
            query: {
                format: "pdf" | "word";
            };
            header?: never;
            path: {
                vacancy: string;
            };
            cookie?: never;
        };
        requestBody?: never;
        responses: {
            /** @description The résumé as a file to save. */
            200: {
                headers: {
                    "Cache-Control": components["headers"]["NoStore"];
                    /** @description An attachment named after the person, with the extension of the format. */
                    "Content-Disposition"?: string;
                    "X-Content-Type-Options"?: "nosniff";
                    [name: string]: unknown;
                };
                content: {
                    "application/pdf": string;
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document": string;
                };
            };
            default: components["responses"]["Problem"];
        };
    };
}
