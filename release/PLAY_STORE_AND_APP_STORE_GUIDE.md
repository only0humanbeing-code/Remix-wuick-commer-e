# Metl quick — Launch Guide (Android, Web & iOS)

Everything that can be prepared inside the repository for **Google Play Store**, **Web**, and **Apple App Store** is now configured. Follow the platform steps below to complete external account submissions.

---

## 0. Host Your Mandatory Legal Pages First (5 min)
Both Google Play and Apple App Store require live HTTPS URLs before you can submit:
- `release/privacy-policy.html` → Privacy Policy URL
- `release/delete-account.html` → Account Deletion URL (Google Play Data Safety)

Upload the `release/` folder to **GitHub Pages**, **Vercel**, **Netlify**, or **Firebase Hosting** and copy both `https://...` links.

---

## 1. Android — Google Play Store (`app/`)
This is your primary, most complete app (includes `metl b2b`, `Shop by Manufacturer`, and `My Business`).

### Already Verified & Completed
- App name synced: **`Metl quick`** (10 chars — Play policy compliant, matches `res/values/strings.xml` and `metadata.json`).
- Application ID: `com.aistudio.applet.qtfvsa`
- Target SDK: `36`, Min SDK: `24`, Version: `1.0` (`versionCode = 1`)
- Permissions audit: **Clean** — uses zero-permission Photo Picker instead of `READ_EXTERNAL_STORAGE` / `READ_MEDIA_*`. Only declares `INTERNET`, `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION`, `RECORD_AUDIO`, and `CAMERA`.

### Steps Left in Google Play Console ($25 one-time)
1. **Generate Release Bundle (`.aab`)**:
   - Export/build your signed `.aab` from AI Studio's Publish/Settings menu (or locally with your own upload keystore — keep your `.jks` keystore and passwords backed up safely).
2. **Create App in Play Console**:
   - App name: `Metl quick`
   - Default language: English (India / US)
   - App type: App • Free
3. **Store Listing Copy (ready to paste)**:
   - **Short description (78 chars)**:
     `Fast grocery delivery, B2B wholesale ordering & business billing ledger.`
   - **Full description**:
     `Metl quick brings daily essentials, fresh groceries, and B2B wholesale ordering (metl b2b) into one fast mobile experience. Browse categories and top manufacturers, scan barcodes or QR codes, search by voice, and manage your store or restaurant with the built-in My Business ledger (sales, purchases, credit parties, inventory, expenses, cash & bank, and GST reports).`
4. **App Content Forms**:
   - **Privacy Policy URL**: paste your hosted `privacy-policy.html` URL.
   - **Delete Account URL**: paste your hosted `delete-account.html` URL.
   - **Data Safety**:
     - Collects Name, Email, Phone (Google Sign-In / profile) — encrypted in transit, used for App functionality & Account management.
     - Collects Approximate/Precise Location (optional, delivery address) — not shared with third parties.
     - Collects Photos/Audio transiently for barcode/OCR list scanning & voice search — not stored for ads.
     - Data deletion requested via email (`delete-account.html`).
     - Does **not** sell data or contain third-party ads.
   - **Content Rating**: Shopping / Utilities — Everyone (IARC).
5. **Upload Screenshots & Graphics**:
   - App icon: `512 × 512 px` PNG
   - Feature graphic: `1024 × 500 px` PNG
   - At least 2 phone screenshots (`1080 × 1920 px`)
6. **Testing & Rollout**:
   - New personal Play accounts require a **14-day closed test with 12+ testers** before applying for Production access.
   - Once approved, promote your `.aab` release from Closed Testing → Production.

---

## 2. Web — Live Website (`frontend-react-native/` + `backend-nodejs/`)

### Already Configured
- `frontend-react-native/app.json` updated to **Metl quick** with Expo Web (`metro`, `single` SPA output).
- `frontend-react-native/package.json` includes `npm run build:web`.
- Ready-to-deploy configs added: `frontend-react-native/vercel.json`, `frontend-react-native/netlify.toml`, and `backend-nodejs/Dockerfile`.

### Steps to Go Live on Web
1. **Deploy the Node.js Backend (`backend-nodejs/`)**:
   - Deploy `backend-nodejs/` to **Render**, **Railway**, **Fly.io**, or **Google Cloud Run** using the included `Dockerfile`.
   - Set environment variables: `PORT=4000`, `CORS_ORIGIN=https://<your-web-domain>`.
   - Verify health check: `GET https://<your-api-url>/health` returns `{ "ok": true }`.
2. **Deploy the Web Frontend (`frontend-react-native/`)**:
   - Connect the repository folder `frontend-react-native` to **Vercel** or **Netlify** (both configs are already included).
   - Set environment variable: `EXPO_PUBLIC_API_BASE_URL=https://<your-api-url>/api`.
   - Deploy — your web app will be live on HTTPS automatically!

> **Important Note:** The newest Android-only modules (`metl b2b` → `Shop by Manufacturer` enhancements and the **My Business** accounting screen) currently live in the native Android app (`app/`). Porting those screens into `frontend-react-native/src/` and connecting to the same Firebase/Firestore project will keep Android, iOS, and Web 100% feature-identical.

---

## 3. iOS — Apple App Store (`frontend-react-native/`)

### Already Configured
- `frontend-react-native/app.json` updated with:
  - Bundle ID: `com.metlquick.app`
  - Required Apple privacy strings (`NSCameraUsageDescription`, `NSMicrophoneUsageDescription`, `NSLocationWhenInUseUsageDescription`, `NSPhotoLibraryUsageDescription`)
  - Export compliance flag: `ITSAppUsesNonExemptEncryption: false`
- `frontend-react-native/eas.json` created for **cloud iOS builds** (`.ipa`) — **you do not need a Mac!**

### Steps to Go Live on App Store ($99/year Apple Developer)
1. Enroll at [developer.apple.com](https://developer.apple.com) ($99/year).
2. In your terminal inside `frontend-react-native/`:
   ```bash
   npm install
   npx eas-cli login
   npx eas-cli init
   npm run eas:build:ios
   ```
   EAS builds your signed `.ipa` in the cloud.
3. Submit to TestFlight / App Store Connect:
   ```bash
   npm run eas:submit:ios
   ```
4. In **App Store Connect**:
   - Create app with Bundle ID `com.metlquick.app` and name `Metl quick`.
   - Paste the **Privacy Policy URL**, **App Description**, and **App Privacy** disclosures (matching Data Safety above).
   - Upload iPhone 6.7" & 6.1" screenshots, test on TestFlight, and click **Submit for Review**.

---

## Recommended Launch Order
1. Host `release/privacy-policy.html` & `release/delete-account.html`.
2. Ship **Android Google Play Store** first (already feature-complete).
3. Deploy **Web** (`backend-nodejs` + `frontend-react-native`).
4. Build & submit **iOS** via **EAS Build** (`frontend-react-native`).
