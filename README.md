# MYA - Make Your Attendance (Android App)

Native Android app built with **Kotlin + Jetpack Compose** (Material 3, Salt & Pepper theme), ready for **Google Play Store** release (`targetSdk 35`, `minSdk 24`).

## Get the APK / Play Store AAB
1. Push this repository to GitHub (`main` branch).
2. Open the **Actions** tab → **Build Android APK & Play Store AAB**.
3. Once it finishes with a green tick, download from **Artifacts**:
   - **`mya-attendance-debug-apk`** → Unzip and install `app-debug.apk` on your phone.
   - **`mya-attendance-playstore-aab`** → `.aab` bundle for Google Play Console.

> For a **signed** Play Store `.aab`, follow [`playstore/PLAY_STORE_RELEASE_GUIDE.md`](playstore/PLAY_STORE_RELEASE_GUIDE.md).

## Connect Your Live Vercel Backend
1. Deploy the backend API (`api.py` + `app.py`) on Vercel with `DATABASE_URL` and `SECRET_KEY`.
2. Open the app → on the Login screen, tap **Connect Live Server (Vercel)**.
3. Turn off **Offline Demo Mode**, paste your `https://<your-app>.vercel.app` URL, tap **Test /api/health**, and **Save**.

## Offline Demo Logins (works without a server)
| Role | ID / Roll No | Password |
|---|---|---|
| Student (Class Rep) | `CSE24001` | `1234` |
| Staff | `STF001` | `staff@123` |
| Admin | `admin` | `admin@123` |

## Features
- **Student:** Attendance % dashboard, monthly calendar, monthly report, today's timetable, assignments, leave apply, profile.
- **Class Rep:** Mark assignment submissions for their own department.
- **Staff:** Mark attendance with live tally, 9:00 AM IST daily reminder notification, manage subjects & assignments (max 4 per subject), timetable editor, departments, reps, approve/reject leaves.
- **Admin:** Semester dates, add/edit/delete students & staff, edit profiles, manage departments & student classification.
