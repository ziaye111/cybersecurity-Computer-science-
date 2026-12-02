# Farm Management

This project is a beginner-friendly Django farm-management application built in phases.

## Requirements

- Python 3.12+
- Django 6.1
- SQLite for local development

## Setup

1. Create and activate a virtual environment:
   ```bash
   python -m venv .venv
   # Windows PowerShell
   .\.venv\Scripts\Activate.ps1
   ```
2. Install dependencies:
   ```bash
   python -m pip install --upgrade pip
   python -m pip install django
   ```
3. Apply migrations:
   ```bash
   python manage.py migrate
   ```
4. Create a superuser:
   ```bash
   python manage.py createsuperuser
   ```
5. Run the development server:
   ```bash
   python manage.py runserver
   ```

## Login and access

- Login page: /accounts/login/
- Dashboard: /

## Notes

- Keep the database local during development.
- Do not commit the virtual environment or the SQLite database.

## Reproducible development setup

Install the tested dependency with `python -m pip install -r requirements.txt` (Python 3.12+). Explicitly enable development settings before running the commands above:

```powershell
$env:DJANGO_DEBUG = 'true'
python manage.py migrate
python manage.py test
python manage.py runserver
```

On Linux/macOS, use `export DJANGO_DEBUG=true`. Development mode uses a deliberately public development-only key; never use it for hosted data. Debug is disabled by default. Hosted environments must supply a strong, private `DJANGO_SECRET_KEY` and explicit `DJANGO_ALLOWED_HOSTS`. Secure cookies and HTTPS redirects are enabled outside development. Deployment still requires a reviewed HTTPS/web-server configuration and `python manage.py check --deploy`; this is not a production-ready release.

## Provenance and scope

Extracted from the personal Farm Management project in [cybersecurity-Computer-science-](https://github.com/ziaye111/cybersecurity-Computer-science-/tree/main/projects/farm-management), source commit `976a952`, using Git subtree history. Original authors and dates are retained; commit hashes change because paths move to the repository root. University assignments and other projects are excluded. The source remains intact.

The application currently provides login-protected list pages, per-user queries and a dashboard. It is a learning project. Model relationships need stronger ownership validation before adding untrusted write APIs or forms; money totals are stored independently of line-item totals. These are review findings, not claims of complete security.

## Automated checks

GitHub Actions runs Django system checks, migration consistency checks and the test suite. No automated deployment is configured.
