# organisms

A self-contained part of a screen with behaviour of its own and still no domain noun: a data table, a drawer,
the conversation composer.

The rule for every level: it imports its own level and the levels below, never one above
(`.dependency-cruiser.cjs`). The inventory lives in [`COMPONENTS.md`](../COMPONENTS.md).
