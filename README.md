# 🌿 FoodSaver — Reduce Waste, Save the Planet

A native Android application built with **Kotlin** and **XML** to help reduce food waste through smart inventory management, recipe suggestions, and food donation matching.

## 📱 Features

| Feature | Description |
|---------|-------------|
| **🔐 Authentication** | Email/password login & signup via Firebase Auth |
| **🏠 Dashboard** | Impact summary, expiring items alerts, quick actions |
| **📦 Inventory** | Track food items with categories (Fridge/Pantry/Freezer) and expiry dates |
| **🍳 Recipes** | Smart recipe suggestions from Spoonacular API based on your inventory |
| **❤️ Donate** | Find nearby NGOs via OpenStreetMap and donate surplus food |
| **📊 Analytics** | Track waste reduction, money saved, and donation impact with charts |

## 🏗️ Architecture

- **Pattern**: MVVM (Model-View-ViewModel)
- **Navigation**: Single-activity with Jetpack Navigation Component
- **Data Binding**: ViewBinding
- **Concurrency**: Kotlin Coroutines

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | XML Layouts + Material Design 3 |
| Backend | Firebase Auth + Firestore |
| Networking | Retrofit 2 + OkHttp |
| Images | Glide |
| Charts | MPAndroidChart |
| Location | Google Play Services |

## 📂 Project Structure

```
app/src/main/java/com/sudarshan/foodwasteapp/
├── data/
│   ├── model/         # Data classes (FoodItem, Recipe, NGO, etc.)
│   ├── remote/        # Retrofit API interfaces
│   └── repository/    # Business logic (Auth, Inventory, Recipe, Donation, Analytics)
├── ui/
│   ├── auth/          # Login & Signup
│   ├── home/          # Dashboard
│   ├── inventory/     # Food item management
│   ├── recipes/       # Recipe search & detail
│   ├── donate/        # Donation flow (Select → NGO → Confirm → History)
│   └── analytics/     # Impact dashboard with charts
├── FoodWasteApp.kt    # Application class
└── MainActivity.kt    # Single-activity host
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1) or newer
- JDK 17+
- Android SDK 34

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/sudarshan026/MAD-mimiproject.git
   ```

2. **Add Firebase config**
   - Go to [Firebase Console](https://console.firebase.google.com/)
   - Download `google-services.json` for your Android app
   - Place it in `app/google-services.json`

3. **Configure API keys** in `local.properties`:
   ```
   SPOONACULAR_API_KEY=your_spoonacular_api_key
   ```

4. **Build & Run** in Android Studio

## 📸 Screens

| Login | Home | Inventory | Recipes | Donate | Analytics |
|-------|------|-----------|---------|--------|-----------|
| Auth flow | Dashboard | Food tracking | Recipe matches | NGO selection | Impact charts |

## 📄 License

This project is for educational purposes.

---
Built with ❤️ for reducing food waste
