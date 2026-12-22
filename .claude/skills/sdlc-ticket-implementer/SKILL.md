---
name: sdlc-ticket-implementer
description: Use when implementing a Jira ticket in this repository end-to-end - turning a ticket's summary/description/acceptance criteria into code, tests, and an opened pull request. Applies whether invoked by the automated jira-ticket-to-pr workflow or by a developer manually working a ticket.
---

# SDLC: ticket -> code -> PR

This repo expects every change to start from a Jira ticket and end as a pull
request that CI and Claude's own review can act on. Follow this process:

## 1. Branch

Create `ticket/<KEY>-<short-slug>` off the latest default branch, e.g.
`ticket/PROJ-123-add-rate-limiter`. Never commit directly to the default
branch.

## 2. Implement

- Read the ticket's summary, description and acceptance criteria fully
  before writing code. If acceptance criteria are missing or ambiguous,
  make a reasonable assumption, implement it, and call out the assumption
  explicitly in the PR description - do not block on it.
- Match the existing code style and structure in the files you touch rather
  than introducing new patterns.
- Add or update automated tests that cover the change. A ticket is not done
  until it has test coverage proving the acceptance criteria are met.
- Run the full local test suite, lint, and typecheck before committing.
  Fix anything you broke.

## 3. Commit

- Commit message subject starts with the ticket key: `PROJ-123: <summary>`.
- Keep commits scoped and readable; squash incidental fixups before pushing.

## 4. Pull request

- Title: `<KEY>: <short description>`.
- Description must use `.github/pull_request_template.md` and include:
  - A link back to the Jira ticket.
  - What changed and why.
  - How it was tested (and how a reviewer can verify it).
  - Any deliberate deviations from the ticket, or follow-up work left out of
    scope.
- Label the PR `claude-authored` when opened by automation.
- If the ticket can't be fully completed, open the PR as a draft and explain
  exactly what's missing in the description rather than staying silent.

## 5. After opening the PR

- CI (`.github/workflows/ci.yml`) and the automated review
  (`.github/workflows/claude-pr-review.yml`) run automatically - you do not
  need to trigger them.
- If CI fails on a `ticket/*` branch, `.github/workflows/claude-fix-ci.yml`
  will attempt an automatic fix; don't assume you need to babysit it if
  you're a human developer who kicked off a ticket by hand.

## Definition of done

A ticket is done when: the acceptance criteria are met, new/changed behavior
has test coverage, CI is green, the PR description lets a reviewer understand
the change without reading the ticket, and nothing speculative or
out-of-scope was added.
