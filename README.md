# DEVANSH

A native Android esports tournament app for the DEVANSH community.

## App experience
- Warm cream, terracotta and muted-gold interface.
- Home, Matches, Results and Teams sections.
- Public match, result and team feeds read from Supabase.
- Username + Free Fire Player UID + private password sign-in; no OTP.
- Admin-only entry point appears only for accounts with the server-issued `app_metadata.role=admin` claim.
- Admin tools can publish tournaments, match schedules, announcements and verified results.
- Small footer credit: SatyarthDev.

## APK build
GitHub Actions builds a debug APK on pushes to `main`.
Open **Actions → Android APK → latest successful run → Artifacts → devansh-debug-apk**.

## Backend
Supabase project region: Mumbai (`ap-south-1`).
The app uses a public publishable key and relies on Row Level Security. The signup Edge Function creates confirmed password accounts with an internal synthetic email alias; it does not require OTP. Passwords are handled by Supabase Auth and are never stored in the app database.

## First admin setup (owner action required)
1. Create your account in the app using a username, numeric Player UID and a private password of at least 8 characters.
2. In Supabase Dashboard → SQL Editor, run the following after replacing `YOUR_USERNAME` with that exact username:

```sql
update auth.users
set raw_app_meta_data = coalesce(raw_app_meta_data, '{}'::jsonb) || '{"role":"admin"}'::jsonb
where id = (
  select user_id from public.profiles
  where username = lower('YOUR_USERNAME')
);
```

3. Sign out and sign back in. The admin control-room icon will appear. Do not make other users admins.

The app never allows a user to assign themselves the admin role. Supabase policies enforce the role on writes; hiding the admin icon is only a UI convenience.

## Current implementation limits
- Tournament creation, match schedule publishing, announcement publishing and result publishing are available to admins.
- Public matches, results and teams are read from Supabase.
- The team/tournament registration workflow, participant room-credential UI, full audit history, password reset/recovery and release signing are not yet complete.
- The current APK is a debug build, not a Play Store release.
- Tournament publishing currently sets entry fee and prize pool to zero; no payments or cash-prize handling is implemented.

## Security notes
- Never add a Supabase service-role key, admin password or signing key to the Android app or GitHub source.
- Admin authorization is based on Supabase Auth `app_metadata` and database Row Level Security.
- The signup endpoint has a server-side rate limit. Review rate-limit and abuse monitoring before a public launch.
