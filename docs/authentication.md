# Authentication

CareerFolio signs in with Google or a personal Microsoft account (Outlook, Hotmail, Live). There is no CareerFolio password. The first successful visit creates the account. Work and school Microsoft accounts are out of scope.

This is the same flow Ideate uses. CareerFolio is a separate product: new OAuth clients, new cookie names, new JWT signing key. Do not reuse Ideate, BizMod, JurisFolio, Recfile, MoneyTree, or Campaign Orbit client ids.

The Angular PWA never holds identity-provider secrets. Nginx on the app host proxies `/oauth2/**` and `/login/oauth2/**` to the Java API. Spring completes the OIDC authorization-code flow, upserts the account, and issues CareerFolio JWTs in HttpOnly cookies.

The proposal’s email registration, password reset, and password hashing are superseded. MFA is whatever Google or Microsoft already requires of that account.

## Flow

1. `/login` starts `GET /oauth2/authorization/{google|microsoft}?client_origin=<spa-origin>`.
2. The API redirects to Google or Microsoft (`consumers` for Microsoft).
3. The provider returns to `https://careerfolio.tailce422e.ts.net/login/oauth2/code/{google|microsoft}`.
4. The API requires a verified email, upserts `account` and `account_identity`, and stores a one-time `auth_login_code`.
5. The browser lands on `/?careerfolio_code=...`. The SPA calls `GET /v1/auth/exchange?code=` and receives the session cookies plus the user JSON.
6. Later visits reuse `careerfolio_access` / `careerfolio_refresh`. `POST /v1/auth/refresh` rotates the pair. `POST /v1/auth/logout` clears cookies.

A Google address and a Microsoft address that share the same verified email sign into the same CareerFolio account.

## Microsoft Entra app

Create a **new** app registration named CareerFolio. Personal Microsoft accounts cannot have a tenant service principal; the app registration is enough.

| Setting | Value |
| --- | --- |
| Supported accounts | Personal Microsoft accounts only |
| Platform | Web (confidential client) |
| Application (client) ID | `MICROSOFT_CLIENT_ID` |
| Client secret | `MICROSOFT_CLIENT_SECRET` in repo-root `.env` |
| Redirect URI | `https://careerfolio.tailce422e.ts.net/login/oauth2/code/microsoft` |
| Delegated scopes | `openid`, `profile`, `email`, `User.Read` |
| Authority in code | `https://login.microsoftonline.com/consumers` with explicit authorize, token, and JWKS URLs and issuer `https://login.microsoftonline.com/9188040d-6c67-4c5b-b112-36a304b66dad/v2.0` |

Authorize requests set `domain_hint=consumers` and do not set `prompt=login`.

## Google OAuth client

Create a **new** Google Cloud **Web application** client in the `rrch-careerfolio` project. Do not reuse other products’ client ids. The lab web client is named CareerFolio lab. The Auth Platform app stays External and Testing, so only listed test users can finish Google sign-in. The signed-in lab Google account is a test user. Microsoft personal-account sign-in is also configured.

| Setting | Value |
| --- | --- |
| Application type | Web application |
| Client ID / secret | `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` |
| Authorized JavaScript origin | `https://careerfolio.tailce422e.ts.net` |
| Redirect URI | `https://careerfolio.tailce422e.ts.net/login/oauth2/code/google` |
| Scopes | `openid`, `email`, `profile` |

Authorize requests set `prompt=select_account`.

If the Google Auth Platform app is still in Testing, only listed test users can finish Google sign-in. Microsoft personal-account sign-in is not gated that way.

## Session and API

| Item | Value |
| --- | --- |
| Access cookie | `careerfolio_access`, HttpOnly, path `/` |
| Refresh cookie | `careerfolio_refresh`, HttpOnly, path `/v1/auth` |
| Access lifetime | 2 days (`CAREERFOLIO_AUTH_ACCESS_TTL_SECONDS`) |
| Refresh lifetime | 30 days (`CAREERFOLIO_AUTH_REFRESH_TTL_SECONDS`) |
| Signing key | `CAREERFOLIO_JWT_SIGNING_KEY` (HMAC, at least 32 characters) |

When `CAREERFOLIO_AUTH_ENABLED=true`, every `/v1/**` route except `/v1/auth/**` requires a valid session. `/v1/me` is the signed-in account.

`CAREERFOLIO_AUTH_ENABLED=false` is a local development switch only. The lab deploy turns auth on.

## Preferences

`preferences` stores one JSON document per account. The SPA hydrates from `GET /v1/me/preferences` after login and writes `PUT /v1/me/preferences`. Server state replaces the browser cache so a second account on the same machine does not inherit the previous chrome. The document holds appearance, drawer chrome, last destination, and persona reminder state.

## Extension tokens (Phase 3)

Pairing starts in the signed-in web app. The extension receives a short-lived, revocable token. Refresh tokens stay out of content scripts. Revoking an installation invalidates its credentials. See [browser-extension.md](./browser-extension.md).

## Public URL

Tailscale Funnel on the app LXC publishes `https://careerfolio.tailce422e.ts.net`. The API LXC stays on the tailnet; nginx proxies `/v1`. CORS and OAuth client origins accept that public origin. A marketing site, when it exists, stays tailnet-only unless a later note publishes it.

## Environment

```
CAREERFOLIO_AUTH_ENABLED=true
CAREERFOLIO_JWT_SIGNING_KEY=...
CAREERFOLIO_AUTH_FRONTEND_ORIGINS=https://careerfolio.tailce422e.ts.net
CAREERFOLIO_CORS_ORIGINS=https://careerfolio.tailce422e.ts.net
MICROSOFT_CLIENT_ID=...
MICROSOFT_CLIENT_SECRET=...
GOOGLE_CLIENT_ID=...
GOOGLE_CLIENT_SECRET=...
```

Do not set Spring profile `prod`. Secrets stay in `.env`.
