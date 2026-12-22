# Develop

A template repo for an automated SDLC: Jira tickets flow in, Claude Code
implements them, opens a pull request, and the PR is tested and reviewed
automatically. See [`docs/SDLC.md`](docs/SDLC.md) for the full pipeline and
one-time setup (GitHub App + secret, Jira Automation rule, branch
protection).

```
Jira ticket -> branch -> Claude implements it -> PR opened
                                                    |
                                     CI tests  <----+----> Claude code review
                                                    |
                                     CI failure -> Claude auto-fixes it
```

Start here:

1. [`docs/SDLC.md`](docs/SDLC.md) - setup steps and how the pipeline fits
   together.
2. [`CLAUDE.md`](CLAUDE.md) - conventions Claude (and human contributors)
   follow in this repo.
3. [`.claude/skills/sdlc-ticket-implementer/`](.claude/skills/sdlc-ticket-implementer/SKILL.md) -
   the ticket -> PR process itself.
