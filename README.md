# DERON School

DERON is a mobile-first school community application powered by Supabase.

## Features
- Phone and password sign-in through Supabase Auth
- Admin-managed teacher and student accounts
- Server-generated temporary passwords
- Verified teacher profiles
- Teacher announcements with image uploads
- Student likes
- Subject-based student points and leaderboard
- In-app notifications for new posts and awarded points
- Profile photo and profile editing
- Row Level Security policies and private admin provisioning Edge Function
- Capacitor Android wrapper and GitHub Actions APK build

## Backend
Supabase project: `wkewwrnpislskxzkzyfx`

The database schema, RLS policies, triggers, storage buckets, and Edge Function are deployed to Supabase. Never add a service-role key to this repository or any client app.

## Run locally
```bash
npm install
npm run dev
```

## Android APK
Push to `main` or run the **Build DERON Android APK** workflow manually. Download the APK from the completed workflow's Artifacts section.

## First admin account
The first administrator must be provisioned securely in Supabase Auth and assigned the admin role before the Admin Panel can create accounts. Do not enable public registration or trust client-provided roles.

## Important
The debug APK from GitHub Actions is for testing. A production release needs a protected Android signing key and release workflow.
