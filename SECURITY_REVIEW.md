# Portfolio security and quality review

Reviewed 2 December 2026. This is a bounded source review, not a penetration test or security certification.

## Completed

- Created standalone ScopeGuard and Farm Management repositories, initially excluding coursework and challenge solutions. Public labs and fundamentals were subsequently extracted after the user explicitly requested their publication. Preserved original source history and author metadata through filtered history/subtree extraction, with provenance documented. The original repository has not been rewritten.
- ScopeGuard: blocked redirects so requests cannot silently move outside the approved URL; rejected credential-bearing URLs and invalid/non-finite timeouts; added regression tests with a local HTTP server. Six tests pass.
- Farm Management: disabled implicit debug mode, required explicit local-development opt-in or a private deployment key, enabled secure cookies and HTTPS redirects outside debug, pinned the tested Django dependency, and added dedicated CI. Existing 38 tests pass. System and migration checks pass in development mode.
- Current-tree recognizable credential-pattern scan covered 291 tracked files and found no matches for the tested GitHub-token, AWS-access-key, private-key-header and OpenAI-style-key patterns. Test passwords and the explicitly insecure development fallback are public fixtures, not production credentials. Pattern checks cannot prove secrets are absent and did not scan every historical blob.

## Remaining findings and limits

1. `challenges/crypto_ecb/exploit.py:1` contains the literal shell placeholder `$(cat local_ecb_recover.py)` and fails Python compilation. The referenced implementation is absent. This course/lab artifact is preserved; no replacement exploit was invented. It was excluded from the standalone repositories.
2. Farm Management model relationships do not universally enforce that referenced records belong to the same user. Existing list views filter by creator, but future untrusted write APIs/forms must enforce ownership. Stored invoice totals are not automatically reconciled with line items. The current review did not implement new write flows.
3. ScopeGuard checks header presence, not policy effectiveness. Its exit status does not distinguish an incomplete scan from a complete clean assessment. TLS checks do not constitute a full protocol/cipher audit. Do not expose this CLI as an untrusted public URL-fetching service without a separate network-isolation design.
4. Farm Management is not a production deployment. Hosting, HTTPS termination, HSTS, backups and private secret management still need environment-specific review and deployment checks.
5. Following explicit user clarification, the already-public challenges and fundamentals were extracted into public cybersecurity-labs and cs-fundamentals repositories, retaining history and attributions. Standalone university assignment/PDP2 repositories were not created. Existing course artifacts remain in the original public repository.
6. No security challenge scripts, bundled executables, network scanners or exploits were executed against external systems. Course C/C++/Java programs were not rebuilt as part of this portfolio setup.

## CI and attribution

ScopeGuard has a Python 3.11/3.12/3.13 test matrix. Farm Management has Python 3.13 Django checks, migration checks and tests. Neither repository has an automated deployment configured. New repository commits were pushed using the PC's existing Git authentication; GitHub resolves them to ziaye111. Profile edits and repository creation used the signed-in ziaye111 browser. Original author records and audit trails were retained.

## Additional verification

- `pip-audit -r requirements.txt` for Farm Management reported no known vulnerabilities in the resolved dependency set at review time. This result is time-dependent and does not establish application security.
- Deployment check with debug disabled and an ephemeral test key: blocked by `mail.E001` (development console email backend), with `security.W004` (HSTS not configured). No production deployment was attempted.
- Broad Python compilation found the one pre-existing Crypto ECB placeholder listed above. ScopeGuard, its tests, Farm Management and the remaining checked Python lab/fundamental files compiled successfully.

## Public lab and notes repositories

[Cybersecurity Labs](https://github.com/ziaye111/cybersecurity-labs) and [CS Fundamentals](https://github.com/ziaye111/cs-fundamentals) retain existing files and relevant subtree history. The lab index was repaired for standalone paths. Static CI compiles available Python examples without executing them. The known incomplete ECB placeholder is explicitly excluded and documented, so green static CI is not a claim that the full lab collection runs.
