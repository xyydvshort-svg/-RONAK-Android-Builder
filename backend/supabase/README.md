# RONAK Android Builder backend setup

This repository now includes a Supabase starter schema. Supabase can provide Authentication, PostgreSQL database, Storage and Edge Functions from one project. GitHub Actions remains the APK build runner.

## Create the free-tier backend from a phone

1. Open https://supabase.com/ and create an account.
2. Create a new project named `ronak-android-builder`.
3. Choose a strong database password and keep it private.
4. After provisioning, open Project Settings > API (or API Keys).
5. Copy the Project URL and the publishable/anon client key.
6. In SQL Editor, open a new query, paste the contents of `schema.sql` from this folder and run it.
7. In Authentication > Providers, enable Email if you want email sign-in.
8. In Storage, create a private bucket named `project-assets`. Add per-user policies before using it from the app.

## Connect the Android app

The Android client should use only the Project URL and publishable/anon key. These are client identifiers, not admin secrets. Database access is protected by the Row Level Security policies in schema.sql.

NEVER put the database password, service_role key, secret API keys, or Edge Function secrets in Android source code, GitHub commits, screenshots, or chat. Do not disable Row Level Security.

## What is and is not wired up yet

This is the database schema and setup guide, not a deployed backend or finished Android integration. The project URL/key must be configured and the Android app still needs its authenticated API integration. AI generation needs a separate AI provider key stored only as a server-side secret. APK compilation continues through GitHub Actions; Supabase does not compile APKs.

Free-tier quotas and eligibility can change; check Supabase's current pricing page before relying on it for production.
