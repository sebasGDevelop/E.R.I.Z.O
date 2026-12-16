# Security policy

## Reporting a vulnerability

Please do not open a public issue for a security problem. Report it privately through
GitHub: open the repository's **Security** tab and choose **Report a vulnerability**
(private vulnerability reporting). The report stays visible only to the maintainers until a
fix is published.

Include what you found, the steps or requests that reproduce it, and the version or commit
you tested. You will get an answer in the same private advisory, and the fix is credited to
you there unless you prefer otherwise.

## Supported versions

Only the latest commit on `main` receives security fixes.

## Scope

- The REST API (`api/`): HTTPS, login and access tokens, access to each agent's own data,
  rate limits and score validation.
- The match validator (`match-validator/`) and its mutual TLS connection with the API.
- The desktop client (`client/`) and the way it trusts the API's certificate.

The development certificates made by `scripts/dev-certificates.ps1` are for local use only and
never belong in the repository.
