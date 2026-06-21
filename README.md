# MyoMap

An offline-first, privacy-respecting Android fitness and nutrition application built with Jetpack Compose and Room. **MyoMap** uses a custom humanoid muscle recovery map to dynamically design daily workout splits and nutrition targets based on real-time muscle fatigue and personalized biometrics.

---

## 📖 Git Repository Description (Tagline)
> **An offline-first Android fitness & nutrition tracker featuring a dynamic humanoid muscle recovery map, progressive overload recommendations, and dynamic calorie/macro planning.**

---

## 🚀 Key Features

### 1. Humanoid Muscle Recovery Map
* **Visual Fatigue Tracker**: Built with a custom Jetpack Compose Canvas displaying front and back humanoid silhouettes.
* **Dynamic Color-Coding**: Muscle groups (Chest, Back, Legs, Core, Arms) change colors programmatically based on training volume (sets completed) in the past 48 hours:
  * 🟢 **Green (Recovered)**: 0 sets completed.
  * 🟡 **Yellow (Moderate fatigue)**: 1-3 sets completed.
  * 🔴 **Red (Fatigued)**: 4+ sets completed.
* **Overtraining Prevention**: The app automatically filters out fatigued (Red) muscle groups from your recommended daily workout splits.

### 2. Progressive Overload Engine
* **Calculated Progression**: Automatically suggests target weights and reps for your next workout based on your performance over the last 7 days.
* **Intelligent Increments**: If you completed $\ge 10$ reps at your maximum weight, it suggests a $\sim 5\%$ increase in weight (minimum +2.5 kg). Otherwise, it recommends increasing by +1 rep at the same weight.

### 3. Biometric Nutrition & Macro Planning
* **Mifflin-St Jeor Calculations**: Dynamically computes BMR (Basal Metabolic Rate) and TDEE (Total Daily Energy Expenditure) when user profile details (weight, height, age, activity level, and fitness goals) change.
* **Portion Size Generator (`DietGenerator`)**: Dynamically calculates and suggests specific daily food portions in grams (e.g., Oatmeal, Chicken Breast, Rice, Whey Protein, Salmon) to fit your precise target calorie and macronutrient budgets (30% Protein, 45% Carbs, 25% Fat).

### 4. Daily Dashboard & Logs
* **Workout Streak Tracker**: Keeps track of consecutive active days with a visual streak flame indicator.
* **Offline Food Library**: Pre-seeded database containing 15 common fitness foods for quick, offline-first food logging.
* **Water Hydration Log**: A simple widget to log daily water intake (cups) saved directly to Room.

---

## 🛠️ Architecture & Technology Stack

* **Language**: 100% Kotlin
* **UI Framework**: Jetpack Compose (Declarative UI)
* **Local Database**: Room DB (SQLite) with pre-seeded data, backing entities for:
  * `LoggedWorkout` (exercise history)
  * `FoodItem` (offline food database)
  * `LoggedMeal` (daily calorie logs)
  * `WaterLog` (hydration tracker)
* **Architecture Pattern**: MVVM (Model-View-ViewModel) with repository separation.
* **Testing Suite**: Robust Room CRUD tests, mathematical validation tests, and dynamic generator assertions.

---

## 💻 How to Run Locally

### Prerequisites
Make sure your Android Studio is installed and an emulator is running.

### 1. Configure the Environment
In your Command Prompt terminal inside Android Studio, set the JDK environment variable:
```cmd
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
```

### 2. Build and Install
Compile the app and install it directly on your running emulator:
```cmd
gradlew clean installDebug
```

### 3. Launch the App
Start the app on the emulator using `adb`:
```cmd
set PATH=%PATH%;C:\Users\kayab\AppData\Local\Android\Sdk\platform-tools
adb shell am start -n com.example.gymapp/com.example.gymapp.MainActivity
```
