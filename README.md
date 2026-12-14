# DIMA ONE

Central identity and authentication portal for the DIMA ecosystem.

Website: https://dvoltty.github.io/dimaone/

## Architecture
- Cloudflare Workers: central authentication API.
- Cloudflare D1: users, OTP challenges, sessions, OAuth clients, authorization codes, app memberships and audit logs.
- Cloudflare R2: profile pictures and user-uploaded files (R2 is not yet enabled on this Cloudflare account).
- Resend: verification OTP, login and password-reset emails.
- OAuth authorization-code flow with PKCE for connected DIMA apps.

Connected apps planned: CONCORD AI, DIMA GROOM, DIMA CAMPUS, DIMA REGISTER, RIPPLE by DIMA, DIMA TREES and DE' Immaculate Model Academy.

The Academy keeps its separate student admission approval process. DIMA ONE verification must never automatically approve a student for Academy dashboard access.

## D1 created
Database: dima-one-identity
ID: b47ea8f1-6378-47cd-8398-e43ff4aac923

Tables created: users, otp_challenges, sessions, oauth_clients, authorization_codes, user_apps, audit_logs.

## Security requirements
Never store plaintext passwords, OTPs, sessions or authorization codes. Hash passwords with a strong password KDF, hash OTPs and session tokens, enforce expiry and attempt limits, validate registered redirect URIs exactly, and require PKCE S256. Keep all provider credentials in Worker secrets, never in browser code.

## Setup status
The initial portal UI and D1 schema have been committed/created. The authentication Worker, Resend delivery, R2 activation and bucket, registered client applications, and end-to-end SSO testing are not yet complete. The visible forms must not be considered production authentication until the API is deployed and tested.

 
## Authentication implementation update — 12 December 2026
- Deployed Cloudflare Worker: `dima-one-auth` at `https://dima-one-auth.dvoltty.workers.dev`.
- Bound the Worker to the existing `dima-one-identity` D1 database.
- Installed private Worker secrets for OTP hashing and session-token hashing.
- Registered ATLAS as OAuth client `atlas-web` with exact redirect URI `https://dvoltty.github.io/Atlas/`.
- Implemented password hashing with PBKDF2, email-verification OTP challenge storage, hashed bearer sessions, OAuth authorization codes, PKCE S256 exchange, profile lookup and logout.
- Updated the DIMA ONE frontend to retain the session token in same-origin session storage and return to connected apps after authentication.
- Email sending is not yet active: the Worker requires a Resend sending API key and a verified sender address as Worker secrets/variables (`RESEND_API_KEY` and `EMAIL_FROM`). No Resend API keys or verified sending domains are currently present in the connected Resend account.
- Do not consider public registration production-ready until the sending domain is verified, the secrets are configured, and end-to-end email verification is tested.


## Android app
The DIMA Network Android app is built by the GitHub Actions workflow `.github/workflows/build-dima-network-apk.yml`. The debug APK is uploaded as the `DIMA-Network-Android-APK` workflow artifact.

APK build trigger check.
