# MYA (Make Your Attendance) — Google Play Store Release Guide

This project is a **native Kotlin + Jetpack Compose** Android app converted from `v7.2` (Flask + Postgres/SQLite). It is configured for **Google Play Store submission** (`compileSdk 35`, `targetSdk 35`, `minSdk 24`, R8 shrinking, adaptive icons, splash screen, HTTPS-only release network config).

---

## Folder Overview
- **`MYA-Android/`** — Complete native Android Studio project
  - `app/build.gradle.kts` — Play Store release config & signing hooks
  - `.github/workflows/build-android.yml` — Automatic cloud build producing `.apk` + `.aab`
  - `playstore/icon-512x512.png` — High-res Play Store app icon (512×512 PNG, opaque)
  - `playstore/feature-graphic-1024x500.png` — Play Store Feature Graphic (1024×500 PNG)
  - `playstore/privacy-policy.html` — Ready-to-host Privacy Policy page
  - `playstore/generate-keystore.ps1` — Keystore generator script
- **`v7.2/api.py`** — New JSON REST API blueprint (`/api/...`) added to your existing Flask backend without breaking the web UI!

---

## Step 1: Deploy Your Flask Backend (Vercel)
1. Push the updated `v7.2/` folder (`api.py` + updated `app.py`) to your Vercel repo.
2. Ensure Vercel Environment Variables are set:
   - `DATABASE_URL` (your Neon Postgres connection string)
   - `SECRET_KEY` (long random string — **important!** used to sign mobile Bearer tokens)
3. Verify it works by opening `https://<your-app>.vercel.app/api/health` in a browser.

> **Note:** Even before deploying Vercel, the Android app starts in **Offline Demo Mode** so you and Google Play reviewers can test every screen immediately!

---

## Step 2: Change Your Package Name (Recommended Before First Upload)
The default `applicationId` is **`com.mya.attendance`**.  
If you want a unique Play Store ID (cannot be changed after publishing!), update `applicationId` in `MYA-Android/app/build.gradle.kts` (e.g., `com.<yourname>.mya`).

---

## Step 3: Build a Signed Play Store `.aab` (GitHub Actions — Zero Local Installs!)
1. Create a **new private GitHub repository** and upload the contents of `MYA-Android/` as the repo root (so `.github/workflows/build-android.yml` is at the top level).
2. Create an upload keystore (either using `playstore/generate-keystore.ps1` on a PC with Java, or Android Studio → **Build → Generate Signed App Bundle**).
3. Add these **Repository Secrets** in GitHub (`Settings → Secrets and variables → Actions`):
   - `KEYSTORE_BASE64` (Base64 string of `release.jks`)
   - `KEYSTORE_PASSWORD`
   - `KEY_ALIAS` (e.g. `mya-upload`)
   - `KEY_PASSWORD`
4. Push to `main` (or trigger **Actions → Build Android APK & Play Store AAB → Run workflow**).
5. Download the **`mya-attendance-playstore-aab`** artifact (`.aab` file) and **`mya-attendance-debug-apk`** (`.apk` to test on your phone!).

---

## Step 4: Host the Privacy Policy URL
1. Edit `playstore/privacy-policy.html` and replace `replace-with-your-email@example.com` with your real support email.
2. Host it on **GitHub Pages**, **Vercel** (e.g. as a static route), or **Netlify** to get a public HTTPS URL.

---

## Step 5: Google Play Console Checklist
1. **Create Developer Account** ($25 one-time fee at play.google.com/console).
2. **Create App:**
   - App name: `MYA - Make Your Attendance`
   - Default language: English
   - App or game: App (Free)
3. **Main Store Listing:**
   - Short description (max 80 chars): `Track college attendance, assignments, timetable & leave in one simple app.`
   - Full description: Highlight Student dashboard & monthly report, Staff attendance marking & 9 AM reminder, Class Rep assignment verification, 7-period Timetable, Leave approvals, and Admin management.
   - Upload `playstore/icon-512x512.png`
   - Upload `playstore/feature-graphic-1024x500.png`
   - Upload 2–4 phone screenshots taken from your debug APK (Login, Student Calendar, Staff Attendance, Admin Panel).
4. **App Content Declarations:**
   - **Privacy Policy:** Paste your hosted HTTPS URL.
   - **Ads:** No, app does not contain ads.
   - **App Access:** Select *"All or some functionality is restricted"* and provide Demo credentials (Reviewer can leave **Offline Demo Mode** ON):
     - Student (Class Rep): `CSE24001` / `1234`
     - Staff: `STF001` / `staff@123`
     - Admin: `admin` / `admin@123`
   - **Data Safety:**
     - Collects data: Yes (Personal info: Name, User IDs, Email/Phone optional when connected to institution server)
     - Encrypted in transit: Yes (HTTPS enforced in release builds)
     - Shared with third parties: No
     - Ads / Tracking: No
     - Deletion request: Explain that institution admin or support email handles deletion.
   - **Content Rating:** Complete questionnaire (Education / Utility — usually Everyone / 3+).
   - **Target Audience:** 13+ / College students & staff.
5. **Release (Closed Testing -> Production):**
   - For new personal Google Play accounts, Google requires **12 testers opted in for 14 consecutive days** in Closed Testing before Production access is unlocked.
   - Upload your signed `.aab` file to **Testing → Closed testing**, run the test, then promote to **Production**!
