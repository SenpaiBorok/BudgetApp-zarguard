# ZAR-Guard: Personal Budget Tracker 📱💸

Welcome to **ZAR-Guard**
A fun and engaging **Android budget tracker app** built with **Kotlin** in **Android Studio**! 🎉 This app helps users manage their finances, track spending habits, and achieve savings goals through a gamified experience. With a sleek user interface, Firebase-powered authentication, and offline data storage, ZAR-Guard makes budgeting both practical and enjoyable! 🚀

## 🌟 Features

- **🔐 Secure Login**: Users can sign in with a username and password using **Firebase Authentication**.
- **📊 Custom Categories**: Create personalized categories for expenses and budgets.
- **💵 Expense Tracking**: Log expenses with details like merchant name, amount, date, description, category and receipt.
- **📸 Photo Attachments**: Optionally add photos to expense entries for receipts or memories.
- **🎯 Savings Goals**: Set minimum and maximum monthly spending goals to stay on track.
- **📅 Flexible Reporting**: View expense lists and category-wise spending for any user-selected period.
- **🗄️ Offline Storage**: Data is securely stored using **Firebase** for offline access and synchronization.
- **🧪 Unit Testing**: Robust unit tests ensure app reliability.
- **🤖 GitHub Actions**: Automated CI/CD pipeline for running tests and ensuring code quality.

## 🛠️ Tech Stack

- **Language**: Kotlin 🦸‍♂️
- **Platform**: Android Studio 📱
- **Authentication**: Firebase Authentication 🔥
- **Database**: Firebase Realtime Database (offline support) 🗃️
- **CI/CD**: GitHub Actions ⚙️
- **UI**: Material Design for a polished, user-friendly interface 🎨

## 🚀 Getting Started

Follow these steps to set up and run **ZAR-Guard** locally:

### Prerequisites
- **Android Studio** (Latest version recommended)
- **Kotlin** plugin installed
- A **Firebase** project (for authentication and database)
- **Git** for cloning the repository

### Installation
1. **Clone the Repository**:
   ```bash
   git clone https://github.com/vcnmb-prog7313-2025-part-2-3-zarguard.git
   ```
2. **Open in Android Studio**:
   - Open Android Studio and select `Open an existing project`.
   - Navigate to the cloned `ZAR-Guard` folder.

3. **Set Up Firebase**:
   - Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
   - Add an Android app to your Firebase project and download the `google-services.json` file.
   - Place the `google-services.json` file in the `app/` directory of the project.
   - Enable Firebase Authentication (Email/Password) and Realtime Database in the Firebase Console.

4. **Sync and Build**:
   - Sync the project with Gradle by clicking `Sync Project with Gradle Files`.
   - Build and run the app on an emulator or physical device.

5. **Run Tests**:
   - Run unit tests via Android Studio or using:
     ```bash
     ./gradlew test
     ```

**GitHub Actions** automatically runs tests on every push or pull request to ensure code quality. Check the `.github/workflows/` directory for the CI/CD configuration.

## 📜 License

This project is licensed under the **MIT License**. See the [LICENSE](LICENSE) file for details.

## 🙌 Acknowledgments

- **Firebase** for seamless authentication and database support.
- **Android Studio** for an amazing development environment.
- **GitHub Actions** for automating testing and deployment.
- The ZAR-Guard team consisting of Chandler, Mud-dath-thir & Dhruv! 🙏

---

💰 **Track your finances with ZAR-Guard and make budgeting fun!** 💸

**YouTube Link!**
https://youtu.be/EqInxbaA7Fg

