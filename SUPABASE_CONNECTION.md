# ZAFARI TV - Supabase backend

Supabase project: ZAFARI-TV
Project reference: angcabpgktqbzltlamou
Region: eu-west-1
Project URL: https://angcabpgktqbzltlamou.supabase.co

## Client configuration

Use the Supabase Kotlin client in the Android app. The publishable key is intended for client-side use. Never put a service_role key, database password, or administrator password in the Android app or GitHub.

SUPABASE_URL=https://angcabpgktqbzltlamou.supabase.co
SUPABASE_PUBLISHABLE_KEY=sb_publishable_x1H6-x5Ri1L5bY7PPEdH2A_Zl6bgmqX

## Database tables

- profiles: private per-user profile data. Users can read and update only their own row.
- user_roles: user/admin role mapping. Users can read only their own role.
- competitions: Somali competitions and leagues.
- teams: clubs, district teams, and team logos.
- matches: fixtures, scores, kickoff times, match status and banners.
- streams: authorized HLS, MP4, or embed URLs.
- favorites: a user's favorite teams and competitions.
- notifications: private notifications for each user.
- admin_audit_logs: administrator action history.

Seed competitions include Mogadishu district football, Mogadishu regional competitions, Somali National League, Somali Cup, Somali National Team, and friendly matches.

## Storage buckets

- zafari-banners (public read, admin write)
- zafari-team-logos (public read, admin write)
- zafari-competition-images (public read, admin write)
- zafari-avatars (private, user-owned paths)

## Security

Row Level Security is enabled on all application tables. Profile records are private to their owner. Admin access is checked through the user_roles table and the public.is_admin() helper. Passwords are handled by Supabase Auth and are never stored in profiles or exposed to admins.

The initial administrator account has NOT yet been provisioned. Create the user through Supabase Auth using the administrator's email, then promote that exact auth user to admin through a trusted server-side setup process. Do not promote users from an Android client and do not commit administrator credentials.

## Current scope and integration note

The Supabase project and database schema are deployed. This repository was empty when inspected, so the Android application source was not available to patch or build in this pass. Connect the app's existing screens and repositories to the tables above using the Supabase Kotlin SDK. Keep privileged operations on a trusted server or Edge Function.

## Useful dashboard

https://supabase.com/dashboard/project/angcabpgktqbzltlamou
