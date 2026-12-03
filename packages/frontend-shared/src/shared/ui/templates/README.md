# templates

Where things sit on a page, never what they are. Content arrives through slots. `ThreeColumnLayout`,
`TwoPaneLayout`, `FocusLayout`, `DocsLayout` and `PrintLayout` from the inventory are not built; each waits for a
real screen that needs its shape.

The rule for every level: it imports its own level and the levels below, never one above
(`.dependency-cruiser.cjs`). The inventory lives in [`COMPONENTS.md`](../COMPONENTS.md).
