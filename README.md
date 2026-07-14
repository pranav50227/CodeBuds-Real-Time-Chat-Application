# CodeBuds

CodeBuds is a production-ready social networking and chat application designed to connect people through shared interests. It features an offline-first architecture, real-time messaging, a personalized social feed, and an intelligent matching system called "Find Buds."

## 🚀 Overview

The application is built with modern Android development practices, focusing on performance, scalability, and a seamless user experience. By utilizing the **Repository Pattern** and **Room as a Single Source of Truth (SSoT)**, CodeBuds ensures that user data is always accessible, even without an active internet connection.

## ✨ Key Features

### 🔐 Authentication
- **Firebase Auth Integration**: Secure user registration and login.
- **Token Persistence**: JWT and Refresh tokens are securely stored using **Jetpack DataStore**, ensuring session continuity.

### 📱 Social Feed (Posts)
- **Interest-Based Content**: The feed dynamically fetches and displays posts that match the user's selected interests.
- **Rich Media Support**: Create and view posts with text, images, and tags.
- **Offline Availability**: All posts are cached locally in the Room database for offline viewing.

### 💬 Offline-First Chat System
- **Real-Time Sync**: Seamless integration with **Firestore** for instant message delivery.
- **Local Persistence**: Messages are first saved to Room and then synced to the cloud, providing a lag-free UI.
- **Media Attachments**: Support for image sharing within chat rooms.

### 🤝 Find Buds (Interest Matching)
- **Smart Queries**: Users can broadcast queries (text/images) to others who share similar interests.
- **Contextual Initiation**: Chats are initialized through query replies, linking the conversation directly to the user's specific need or question.

### 🔔 Notifications & Social Graph
- **Following System**: Ability to follow users and build a professional/social network.
- **Notification Center**: Real-time alerts for new followers, likes, and comments.
- **Follow Back**: Quick-action notifications to establish mutual connections.

## 🛠 Tech Stack

- **UI Framework**: Jetpack Compose (100% Kotlin)
- **Architecture**: MVVM with Repository Pattern
- **Local Database**: Room (SQL-based persistence)
- **Remote Backend**: Firebase (Firestore, Authentication, Storage)
- **Preference Storage**: Jetpack DataStore
- **Networking/Sync**: Kotlin Coroutines & Flow
- **Image Loading**: Coil
- **Dependency Injection**: Factory-based ViewModel injection

## 🏗 Architecture

CodeBuds follows a clean architecture approach:

1.  **Domain Layer**: Contains business logic and data models (`Post`, `Message`, `User`, `QueryBud`).
2.  **Data Layer**: Manages data sources. The `ChatRepository`, `PostRepository`, and `QueryRepository` handle the logic of syncing Firestore data into Room.
3.  **UI Layer**: Jetpack Compose screens observed through ViewModels. UI states are exposed as `StateFlow` to ensure reactive updates.

## 📁 Project Structure

```text
com.app.chatapp/
├── core/
│   ├── database/        # Room Database, Entities (Post, Message, Follow, etc.), and DAOs
│   ├── di/              # Dependency Injection logic
│   └── utils/           # Shared helpers and resource classes
├── data/
│   └── repository/      # Repository implementations (SSoT logic)
├── domain/
│   └── model/           # Business data models
├── features/
│   ├── auth/            # Login, SignUp, and Interest selection
│   ├── chatlist/        # Main chat list and archiving
│   ├── chatroom/        # Individual chat screens and messaging
│   ├── friends/         # Find Buds matching system
│   ├── notifications/   # Notification center
│   └── posts/           # Social feed and post creation
└── navigation/          # Navigation Graph and Route definitions
```

## ⚙️ Getting Started

1.  **Clone the repository**:
    ```bash
    git clone https://github.com/your-repo/codebuds.git
    ```
2.  **Firebase Setup**:
    -   Add your `google-services.json` to the `app/` directory.
    -   Enable Email/Password authentication in the Firebase Console.
    -   Setup Firestore Database and Storage rules.
3.  **Build and Run**:
    -   Open the project in **Android Studio (Ladybug or later)**.
    -   Sync Gradle and run the `:app` module.

## 📝 License

This project is licensed under the MIT License.
