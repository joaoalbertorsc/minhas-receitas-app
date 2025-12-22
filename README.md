# [bootcamp challenge] Minhas Receitas App

**Minhas Receitas App** is an Android application designed to help users manage and discover cooking recipes. Whether you're a beginner or an experienced chef, this app provides a structured way to view ingredients and preparation steps for your favorite dishes.

## 🚀 Features

- **Recipe Management:** Browse through a collection of recipes.
- **Detailed View:** Access full recipe details, including:
  - List of ingredients.
  - Step-by-step preparation mode.
- **Offline Support:** Local storage ensures you can access your recipes even without an internet connection.
- **Modern UI:** Clean and intuitive interface built with Material Design.

## 🛠 Technologies & Tools

The project is built using modern Android development practices and the following stack:

- **Language:** [Kotlin](https://kotlinlang.org/)
- **Architecture:** Clean Architecture with MVVM (Model-View-ViewModel).
- **UI Components:** 
  - [View Binding](https://developer.android.com/topic/libraries/view-binding) for safe interaction with views.
  - [Navigation Component](https://developer.android.com/guide/navigation) for seamless app navigation.
  - [Material Design](https://material.io/design) components.
- **Local Database:** [Room](https://developer.android.com/training/data-storage/room) for robust local data persistence.
- **Networking:** 
  - [Retrofit](https://square.github.io/retrofit/) & [OkHttp](https://square.github.io/okhttp/) for API communication.
  - [Kotlinx Serialization](https://github.com/Kotlin/kotlinx.serialization) for JSON parsing.
- **Image Loading:** [Coil](https://coil-kt.github.io/coil/) for fast and lightweight image loading.
- **Asynchronous Work:** [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & [LiveData](https://developer.android.com/topic/libraries/architecture/livedata) for reactive data handling.

## 📂 Project Structure

The project follows a modular structure based on Clean Architecture principles:

- `data`: Contains data sources, repositories implementations, and database configurations (Room).
- `domain`: Contains business logic, use cases, and model definitions.
- `presentation`: UI layer containing Activities, Fragments, ViewModels, and Mappers.

## ⚙️ Requirements

- Android SDK 23 or higher.
- Android Studio Jellyfish | 2023.3.1 or newer.
- JDK 17.

---
*Este projeto foi desenvolvido com o propósito de facilitar a organização e consulta de receitas culinárias.*
