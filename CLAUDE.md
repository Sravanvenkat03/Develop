# Repository conventions

This repo runs on an automated SDLC: Jira tickets become branches, branches
become pull requests, and PRs are tested and reviewed automatically. See
`docs/SDLC.md` for the full pipeline and setup.

When implementing a ticket (automated or by hand), follow the
`sdlc-ticket-implementer` skill in `.claude/skills/`.

## Conventions

- Branch names: `ticket/<JIRA-KEY>-<short-slug>`.
- Commit subjects start with the ticket key: `PROJ-123: <summary>`.
- PRs use `.github/pull_request_template.md` and link back to the ticket.
- Every change ships with tests; don't mark a ticket done without them.
- Match existing code style in the files you touch; don't introduce new
  patterns or dependencies without good reason.

## CI

`.github/workflows/ci.yml` auto-detects Node/Python/Go and runs
tests/lint for whichever stack files it finds (`package.json`,
`pyproject.toml`/`requirements.txt`, `go.mod`). When this repo's actual
stack is added, replace the placeholder "no recognized stack" step if it's
no longer hitting your real test command.
