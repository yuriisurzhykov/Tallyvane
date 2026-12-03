import { ListItem } from "../../molecules/list-item";
import { Panel } from "../../molecules/panel";
import { Board, BoardColumn, type BoardProps } from "./Board";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<BoardProps> = { title: "Boards/Board", component: Board };
export default meta;

const columns = [
    <BoardColumn key="active" title="Active" count={ 2 } lead="Waiting on a next step.">
        <Panel><ListItem title="Product designer" subtitle="Tallinn"/></Panel>
        <Panel><ListItem title="Frontend engineer" subtitle="Remote"/></Panel>
    </BoardColumn>,
    <BoardColumn key="offer" title="Offer" count={ 1 }>
        <Panel><ListItem title="Design lead" subtitle="Berlin"/></Panel>
    </BoardColumn>,
    <BoardColumn key="closed" title="Closed" count={ 0 }>{ null }</BoardColumn>,
];

export const WideFirstColumn: Story<BoardProps> = { args: { label: "Pipeline", columns: [2, 1, 1], children: columns } };
