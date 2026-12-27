::: {align="center"}
# 🌱 KrishiBondhu (কৃষিবন্ধু)

### A Multilingual Digital Agriculture & Farmer--Buyer Platform

**Connecting farmers, buyers, and agricultural assistance through one
Android application.**

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](#)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)](#)
[![Jetpack
Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](#)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)](#)
[![Cloudinary](https://img.shields.io/badge/Media-Cloudinary-3448C5?logo=cloudinary&logoColor=white)](#)

**Repository:**
[subhadipchaulya123/KrishiBondhu](https://github.com/subhadipchaulya123/KrishiBondhu)
:::

------------------------------------------------------------------------

## 📑 Table of Contents

-   [1. Project Overview](#-1-project-overview)
-   [2. Problem Statement](#-2-problem-statement)
-   [3. Objectives](#-3-project-objectives)
-   [4. Main Features](#-4-main-features)
-   [5. User Roles](#-5-user-roles)
-   [6. Multilingual Experience](#-6-multilingual-experience)
-   [7. Location Selection System](#-7-location-selection-system)
-   [8. Authentication and
    Validation](#-8-authentication-and-validation)
-   [9. AI and Translation Services](#-9-ai-and-translation-services)
-   [10. Technology Stack](#-10-technology-stack)
-   [11. System Architecture](#-11-system-architecture)
-   [12. Data and Backend Design](#-12-data-and-backend-design)
-   [13. Project Structure](#-13-project-structure)
-   [14. How the Main Components
    Work](#-14-how-the-main-components-work)
-   [15. Security and Privacy](#-15-security-and-privacy)
-   [16. Requirements](#-16-requirements)
-   [17. Setup and Installation](#-17-setup-and-installation)
-   [18. Build the Android APK](#-18-build-the-android-apk)
-   [19. Download and Install APK](#-19-download-and-install-apk)
-   [20. Testing and Verification](#-20-testing-and-verification)
-   [21. Current Scope and Development
    Notes](#-21-current-scope-and-development-notes)
-   [22. Roadmap](#-22-roadmap)
-   [23. Contributing](#-23-contributing)
-   [24. Developer](#-24-developer)
-   [25. License](#-25-license)

------------------------------------------------------------------------

## 🌾 1. Project Overview

**KrishiBondhu (কৃষিবন্ধু)** is an Android-based digital agriculture
platform designed to make agricultural services more accessible to
farmers and buyers. It provides a shared digital environment where
farmers can present their agricultural products and buyers can discover
crop listings.

The project is built with **Kotlin** and **Jetpack Compose**. Firebase
provides core cloud application services, Cloudinary is used for
crop-image media hosting, and separate Node.js services support
AI-related and translation-related application workflows.

The application is designed with rural accessibility and multilingual
usability in mind. Its interface supports a selected app language with
Bengali as a consistent secondary language, helping users understand
important information more easily.

> **Project scope:** This repository is for KrishiBondhu. The separate
> IMU GPS Tracker project was used only as a reference for documentation
> style and structure; its GPS/IMU localization features and
> technologies are not part of KrishiBondhu.

## ❗ 2. Problem Statement

Farmers may face difficulties reaching buyers, presenting crop
information digitally, navigating complex applications, and accessing
useful agricultural guidance in a language they understand.

A digital platform can help address these challenges by bringing
together:

-   Farmer and buyer experiences.
-   Crop listing and image presentation.
-   Cloud-based user and application data.
-   Location-aware information entry.
-   Multilingual user-interface text.
-   AI-assisted agricultural support and translation services.

## 🎯 3. Project Objectives

1.  Build an Android application for farmer and buyer workflows.
2.  Provide a simple interface using Kotlin and Jetpack Compose.
3.  Support crop listing and image-related workflows.
4.  Use Firebase services for authentication and cloud data.
5.  Use Cloudinary for crop-image hosting.
6.  Provide multilingual text with Bengali as the secondary language.
7.  Make location entry structured and consistent.
8.  Integrate server-side AI and translation components without exposing
    private server credentials in the Android client.
9.  Apply validation and access-control practices to protect user data.
10. Maintain a project structure that can be extended with additional
    agricultural services.

## ✨ 4. Main Features

The repository and project implementation include the following
application areas. The exact availability of individual workflows can
depend on the configured backend services and the build being used.

### 📱 Android Application

-   Native Android application.
-   Kotlin-based application code.
-   Jetpack Compose user interface.
-   Material-style UI components.
-   Separate Farmer and Buyer experiences.
-   Persistent language selection and application settings.

### 👨‍🌾 Farmer and 🛒 Buyer Workflows

-   Farmer and Buyer role-based application flows.
-   User-related data structures.
-   Crop marketplace and listing-related data.
-   Crop image upload integration.
-   Role-aware location information.

### ☁️ Cloud and Media Integration

-   Firebase Authentication integration.
-   Cloud Firestore integration.
-   Cloudinary image hosting integration.
-   Separate backend services for AI and translation workflows.

### 🌐 Language and Accessibility

-   Language selection screen.
-   Multilingual user-facing text.
-   Bengali secondary text for improved comprehension.
-   Location option labels with English names and selected-language
    translations.
-   UI design intended to be understandable for users with different
    language preferences.

### 🌱 Agricultural Assistance

-   AI Crop Doctor application component.
-   Dedicated AI server project.
-   Translation server project.
-   Backend configuration templates (`.env.example`) for local setup.

> Do not assume that every external AI provider, model, or production
> endpoint is active by default. Configure the corresponding server
> environment and verify the service before deployment.

## 👥 5. User Roles

KrishiBondhu is organized around two primary roles:

  -----------------------------------------------------------------------
  Role                                Purpose
  ----------------------------------- -----------------------------------
  **Farmer**                          Access farmer-oriented screens and
                                      agricultural product/listing
                                      workflows.

  **Buyer**                           Access buyer-oriented screens and
                                      marketplace-related workflows.
  -----------------------------------------------------------------------

Both roles use the same overall application platform. Shared information
such as location and language should remain consistent across the two
experiences.

## 🌍 6. Multilingual Experience

KrishiBondhu follows a bilingual display approach designed to keep the
selected language prominent while retaining Bengali as a common
supporting language.

### Main display rule

  -----------------------------------------------------------------------
  Selected app language   Primary display         Secondary display
  ----------------------- ----------------------- -----------------------
  English                 English                 Bengali in parentheses

  Any non-English         Selected language       Bengali in parentheses
  language                                        
  -----------------------------------------------------------------------

Examples:

-   English selected: `Choose Language (ভাষা নির্বাচন করুন)`
-   Hindi selected: `भाषा चुनें (ভাষা নির্বাচন করুন)`

This rule is intended for user-facing text across Farmer and Buyer
screens.

### Location option display

Location options follow a separate display convention:

-   Show the official English location name first.
-   Show the selected app-language translation in parentheses.
-   If English is selected, show only the official English name.

This convention applies to State/UT, District, Sub-District/Subdivision,
Block, Police Station, Post Office, and Village options. Police Station
and PIN Code are manually entered fields rather than downloaded
location-option datasets.

## 📍 7. Location Selection System

The location form is designed to use the same field order and behavior
for both Farmer and Buyer roles.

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

### Validation and data rules

-   All location fields are mandatory.
-   Required fields are visually marked with a red asterisk or another
    clear required-field indicator.
-   Sub-District/Subdivision remains part of the form.
-   Police Station is a manual text field immediately before PIN Code.
-   PIN Code must be entered manually and must contain exactly six
    digits.
-   PIN Code must not be fetched, downloaded, auto-filled, or looked up
    through a dataset or API.
-   Existing Firebase and application-model fields should be preserved
    when changing the UI.
-   The same field order and validation behavior should apply to Farmer
    and Buyer.

### Location datasets

The project includes West Bengal CSV-backed location data for dropdown
workflows, including:

-   `west_bengal_blocks.csv`
-   `west_bengal_post_offices.csv`
-   `west_bengal_villages.csv`

The CSV-backed fields are Block, Post Office, and Village. PIN Code is
intentionally excluded from automatic dataset lookup.

## 🔐 8. Authentication and Validation

The Android project integrates Firebase Authentication. Authentication
providers and sign-in methods must be enabled and configured in the
Firebase project before they can be used.

### Password policy

Where the application's password creation or update flow uses password
validation, the required policy is:

1.  At least 8 characters.
2.  First character must be an uppercase English letter (`A–Z`).
3.  At least one lowercase English letter (`a–z`).
4.  At least one number (`0–9`).
5.  At least one special character.

The same policy should be enforced consistently wherever a user creates
or updates a password, including Sign Up and Settings, with matching
localized validation messages.

## 🤖 9. AI and Translation Services

KrishiBondhu contains separate server-side components so that AI-related
and translation-related processing can be managed outside the Android
application.

### AI server --- `ai-server/`

The AI server is a Node.js backend component. It provides a place for
server-side AI integration and application-specific AI workflows,
including the AI Crop Doctor component.

### Translation server --- `translation-server/`

The translation server is a separate Node.js backend component used for
translation-related application workflows. The Android project includes
`TranslationClient.kt` as the client-side integration point.

### Why separate servers?

-   Keeps provider credentials out of the Android application.
-   Separates mobile UI code from server-side integration logic.
-   Allows backend dependencies to be managed independently.
-   Makes it easier to update providers or server logic without
    redesigning the Android UI.

The exact API provider, model, endpoints, and required environment
variables are defined by the server source and its `.env.example` file.
Never publish real secret values.

## 🛠️ 10. Technology Stack

  -----------------------------------------------------------------------
  Technology              Purpose                 Why it is used
  ----------------------- ----------------------- -----------------------
  **Kotlin**              Android application     Modern, concise
                          logic                   language for Android
                                                  development.

  **Jetpack Compose**     UI development          Declarative UI and
                                                  reusable composable
                                                  components.

  **Android SDK**         Android platform        Access to Android
                                                  application and device
                                                  capabilities.

  **Material Design       UI styling and          Consistent interface
  components**            components              patterns and controls.

  **Firebase              User identity           Managed authentication
  Authentication**                                integration.

  **Cloud Firestore**     Cloud database          Stores application data
                                                  in a cloud document
                                                  database.

  **Cloudinary**          Image hosting           Handles crop-image
                                                  media uploads and
                                                  hosted image URLs.

  **Node.js**             Backend runtime         Runs separate
                                                  server-side application
                                                  services.

  **JavaScript**          Backend implementation  Implements AI and
                                                  translation server
                                                  logic.

  **Gradle**              Android build system    Dependency management
                                                  and APK build
                                                  automation.

  **CSV**                 Location datasets       Supplies structured
                                                  options for supported
                                                  location dropdowns.
  -----------------------------------------------------------------------

## 🏗️ 11. System Architecture

``` text
                         KRISHIBONDHU
                              |
                    Android Application
                              |
                   Kotlin + Jetpack Compose
                              |
          +-------------------+-------------------+
          |                   |                   |
     User Interface       App Logic          Local Assets
          |                   |                   |
   Farmer / Buyer       Language & Location   CSV Datasets
   Screens              Validation            (Block, PO,
   Settings             AI Crop Doctor UI      Village)
          |
          +-----------------------+
          |                       |
      Firebase                 Cloudinary
          |                       |
   +------+-------+          Crop Image Media
   |              |
Authentication  Firestore
                  |
          User / Listing Data

          Android client
                |
        +-------+--------+
        |                |
     AI Server     Translation Server
     Node.js          Node.js
        |                |
  AI provider or    Translation provider
  configured API    configured API
```

The diagram shows the logical responsibilities of the application and
its connected services. Actual network calls and available functions
depend on the current source implementation and backend configuration.

## 🗄️ 12. Data and Backend Design

### Firebase

Firebase is used for authentication and cloud application data.

-   **Firebase Authentication:** user identity and authentication state.
-   **Cloud Firestore:** application documents such as user and
    marketplace-related data.

The actual collection names and document fields should be taken from the
current application code and Firestore rules. Do not create or rename
production fields based only on this illustrative documentation.

### Cloudinary

Cloudinary is used for image hosting. The application can store or use
hosted image URLs with relevant application records.

### Backend environment configuration

Both backend folders contain configuration templates:

-   `ai-server/.env.example`
-   `translation-server/.env.example`

Copy the relevant example file to `.env` locally and fill in the values
required by that server. Never commit `.env` files or real API keys.

## 📂 13. Project Structure

The repository contains an Android application, separate backend
services, Firebase configuration and rules, and location data assets.

``` text
KrishiBondhu/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/in/krishibondhu/app/
│   │       │   ├── MainActivity.kt
│   │       │   ├── AiCropDoctor.kt
│   │       │   ├── AppLanguage.kt
│   │       │   ├── LocationData.kt
│   │       │   └── TranslationClient.kt
│   │       │
│   │       ├── assets/
│   │       │   └── location CSV files
│   │       │
│   │       ├── res/
│   │       └── AndroidManifest.xml
│   │
│   └── build.gradle.kts
│
├── ai-server/
│   ├── server.js
│   ├── package.json
│   ├── .env.example
│   └── .gitignore
│
├── translation-server/
│   ├── server.js
│   ├── package.json
│   ├── .env.example
│   └── .gitignore
│
├── firestore-rules-tests/
│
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

> This is a documentation-level overview of important project
> components, not an exhaustive listing of every resource, test, or
> generated file. Refer to the repository for the exact current tree.

## ⚙️ 14. How the Main Components Work

### A. Android UI

`MainActivity.kt` is the main application entry point and contains major
application UI and navigation logic.

### B. Language handling

`AppLanguage.kt` contains language-related application support. The UI
uses the selected language and the bilingual display convention
described above.

### C. Location handling

`LocationData.kt` supports location data and selection workflows. CSV
assets provide dropdown options for supported location fields.

### D. AI Crop Doctor

`AiCropDoctor.kt` contains the Android-side AI Crop Doctor component. AI
service availability depends on the configured backend and provider
credentials.

### E. Translation client

`TranslationClient.kt` provides the Android-side integration point for
the translation backend.

### F. Backend services

The `ai-server` and `translation-server` directories contain independent
Node.js server projects. Each server has its own `package.json` and
environment configuration template.

## 🔒 15. Security and Privacy

Security must be configured in both the Android application and its
connected services.

-   Do not commit `google-services.json` if repository policy treats it
    as a private project configuration file.
-   Never commit `.env` files, API keys, service-account files, or
    Firebase Admin credentials.
-   Keep privileged AI and translation provider credentials on the
    server.
-   Configure Firebase Authentication providers intentionally.
-   Apply Firestore Security Rules to restrict access to authenticated
    and authorized users.
-   Validate listing ownership on the server/database rules rather than
    trusting a client-provided owner ID.
-   Restrict Cloudinary upload presets and permissions.
-   Avoid storing unnecessary personal information.
-   Do not automatically retrieve or populate PIN Codes; users must
    enter them manually.
-   Review logs and error responses to ensure credentials and personal
    data are not exposed.

## 💻 16. Requirements

### Android development

-   Windows, macOS, or Linux development computer.
-   Android Studio.
-   JDK 17.
-   Android SDK compatible with the project configuration.
-   Gradle wrapper supplied by the repository, where available.
-   Internet connection for dependency resolution and cloud-service
    configuration.

### Backend development

-   Node.js and npm.
-   Firebase project and required Firebase configuration.
-   Cloudinary account and appropriately restricted upload
    configuration.
-   Provider credentials required by the AI and translation server
    implementations.

> Use the Gradle and Android Gradle Plugin versions declared by the
> project. The earlier project documentation references Gradle 8.7 and
> JDK 17; verify the checked-in build configuration if those versions
> have changed.

## 🚀 17. Setup and Installation

### Step 1 --- Clone the repository

``` bash
git clone https://github.com/subhadipchaulya123/KrishiBondhu.git
cd KrishiBondhu
```

### Step 2 --- Open the Android project

Open the repository folder in Android Studio and allow Gradle sync to
complete.

### Step 3 --- Configure Firebase

1.  Create or select a Firebase project.
2.  Register an Android application with the application ID:

``` text
in.krishibondhu.app
```

3.  Download the Firebase Android configuration file.
4.  Place it at the expected app configuration location:

``` text
app/google-services.json
```

5.  Enable the Firebase services required by the application, including
    Authentication and Cloud Firestore.
6.  Review `firestore.rules`, `storage.rules`, and the Firebase setup
    notes before deploying.

### Step 4 --- Configure Cloudinary

1.  Create or select a Cloudinary account.
2.  Configure the upload settings required by the app.
3.  Use restricted upload permissions and presets.
4.  Do not put a Cloudinary API secret in Android source code.

### Step 5 --- Configure the AI server

Open a terminal in the AI server folder:

``` bash
cd ai-server
npm install
```

Create a local `.env` file using `.env.example` as the template, then
fill in the variables required by `server.js`.

Start the server using the script defined in `package.json`, for
example:

``` bash
npm start
```

If the package does not define a `start` script, use the entry point
specified in its `package.json`.

### Step 6 --- Configure the translation server

Open another terminal:

``` bash
cd translation-server
npm install
```

Create a local `.env` file based on `.env.example` and configure the
required values.

Start the server using the script declared in `package.json`:

``` bash
npm start
```

### Step 7 --- Sync and build Android

Return to the repository root, open the project in Android Studio, and
select:

``` text
File → Sync Project with Gradle Files
```

Resolve any missing SDK or configuration requirements before building.

## 📦 18. Build the Android APK

From the project root in PowerShell:

``` powershell
.\gradlew.bat assembleDebug
```

The debug APK is normally generated at:

``` text
app/build/outputs/apk/debug/app-debug.apk
```

For a release build, configure signing securely and use the release
build task defined by the project. Do not commit signing keys or
passwords.

## 📲 19. Download and Install APK

If a release APK is published:

1.  Open the repository's GitHub Releases page.
2.  Select the required KrishiBondhu release.
3.  Download the APK asset.
4.  Open the downloaded file on an Android device.
5.  If required, allow installation from that source in Android
    settings.
6.  Install and launch the application.

**Releases:**
https://github.com/subhadipchaulya123/KrishiBondhu/releases

Only install APK files from a source you trust. A debug APK is intended
primarily for development and testing, not as a production distribution
build.

## 🧪 20. Testing and Verification

Before publishing a build, verify the following areas:

-   [ ] App launches successfully on a supported Android device.
-   [ ] Farmer and Buyer flows open correctly.
-   [ ] Language selection is saved and restored.
-   [ ] English and non-English bilingual ordering is correct.
-   [ ] Location fields appear in the required order for both roles.
-   [ ] All mandatory location fields show a clear required indicator.
-   [ ] Block, Post Office, and Village dropdowns load their supported
    CSV data.
-   [ ] PIN Code remains manual and accepts exactly six digits.
-   [ ] Password validation follows the documented policy wherever
    password creation/update is available.
-   [ ] Firebase Authentication works with the configured providers.
-   [ ] Firestore reads and writes obey the deployed security rules.
-   [ ] Cloudinary image upload works with restricted configuration.
-   [ ] AI server responds correctly when configured.
-   [ ] Translation server responds correctly when configured.
-   [ ] No private credentials are present in the repository or APK.
-   [ ] Backend errors are handled without crashing the Android
    application.

The repository also contains a `firestore-rules-tests` area for
Firestore security-rule testing. Run its tests according to the scripts
and instructions in that folder.

## 📝 21. Current Scope and Development Notes

KrishiBondhu is an actively developed project. Some capabilities depend
on Firebase configuration, backend environment variables, external
provider availability, and the specific APK build.

This README distinguishes between:

-   **Application components:** source modules and integrations present
    in the repository.
-   **Configured services:** features that require valid Firebase,
    Cloudinary, or backend settings.
-   **Future work:** improvements that are not guaranteed to be
    available in every build.

Do not interpret a component name or a roadmap item as proof that a
production service is deployed. Verify the relevant source code,
environment, and runtime behavior before making a production claim.

## 🗺️ 22. Roadmap

Potential development areas include:

-   [ ] Continue improving Farmer and Buyer workflows.
-   [ ] Expand marketplace and crop-listing functionality.
-   [ ] Extend location datasets and coverage beyond the currently
    included region.
-   [ ] Improve AI Crop Doctor responses and agricultural guidance.
-   [ ] Improve translation quality and language coverage.
-   [ ] Add robust offline and low-bandwidth behavior.
-   [ ] Expand automated UI and backend tests.
-   [ ] Review Firebase and media-storage security before production
    release.
-   [ ] Improve accessibility and usability for rural users.
-   [ ] Prepare a signed production release.

## 🤝 23. Contributing

Suggestions, bug reports, and contributions are welcome.

1.  Fork the repository.
2.  Create a feature branch.
3.  Make focused changes.
4.  Test the Android app and any affected backend service.
5.  Commit your changes with a clear message.
6.  Open a Pull Request describing the change.

Please do not include private credentials, local configuration files,
generated build folders, or backup archives in a contribution.

## 👨‍💻 24. Developer

**Subhadip Chaulya**

-   **University:** Adamas University

-   **Department:** Computer Science and Engineering

-   **Specialization:** Artificial Intelligence and Machine Learning

-   **Project:** KrishiBondhu

-   **GitHub:**
    [@subhadipchaulya123](https://github.com/subhadipchaulya123)

## 📄 25. License

No formal open-source license is specified in this README. Unless a
license file is added to the repository, the project should not be
assumed to be available for unrestricted reuse or redistribution.

------------------------------------------------------------------------

::: {align="center"}
### 🌱 KrishiBondhu --- Empowering Farmers Through Technology 🌾

**Built with ❤️ for the farming community.**
:::
