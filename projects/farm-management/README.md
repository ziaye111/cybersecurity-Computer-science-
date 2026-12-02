# Farm Management

A Django learning application for farm records, crops, livestock, customers, suppliers, products, stock movements, purchases, sales, and expenses. It includes login, user roles, per-user list views, and a financial dashboard.

## Local setup

Requires Python 3.12 or newer. Tested with Python 3.13 and Django 6.1.4.

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
$env:DJANGO_DEBUG = 'true'
python manage.py migrate
python manage.py createsuperuser
python manage.py runserver
```

On Linux/macOS, activate with `source .venv/bin/activate` and use `export DJANGO_DEBUG=true`.

Login: `/accounts/login/`. Dashboard: `/`. Keep SQLite databases, virtual environments and `.env` files local.

## Verification

```bash
python manage.py check
python manage.py makemigrations --check --dry-run
python manage.py test
```

The 38 existing tests passed locally and in GitHub Actions. CI runs system checks, migration consistency checks and tests on Python 3.13. No automated deployment is configured.

## Security and limitations

Debug is disabled by default. Local development requires the explicit opt-in above and uses a deliberately public development-only key. Hosted environments must supply a strong private `DJANGO_SECRET_KEY` and explicit `DJANGO_ALLOWED_HOSTS`. Secure cookies and HTTPS redirects are enabled outside development.

This is not a production-ready release. The deployment check currently rejects the console email backend and warns about missing HSTS. A deployment needs a real email backend, a reviewed HTTPS/web-server configuration, backups and private secret management. Run `python manage.py check --deploy` against the actual hosting settings before release.

Existing list views filter by creator. Model relationships need stronger ownership validation before adding untrusted write APIs or forms. Invoice totals are stored independently of line-item totals. These are review findings, not claims of complete security.

## Provenance

Extracted from the personal Farm Management project in [cybersecurity-Computer-science-](https://github.com/ziaye111/cybersecurity-Computer-science-/tree/main/projects/farm-management), source commit `976a952`, using Git subtree history. Original authors and dates are retained; commit hashes change because paths move to the repository root. University assignments and other projects are excluded. The source remains intact.

See [LEARNING_LOG.md](LEARNING_LOG.md) for the existing development record and [LICENSE](LICENSE) for the inherited project license.
