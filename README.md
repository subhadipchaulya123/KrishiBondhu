# 🌱 KrishiBondhu (কৃষিবন্ধু)

### A Smart Digital Platform for Farmers

KrishiBondhu is an Android application designed to help farmers connect with buyers, manage crop listings, and access useful agricultural services through a simple and user-friendly mobile platform.

The main goal of KrishiBondhu is to make agricultural information and digital marketplace services more accessible to farmers, especially in rural areas.

---

## 📱 About the Project

**KrishiBondhu (কৃষিবন্ধু)** aims to create a digital bridge between farmers and buyers.

Through this application, farmers can create crop listings, upload crop images, and manage their agricultural products. The application uses Firebase for authentication and cloud database services, while Cloudinary handles image uploads and storage.

The project is being developed with a focus on simplicity, accessibility, and future AI-powered agricultural assistance.

---

## ✨ Features

### Implemented / Project Integration

- 📱 Android application built with Kotlin.
- 🎨 Modern user interface using Jetpack Compose.
- 🔥 Firebase integration.
- 🔐 Firebase Authentication integration.
- ☁️ Cloudinary integration for image uploads.
- 🗄️ Cloud Firestore database integration.
- 🌾 Farmer and buyer marketplace data structure.
- 🖼️ Crop image upload support.
- 📦 Crop listing data management.
- 🌐 Bengali and English app-name support.
- 🚀 Android APK build support.

> Note: Individual features may still be under development or testing. Their availability depends on the current application build.

### Planned Features

- 📲 Mobile number authentication with OTP.
- 🔑 Email and password authentication.
- 🔵 Google Sign-In.
- 👨‍🌾 Farmer and buyer profile management.
- 🌿 Crop listing and marketplace improvements.
- 🤖 AI-powered Crop Doctor.
- 🎤 Bengali voice input and assistance.
- 🌦️ Weather information and agricultural advisory.
- 🌍 Multilingual support.
- 🔔 Notifications and important agricultural updates.

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Android application development |
| Jetpack Compose | Modern Android UI |
| Android SDK | Android application platform |
| Firebase Authentication | User authentication |
| Cloud Firestore | Cloud database |
| Cloudinary | Image upload and media storage |
| Gradle | Build automation |
| Material Design | UI components and styling |

---

## 🏗️ Project Architecture

KrishiBondhu uses cloud-based services to manage authentication, application data, and uploaded images.

```text
                 KrishiBondhu
                      |
              Android Application
                      |
               Kotlin + Compose
                      |
          +-----------+-----------+
          |                       |
     Firebase                  Cloudinary
          |                       |
   +------+-------+          Crop Images
   |              |
Authentication  Firestore
                  |
           +------+------+
           |             |
          Users        Listings
```

### Firebase Collections

The application uses Cloud Firestore collections such as:

**1. `users`**

Stores user-related information.

**2. `listings`**

Stores crop listing information.

A listing should be associated with its authenticated owner through the `ownerId` field.

---

## 📂 Project Structure

The main Android project follows a structure similar to:

```text
KrishiBondhu/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── in/
│   │       │       └── krishibondhu/
│   │       │           └── app/
│   │       │
│   │       ├── res/
│   │       │   ├── drawable/
│   │       │   ├── mipmap/
│   │       │   └── values/
│   │       │
│   │       └── AndroidManifest.xml
│   │
│   └── build.gradle.kts
│
├── gradle/
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
└── README.md
```

*The exact source-file and resource structure may vary.*

---

## ⚙️ Requirements

Before running the project, make sure you have:

- Android Studio
- JDK 17
- Android SDK
- Gradle 8.7
- A Firebase project
- A Cloudinary account

---

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/subhadipchaulya123/KrishiBondhu.git
```

### 2. Open the Project

Open the cloned project directory in Android Studio.

### 3. Configure Firebase

1. Create a Firebase project.
2. Register an Android application.
3. Use the application ID:

```text
in.krishibondhu.app
```

4. Download the `google-services.json` file.
5. Place it inside the `app/` directory.

```text
KrishiBondhu/
└── app/
    └── google-services.json
```

6. Enable the required Firebase services:
   - Authentication
   - Cloud Firestore

### 4. Configure Cloudinary

1. Create a Cloudinary account.
2. Get your Cloud Name.
3. Configure an unsigned upload preset.
4. Set the appropriate upload configuration in the application.

**Security note:** Never place your Cloudinary API secret or other private credentials inside the Android application or upload them to GitHub.

### 5. Sync Gradle

Open Android Studio and select:

```text
File → Sync Project with Gradle Files
```

### 6. Build the Application

Using Android Studio:

```text
Build → Make Project
```

Or using PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

### 7. Generate APK

After a successful build, the debug APK will be available at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 🔥 Firebase Database Structure

Example listing document:

```json
{
  "ownerId": "AUTHENTICATED_USER_UID",
  "crop
