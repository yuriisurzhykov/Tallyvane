import { Button } from "../../atoms/button";
import { Logo } from "../../atoms/logo";
import { Text } from "../../atoms/text";
import { Dock } from "../../molecules/dock";
import { ProductShell, type ProductShellProps } from "./ProductShell";

interface StoryMeta<TProps> {
    readonly title: string;
    readonly component: (props: TProps) => React.ReactElement | null;
}

interface Story<TProps> {
    readonly args: TProps;
}

const meta: StoryMeta<ProductShellProps> = { title: "Layout/ProductShell", component: ProductShell };
export default meta;

const BASE: ProductShellProps = {
    brand: <Logo text="tallyvane" />,
    skipLinkLabel: "Skip to content",
    children: <Text variant="body">The next step.</Text>,
};

export const ReadingColumn: Story<ProductShellProps> = { args: BASE };
export const ProductWidth: Story<ProductShellProps> = { args: { ...BASE, width: "product" } };
export const ProductWideWidth: Story<ProductShellProps> = { args: { ...BASE, width: "product-wide" } };
export const Centered: Story<ProductShellProps> = { args: { ...BASE, centered: true } };
export const StickyDock: Story<ProductShellProps> = { args: { ...BASE, dock: <Button tone="primary">Continue</Button> } };
export const FloatingDock: Story<ProductShellProps> = {
    args: {
        ...BASE,
        dockPlacement: "floating",
        dock: (
            <Dock label="Main actions" title="Next step" columns={1}>
                <Button tone="primary">Continue</Button>
            </Dock>
        ),
    },
};
