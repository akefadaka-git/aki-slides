# Security Policy

## Supported status
AKI SLIDES is under active specification and early development. No production Android release is declared by this repository baseline.

## Reporting a vulnerability
Do not publish exploitable details in a public issue. Contact the repository owner through GitHub's private vulnerability reporting mechanism where available, or use a private channel agreed with AKI Tech PLC. Include affected commit, impact, reproduction steps and a suggested mitigation when safe.

## Security requirements
- Store secrets and cryptographic material using platform-backed secure storage; never hard-code credentials.
- Minimize data sent to external services and obtain purpose-bound consent.
- Treat imported files, media, templates and AI output as untrusted input.
- Validate schemas, sizes, paths, MIME types and resource limits.
- Keep local project data private by default.
- Do not execute generated content or external actions solely because an AI response or policy decision says ALLOW.
- Log security-relevant events without recording secrets or unnecessary personal content.
