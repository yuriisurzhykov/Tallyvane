# ADR-102. Modal windows are allowed where the owner approves them

## Status

Accepted. Stated by the owner on 2026-12-03.

Replaces the rule "no modal windows" as written in ARCHITECTURE §12.9 and repeated in ADR-089, ADR-091, ADR-099,
ADR-101 and `frontend-shared`'s `COMPONENTS.md`. That wording was wrong: it was never meant to keep modal windows out
of the product.

## Decision

The product has modal windows. Each one is approved by the owner, case by case, before it is built.

Without an approval the defaults stand: editing happens in place, creation happens in a drawer. Whoever thinks a screen
needs a modal window, a person or an agent, proposes it and waits for the answer.

`Dialog` in `frontend-shared` is the component for every approved modal window. The caller controls `open` and so decides
how a window closes: a window that blocks (the session ended) ignores Escape and the backdrop, one that only explains
something closes on both.

## What stays

The screens already built keep what was chosen for them: the in-place questions of ADR-091, the activation panel and
the creation drawer of ADR-099. Changing one of them is a new decision about that screen.

## Rejected

**Keeping the ban and counting exceptions.** It made every approved window look like a breach of the architecture, and
led to proposing another control in place of a window the owner wanted.

**Leaving the choice to whoever builds the screen.** The owner decides where a window interrupts a person.
