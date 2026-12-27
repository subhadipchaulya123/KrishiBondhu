
# 🌱 KrishiBondhu (কৃষিবন্ধু)

### 🌱 Smart Agriculture & Farmer-Buyer Platform And A Multilingual Digital Agriculture & Farmer--Buyer Platform

**Bringing farmers, buyers, and digital agricultural assistance together
in one Android application.**
<p align="center">
  <a href="https://github.com/subhadipchaulya123/KrishiBondhu/releases/latest">
    <img src="https://img.shields.io/badge/Download-Android%20APK-brightgreen?style=for-the-badge&logo=android" alt="Download KrishiBondhu APK">
  </a>
</p>

<p align="center">
  <a href="https://github.com/subhadipchaulya123/KrishiBondhu/releases/latest">
    <strong>📥 Download Latest Version (v1.2.1)</strong>
  </a>
</p>

<p align="center">
  <a href="https://github.com/subhadipchaulya123/KrishiBondhu/releases">
    View All Versions
  </a>
</p>

---

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)](https://firebase.google.com/)
[![Cloudinary](https://img.shields.io/badge/Media-Cloudinary-3448C5?logo=cloudinary&logoColor=white)](https://cloudinary.com/)
[![Node.js](https://img.shields.io/badge/Backend-Node.js-339933?logo=nodedotjs&logoColor=white)](https://nodejs.org/)

<p align="center">
  <a href="https://github.com/subhadipchaulya123/KrishiBondhu"><strong>View Repository</strong></a>
  •
  <a href="https://github.com/subhadipchaulya123/KrishiBondhu/releases"><strong>Download Releases</strong></a>
  •
  <a href="https://github.com/subhadipchaulya123/KrishiBondhu/issues"><strong>Report an Issue</strong></a>
</p>

---
[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack
Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)](https://firebase.google.com/)
[![Cloudinary](https://img.shields.io/badge/Media-Cloudinary-3448C5?logo=cloudinary&logoColor=white)](https://cloudinary.com/)
[![Node.js](https://img.shields.io/badge/Backend-Node.js-339933?logo=nodedotjs&logoColor=white)](https://nodejs.org/)

[**View
Repository**](https://github.com/subhadipchaulya123/KrishiBondhu)  • 
[**Download
Releases**](https://github.com/subhadipchaulya123/KrishiBondhu/releases)
 •  [**Report an
Issue**](https://github.com/subhadipchaulya123/KrishiBondhu/issues)


------------------------------------------------------------------------

## 📖 Contents

-   [About the Project](#-about-the-project)
-   [Why KrishiBondhu?](#-why-krishibondhu)
-   [Key Features](#-key-features)
-   [User Roles](#-user-roles)
-   [Language Experience](#-language-experience)
-   [Location Selection](#-location-selection)
-   [Authentication and Validation](#-authentication-and-validation)
-   [Technology Stack](#-technology-stack)
-   [Architecture](#-architecture)
-   [Repository Structure](#-repository-structure)
-   [Backend Services](#-backend-services)
-   [Getting Started](#-getting-started)
-   [Build the APK](#-build-the-apk)
-   [Install the App](#-install-the-app)
-   [Security Notes](#-security-notes)
-   [Testing Checklist](#-testing-checklist)
-   [Roadmap](#-roadmap)
-   [Contributing](#-contributing)
-   [Developer](#-developer)
-   [License](#-license)

------------------------------------------------------------------------

## 🌾 About the Project

**KrishiBondhu (কৃষিবন্ধু)** is an Android-based digital agriculture
platform designed to support interactions between farmers and buyers.
The application brings farmer-oriented and buyer-oriented workflows into
one platform, with crop-listing and image-related functionality,
cloud-connected application data, multilingual interface support, and an
AI Crop Doctor component.

The Android application is built with **Kotlin** and **Jetpack
Compose**. **Firebase** provides authentication and cloud-data
integration, **Cloudinary** supports crop-image hosting, and separate
**Node.js** services provide server-side integration points for AI and
translation workflows.

The project emphasizes accessibility for users with different language
preferences and a structured location-entry experience.

> **Project boundary:** This repository documents KrishiBondhu only. The
> IMU-GPS Tracker project was used solely as a reference for
> documentation style; its features and technologies are not part of
> KrishiBondhu.

## 🎯 Why KrishiBondhu?

Farmers and buyers may face friction when discovering one another,
sharing crop information, and using digital services that are not
presented in a familiar language. KrishiBondhu aims to make these
interactions easier through:

-   Separate Farmer and Buyer experiences.
-   Crop marketplace and listing-related workflows.
-   Image hosting for crop-related content.
-   Structured location information.
-   A bilingual interface with Bengali as the supporting language.
-   AI and translation integration points managed through backend
    services.

## ✨ Key Features

### 📱 Android application

-   Native Android application built with Kotlin.
-   Jetpack Compose-based user interface.
-   Farmer and Buyer role-based experiences.
-   Language selection and application settings.

### 👨‍🌾 Farmer and 🛒 Buyer workflows

-   Separate role-oriented application flows.
-   Marketplace and crop-listing-related functionality.
-   Crop-image integration.
-   Location information associated with user workflows.

### 🌐 Multilingual Interface

| Feature | Details |
|---|---|
| Primary Language | Displays the selected app language first. |
| Secondary Language | Displays Bengali (বাংলা) in parentheses. |
| Location Names | Displays the official English name first, followed by the selected app language's translation in parentheses, where applicable. |

### 🌱 Agricultural assistance

-   Android-side AI Crop Doctor component.
-   Dedicated AI backend project.
-   Separate translation backend project.

### ☁️ Cloud integration

-   Firebase Authentication integration.
-   Cloud Firestore integration.
-   Cloudinary image-hosting integration.

> Feature availability can depend on Firebase configuration, backend
> environment variables, external provider access, and the specific app
> build. A source component does not by itself mean that a production
> service is deployed or active.

## 👥 User Roles

| Role | Intended Experience |
|---|---|
| **Farmer** | Farmer-oriented screens and agricultural product/listing workflows. |
| **Buyer** | Buyer-oriented screens and marketplace-related workflows. |

Both roles belong to the same application. Shared data-entry behavior—especially language and location handling—should remain consistent across the two roles.

## 🌍 Language Experience

KrishiBondhu follows a selected-language-first bilingual display convention.

| Selected App Language | Primary Text | Supporting Text |
|---|---|---|
| English | English | Bengali (বাংলা), displayed in parentheses. |
| Any non-English language | Selected app language | Bengali (বাংলা), displayed in parentheses. |
**Examples**

-   English selected: `Choose Language (ভাষা নির্বাচন করুন)`
-   Hindi selected: `भाषा चुनें (ভাষা নির্বাচন করুন)`

This convention is intended for user-facing text across Farmer and Buyer
experiences.

### Location option labels

Location options follow a separate naming convention:

1.  Display the official English location name first.
2.  Display the selected app-language translation in parentheses.
3.  If English is selected, display only the official English name.

This applies to State/UT, District, Sub-District/Subdivision, Block,
Post Office, and Village options.

## 📍 Location Selection

The Farmer and Buyer location forms use the same field order and
validation expectations.

    Order Field                        Input method
  ------- ---------------------------- ------------------------
        1 Country                      Fixed value: India
        2 State / Union Territory      Selection
        3 District                     Selection
        4 Sub-District / Subdivision   Selection
        5 Block                        CSV-backed dropdown
        6 Post Office                  CSV-backed dropdown
        7 Village                      CSV-backed dropdown
        8 Police Station               Manual text input
        9 PIN Code                     Manual six-digit input

### Required-field and data rules

-   Every location field is mandatory and should have a clear
    required-field indicator, such as a red asterisk.
-   Sub-District/Subdivision remains part of the form.
-   Police Station is entered manually and appears immediately before
    PIN Code.
-   PIN Code is entered manually and must contain exactly six digits.
-   PIN Code must not be fetched, downloaded, looked up, or auto-filled
    from a dataset or API.
-   Existing Firebase and application-model fields must be preserved
    when changing the UI.
-   The same field order and validation behavior apply to both Farmer
    and Buyer.

### Included West Bengal location assets

The Android project includes CSV data used by supported dropdowns:

-   `west_bengal_blocks.csv`
-   `west_bengal_post_offices.csv`
-   `west_bengal_villages.csv`

These assets support Block, Post Office, and Village options. They are
not a source for automatic PIN Code retrieval.

## 🔐 Authentication and Validation

The application integrates Firebase Authentication. Required
authentication providers and settings must be enabled in the Firebase
project.

### Password policy

Where password creation or update is available, the required password
policy is:

1.  At least **8 characters**.
2.  First character must be an uppercase English letter (`A–Z`).
3.  At least one lowercase English letter (`a–z`).
4.  At least one number (`0–9`).
5.  At least one special character.

The same policy should be applied consistently to Sign Up and Settings
password updates, with matching localized validation messages.

## 🧰 Technology Stack

  Technology                    Responsibility
  ----------------------------- -----------------------------------------
  **Kotlin**                    Android application logic
  **Jetpack Compose**           Android user interface
  **Android SDK**               Android platform and device APIs
  **Firebase Authentication**   User authentication integration
  **Cloud Firestore**           Cloud application data
  **Cloudinary**                Crop-image hosting
  **Node.js**                   Backend runtime
  **JavaScript**                AI and translation server logic
  **Gradle**                    Android build and dependency management
  **CSV**                       Structured location dropdown data

## 🏗️ Architecture

``` text
                         KRISHIBONDHU
                              |
                    Android Application
                              |
                    Kotlin + Jetpack Compose
                              |
          +-------------------+-------------------+
          |                   |                   |
      User Interface      Application Logic    Local Assets
          |                   |                   |
     Farmer / Buyer      Language, Location    Location CSVs
     Screens             and Validation        (Block, PO,
     Settings            AI Crop Doctor UI      Village)
          |
     +----+-----------------------+
     |                            |
  Firebase                    Cloudinary
     |                            |
  +--+-----------+           Crop Image Media
  |              |
Authentication  Firestore
                 |
          User / Listing Data

                 Android client
                       |
              +--------+--------+
              |                 |
           AI Server      Translation Server
            Node.js           Node.js
              |                 |
       Configured AI       Configured translation
       provider/API        provider/API
```

The diagram describes the logical responsibilities of the application
and its connected services. Actual requests, endpoints, and available
functions depend on the checked-in source code and runtime
configuration.

## 📂 Repository Structure

``` text
KrishiBondhu/
├── app/
│   ├── src/main/
│   │   ├── java/in/krishibondhu/app/
│   │   │   ├── MainActivity.kt
│   │   │   ├── AiCropDoctor.kt
│   │   │   ├── AppLanguage.kt
│   │   │   ├── LocationData.kt
│   │   │   └── TranslationClient.kt
│   │   ├── assets/location/
│   │   │   ├── west_bengal_blocks.csv
│   │   │   ├── west_bengal_post_offices.csv
│   │   │   └── west_bengal_villages.csv
│   │   ├── res/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── ai-server/
│   ├── server.js
│   ├── package.json
│   ├── .env.example
│   └── .gitignore
├── translation-server/
│   ├── server.js
│   ├── package.json
│   ├── .env.example
│   └── .gitignore
├── firestore-rules-tests/
├── firebase.json
├── .firebaserc
├── firestore.rules
├── storage.rules
├── FIREBASE_SETUP.txt
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

This is a focused overview of the main project areas, not an exhaustive
file listing. Consult the repository for the exact current tree.

## 🧩 Backend Services

### `ai-server/`

A standalone Node.js backend component for server-side AI integration
and application-specific AI workflows, including the AI Crop Doctor
experience.

### `translation-server/`

A separate Node.js backend component for translation-related workflows.
`TranslationClient.kt` is the Android-side integration point.

### Environment configuration

Both server folders include an `.env.example` template. Create a local
`.env` file from the relevant template and supply the values required by
that server's implementation.

**Never commit real `.env` files, API keys, provider secrets, or
service-account credentials.**

## 🚀 Getting Started

### Prerequisites

**Android development** - Android Studio. - JDK 17 (verify against the
checked-in Gradle configuration). - Android SDK version required by the
project. - Internet access for Gradle dependency resolution and cloud
setup.

**Backend development** - Node.js and npm. - Firebase project and
required Android configuration. - Cloudinary account and restricted
upload configuration. - Provider credentials required by the backend
implementations.

### 1. Clone the repository

``` bash
git clone https://github.com/subhadipchaulya123/KrishiBondhu.git
cd KrishiBondhu
```

### 2. Open the Android project

Open the repository folder in Android Studio and allow Gradle sync to
finish. Install any SDK components requested by Android Studio.

### 3. Configure Firebase

1.  Create or select a Firebase project.
2.  Register an Android app using the application ID
    `in.krishibondhu.app`.
3.  Download the Android Firebase configuration file.
4.  Place it at `app/google-services.json`.
5.  Enable the Firebase services required by the app, including
    Authentication and Cloud Firestore.
6.  Review `firestore.rules`, `storage.rules`, and `FIREBASE_SETUP.txt`
    before deployment.

Keep local configuration files out of source control according to the
repository's `.gitignore` and your project's security policy.

### 4. Configure Cloudinary

Set up the Cloudinary upload configuration required by the application.
Use restricted upload permissions and presets. Do not place a Cloudinary
API secret in Android source code.

### 5. Configure the AI server

``` bash
cd ai-server
npm install
```

Create `.env` using `.env.example` as the template and fill in the
variables required by `server.js`. Start the server using the script
defined in `package.json` (for example, `npm start` if that script
exists).

### 6. Configure the translation server

In a separate terminal:

``` bash
cd translation-server
npm install
```

Create `.env` from `.env.example`, configure the required values, and
start the server using the script declared in its `package.json`.

### 7. Sync the Android project

Return to the repository root and use **File → Sync Project with Gradle
Files** in Android Studio. Resolve missing SDK or configuration
requirements before building.

## 📦 Build the APK

From the repository root in PowerShell:

``` powershell
.\gradlew.bat assembleDebug
```

The debug APK is normally generated at:

``` text
app/build/outputs/apk/debug/app-debug.apk
```

For a release build, configure signing securely and use the release task
defined by the project. Never commit signing keys or passwords.

## 📲 Install the App

If an APK release is available:

1.  Open the [GitHub
    Releases](https://github.com/subhadipchaulya123/KrishiBondhu/releases)
    page.
2.  Select the release you want.
3.  Download its APK asset.
4.  Open the APK on your Android device.
5.  If Android requests it, allow installation from that source.
6.  Install and launch the application.

Only install APKs from sources you trust. Debug APKs are intended
primarily for development and testing.

## 🔒 Security Notes

-   Do not commit private `.env` files, API keys, service-account files,
    or Firebase Admin credentials.
-   Keep privileged AI and translation provider credentials on the
    server.
-   Treat `google-services.json` according to the repository's
    configuration and security policy.
-   Configure Firebase Authentication providers intentionally.
-   Review Firestore and Storage security rules before deployment.
-   Enforce listing ownership and authorization in trusted
    backend/database rules; do not rely only on client-provided owner
    IDs.
-   Restrict Cloudinary upload permissions and presets.
-   Avoid collecting or storing unnecessary personal information.
-   Keep PIN Code manual; do not retrieve or auto-populate it from a
    dataset or API.
-   Ensure logs and error responses do not expose credentials or
    sensitive user data.

```md
## ✅ Build Verification Checklist

Before sharing a build, verify the following app flows:

- [ ] 📱 The app launches successfully on a supported Android device.
- [ ] 👨‍🌾 Farmer and Buyer flows open and work correctly.
- [ ] 💾 Language selection is saved and restored correctly.
- [ ] 🌐 Bilingual text ordering is correct for English and non-English selections.
- [ ] 📍 Location fields appear in the required order for both roles.
- [ ] 🔴 Mandatory location fields show a clear required indicator.
- [ ] 📂 Block, Post Office, and Village dropdowns load the included CSV data.
- [ ] 🔢 PIN Code is manually entered and accepts exactly six digits.
- [ ] 🔐 Password rules are enforced wherever password creation or updates are available.
- [ ] 🔥 Firebase Authentication works with configured providers.
- [ ] 🛡️ Firestore operations follow deployed security rules.
- [ ] ☁️ Cloudinary image uploads work with restricted configuration.
- [ ] 🤖 AI and translation services respond when correctly configured.
- [ ] 🔒 No private credentials are included in the repository or APK.
- [ ] ⚠️ Backend failures are handled without crashing the Android app.

The repository also includes `firestore-rules-tests/`. Follow the scripts and instructions in that directory to run the security-rule tests.

## 🗺️ Roadmap

Potential areas for continued development:

- [ ] 👨‍🌾 Continue improving Farmer and Buyer workflows.
- [ ] 🛒 Expand marketplace and crop-listing capabilities.
- [ ] 📍 Extend location-data coverage beyond the currently included region.
- [ ] 🌱 Improve AI Crop Doctor guidance and response quality.
- [ ] 🌐 Improve translation quality and language coverage.
- [ ] 📶 Strengthen offline and low-bandwidth usability.
- [ ] 🧪 Expand automated Android and backend tests.
- [ ] 🛡️ Review cloud security before production releases.
- [ ] ♿ Improve accessibility for rural users.
- [ ] 🚀 Prepare a signed production release.
```

The actual fields depend on the listing implementation.

### Firestore Security

Listing creation should require an authenticated user.

The listing owner must match the currently authenticated Firebase user:

```javascript
request.auth != null &&
request.resource.data.ownerId == request.auth.uid
```

Always configure and test Firestore Security Rules before deploying the application.

---

## 📸 Application Screenshots

Screenshots will be added here as the application UI is finalized.

| Home Screen | Marketplace | Farmer Dashboard |
|---|---|---|
| Coming Soon | Coming Soon | Coming Soon |

---

## 📦 APK Download

## Latest Release

<p align="center">
  <a href="releases/KrishiBondhu-v1.1-vc3.apk">
    <img src="https://img.shields.io/badge/Download-APK%20v1.1-brightgreen?style=for-the-badge" alt="Download KrishiBondhu APK v1.1">
  </a>
</p>

- **Version Name:** 1.1
- **Version Code:** 3
- **Application ID:** `in.krishibondhu.app`
- **Build Type:** Debug
- [Release Notes](releases/RELEASE_NOTES_v1.1.md)
- [SHA256 Checksum](releases/SHA256SUMS.txt)

> Note: This is a debug build, not a signed production release.

---

## 🔒 Security & Privacy

- Firebase Authentication is used for user identity.
- Firestore Security Rules should restrict unauthorized database access.
- Listing ownership should be verified using Firebase UID.
- Private API credentials must not be committed to GitHub.
- Cloudinary uploads should use appropriately restricted upload presets.
- User data should only be accessible according to the application's security rules.

---

## 🗺️ Future Roadmap

- [ ] Complete mobile OTP authentication.
- [ ] Improve farmer and buyer profile management.
- [ ] Complete crop listing creation and management.
- [ ] Improve marketplace functionality.
- [ ] Integrate AI Crop Doctor.
- [ ] Add Bengali voice assistant.
- [ ] Add weather-based agricultural recommendations.
- [ ] Implement notifications.
- [ ] Improve accessibility and low-bandwidth support.
- [ ] Release a stable production version.

---

## 🤝 Contributing

Contributions, suggestions, and bug reports are welcome.

1.  Fork the repository.
2.  Create a focused feature branch.
3.  Make your changes.
4.  Test the Android app and any affected backend service.
5.  Commit with a clear message.
6.  Open a Pull Request describing the change.

Please do not include private credentials, local configuration files,
generated build folders, or backup archives in contributions.

## 👨‍💻 Developer

**Subhadip Chaulya**

-   **University:** Adamas University
-   **Department:** Computer Science and Engineering
-   **Specialization:** Artificial Intelligence and Machine Learning
-   **GitHub:**
    [@subhadipchaulya123](https://github.com/subhadipchaulya123)

## 📄 License

No formal open-source license is currently specified in this README.
Unless a license is added to the repository, do not assume that the
project is available for unrestricted reuse or redistribution.

------------------------------------------------------------------------

### 🌱 KrishiBondhu --- Empowering Farmers Through Technology 🌾

**Built with ❤️ for the farming community.**

