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
