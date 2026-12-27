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
  "cropName": "Rice",
  "quantity": "100 kg",
  "price": "2500",
  "imageUrl": "CLOUDINARY_IMAGE_URL"
}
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

Contributions, suggestions, and feedback are welcome.

If you would like to contribute:

1. Fork this repository.
2. Create a new branch.
3. Make your changes.
4. Commit your changes.
5. Open a Pull Request.

---

## 👨‍💻 Developer

**Subhadip Chaulya**

- 👤 **University:** Adamas University
- 👤 **Department:** Computer Science and Engineering
- 👤 **Specialization:** Artificial Intelligence and Machine Learning
- 📍 **Project:** KrishiBondhu

---

## 📄 License

This project is currently under development.

A formal open-source license can be added when the project is ready for public distribution.

---

<p align="center">
  <b>🌱 KrishiBondhu — Empowering Farmers Through Technology 🌾</b>
</p>

<p align="center">
  Made with ❤️ for the farming community.
</p>
