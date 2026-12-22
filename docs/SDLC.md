# Automated SDLC: ticket -> PR -> tested -> reviewed

```
Jira ticket                 GitHub Actions                      Repo
------------                 --------------                      ----
ticket moved to  ----POST--->  jira-ticket-to-pr.yml  ----------> branch ticket/<KEY>-...
"Ready for Dev"   webhook       runs Claude Code                  commit(s)
                                (claude-code-action)   ----------> pull request opened
                                                                   (claude-authored label)
                                                        <---------- comment with PR link
                                                                    posted back to ticket

pull request opened/updated -> ci.yml                 (tests/lint, per stack)
                             -> claude-pr-review.yml   (automated code review, inline comments)

ci.yml fails on a ticket/* branch -> claude-fix-ci.yml (Claude reads the failure logs,
                                                         fixes it, pushes, up to 2 attempts)
```

Everything after "ticket moved to Ready for Dev" is automatic. A human
reviews and merges the resulting PR.

## One-time setup

### 1. Repository settings

- **Settings -> Actions -> General -> Workflow permissions**: enable
  "Allow GitHub Actions to create and approve pull requests".
- **Settings -> Branches**: add a branch protection rule on your default
  branch requiring the `CI / test` and `Claude PR Review / review` checks
  before merging, if you want automated testing/review to actually gate
  merges rather than just inform them.

### 2. Claude GitHub App + secret

Either run `/install-github-app` from Claude Code locally (needs admin
access to the repo), or manually:

1. Install the [Claude GitHub App](https://github.com/apps/claude) on this
   repo, granting Contents, Issues, and Pull requests (read/write).
2. Add a repository secret:
   - `ANTHROPIC_API_KEY` (a key from the Claude Console), **or**
   - `CLAUDE_CODE_OAUTH_TOKEN` (run `claude setup-token` if you're on a
     Pro/Max/Team/Enterprise plan instead of pay-per-use API billing) - if
     you use this instead, replace `anthropic_api_key:` with
     `claude_code_oauth_token: ${{ secrets.CLAUDE_CODE_OAUTH_TOKEN }}` in
     every workflow under `.github/workflows/`.

### 3. Jira Automation rule (ticket -> PR trigger)

In Jira: **Project settings -> Automation -> Create rule**.

- **Trigger**: "Field value changed" (status moved to whatever column means
  "ready for an engineer/Claude to pick up", e.g. "Ready for Dev") - or a
  label being added, e.g. `claude-ready`, if you'd rather opt tickets in
  explicitly.
- **Action**: "Send web request"
  - URL: `https://api.github.com/repos/<owner>/<repo>/dispatches`
  - Method: `POST`
  - Headers:
    - `Authorization: Bearer <GitHub PAT>` (a fine-grained personal access
      token scoped to this repo with "Contents: Read and write" - create
      it under GitHub Settings -> Developer settings -> Personal access
      tokens. Store it as a secret in the Jira automation rule, not as a
      repo secret.)
    - `Accept: application/vnd.github+json`
  - Body (customize the field smart-values for your Jira fields):
    ```json
    {
      "event_type": "jira-ticket-ready",
      "client_payload": {
        "key": "{{issue.key}}",
        "summary": "{{issue.summary}}",
        "description": "{{issue.description}}",
        "url": "{{issue.url}}"
      }
    }
    ```

This triggers `.github/workflows/jira-ticket-to-pr.yml`, which implements
the ticket and opens a PR.

### 4. (Optional) Jira comment-back

To have the workflow post the PR link back onto the Jira ticket as a
comment, add these repo secrets: `JIRA_BASE_URL` (e.g.
`https://your-domain.atlassian.net`), `JIRA_EMAIL`, `JIRA_API_TOKEN` (an
[Atlassian API token](https://id.atlassian.com/manage-profile/security/api-tokens)
for that email). Without these, the pipeline still works - it just skips
the comment-back step.

## Testing the pipeline without Jira

Run `.github/workflows/jira-ticket-to-pr.yml` by hand: Actions tab ->
"Jira Ticket to PR" -> "Run workflow", and fill in a fake ticket
key/summary/description.

## Files

| File | Purpose |
|---|---|
| `.github/workflows/jira-ticket-to-pr.yml` | Ticket -> branch -> implementation -> PR |
| `.github/workflows/ci.yml` | Tests/lint on every PR and push to default branch |
| `.github/workflows/claude-pr-review.yml` | Automated code review on every PR |
| `.github/workflows/claude-fix-ci.yml` | Auto-fixes CI failures on `ticket/*` branches |
| `.claude/skills/sdlc-ticket-implementer/` | The process Claude follows to implement a ticket |
| `.github/pull_request_template.md` | PR description template |
| `CLAUDE.md` | Repo-wide conventions Claude follows in every session |
