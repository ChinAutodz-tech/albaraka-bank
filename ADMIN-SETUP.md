# Admin dashboard setup

The admin UI is at /admin/. The API is under /api/admin/* and requires a valid Cloudflare Access JWT plus an active row in D1 admin_users.

## 1. Create D1
Cloudflare Dashboard -> Workers & Pages -> D1 SQL Database -> Create database. Name it albaraka-cms. Open Console and run database/schema.sql.

## 2. Bind D1 to Pages
Open the Pages project -> Settings -> Functions -> D1 database bindings. Add binding name DB and select albaraka-cms. Redeploy after changing bindings.

## 3. Add Pages environment variables
Set these for Production (and Preview only if needed):
- ACCESS_TEAM_DOMAIN: your-team.cloudflareaccess.com (hostname only, no https://)
- ACCESS_AUD: the AUD tag from the Cloudflare Access application protecting this site
- SUPER_ADMIN_EMAIL: the exact email address of the first approved super administrator

Never commit these values to GitHub. The first request from SUPER_ADMIN_EMAIL creates that user as super_admin. Add other users from the dashboard after the users UI/API is connected.

## 4. Protect both paths with Cloudflare Access
Zero Trust -> Access -> Applications -> Add an application -> Self-hosted.
Create an application for the Pages hostname and add path /admin*; create another application for /api/admin/* (or one application with both path rules if the dashboard supports multiple paths). Allow only the bank-approved identity provider/group. Require MFA. Do not use a public bypass policy.

## 5. Deploy and verify
Ensure Pages Functions are enabled and deploy. Visit /admin/; unauthenticated visitors should be redirected to Cloudflare Access. Then verify /api/admin/overview returns data only after authentication and after the super-admin email is allowlisted.

## Important
- This is a CMS administration surface only, not a customer banking portal.
- Do not store customer passwords, card data, account credentials, identity documents, or transaction data here.
- The current public website still contains static content. The CMS API scaffold must be wired to render database content before edits appear on the public homepage.
- Before production use, have the bank's security/IT team review identity policies, account lifecycle, audit retention, backups, and data governance.
