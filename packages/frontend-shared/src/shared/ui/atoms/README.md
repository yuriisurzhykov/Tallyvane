# atoms

One element with one job, drawn from tokens only: text, a button, an input, a glyph. An atom may use another
atom (`Button` draws a `Spinner`) and nothing above.

The rule for every level: it imports its own level and the levels below, never one above
(`.dependency-cruiser.cjs`). The inventory lives in [`COMPONENTS.md`](../COMPONENTS.md).
