# Privacy Policy — GrainSpec

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (Maani Singh)  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Contact:** support@northfieldsoftware.co.uk  
**Public Policy URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#grain-spec

## 1. Offline-First Local Data
GrainSpec operates offline by default without requiring an account or login. Your lumber lot records, moisture readings, and bench preferences are stored locally on your device using Android Room and Jetpack DataStore.

## 2. Camera & Photo Inspection
Camera permission (`android.permission.CAMERA`) is used solely inside the 10x Macro Loupe screen for live end-grain viewing. Images picked or shared via Android Share Target remain on your device unless you explicitly activate a Pro Gemini AI photo inspection.

## 3. Optional Cloud Sync & AI (GrainSpec Pro)
- **Gemini 2.5 Flash (Firebase AI Logic):** When you tap **Inspect End-Grain** as an active Pro user, the selected image and macroscopic prompt are transmitted securely to Google Firebase AI Logic to return species and defect analysis.
- **Google Sign-In & Cloud Firestore:** Optional workshop backup uses Google Credential Manager and tenant-isolated Firebase Auth (`grain-spec-6x5bc`) to sync only your saved lumber lots to our dedicated Firestore database (`grain-spec`). You can sign out or delete local data at any time.

## 4. Billing & Ads
GrainSpec contains **zero third-party advertising SDKs**. In-app subscriptions and lifetime upgrades are processed strictly by Google Play Billing.

## 5. Data Deletion & Contact
To request deletion of optional cloud backup records, email `support@northfieldsoftware.co.uk` with your account email or sign out and remove synced records in Settings.
