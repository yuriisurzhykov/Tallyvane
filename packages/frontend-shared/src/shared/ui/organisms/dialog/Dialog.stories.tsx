import { Button } from "../../atoms/button";
import { Dialog, type DialogPopupProps } from "./Dialog";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

function OpenDialog(props: DialogPopupProps) {
    return (
        <Dialog.Root open>
            <Dialog.Popup {...props} />
        </Dialog.Root>
    );
}

const meta: StoryMeta<DialogPopupProps> = { title: "Overlays/Dialog", component: OpenDialog };
export default meta;

const content = (
    <>
        <Dialog.Title>Signed out</Dialog.Title>
        <Dialog.Description>Sign in again to continue</Dialog.Description>
        <Button tone="neutral" size="lg" className="w-full">Sign in</Button>
    </>
);

export const Start: Story<DialogPopupProps> = { args: { children: content } };
export const Centred: Story<DialogPopupProps> = { args: { align: "center", children: content } };
