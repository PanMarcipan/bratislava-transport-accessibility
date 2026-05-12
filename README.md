# Transport Accessibility in Bratislava

## About the Project

This application visualizes transport accessibility across different areas of Bratislava.
It allows users to compare travel options (walking, car, public transport) based on **time** or **cost**.

The project was originally developed as a bachelor's thesis and later refactored.

---

## ✨ Features

* 🗺 Interactive map with clickable city areas
* ⏱ Travel time comparison (foot, car, public transport)
* 💰 Cost-based transport decision making
* 🚗 Fuel consumption & price calculation
* 🎫 Public transport ticket pricing (paper & e-tickets, discounts)
* 🌐 Optional integration with Google Directions API
* 💾 SQLite database for caching travel data

---

## 🏗 Architecture

The project follows a layered structure:

* **UI Layer** (`Transport`, JavaFX)
* **Service Layer** (`TravelService`) – business logic
* **Repository Layer** (`TravelRepository`) – database operations
* **API Layer** (`GoogleMapsService`) – external API communication

---

## 🛠 Tech Stack

* Java 17
* JavaFX
* Maven
* SQLite
* Gson
* Google Directions API

---

## 🚀 How to Run

### 1. Clone the repository

```bash
git clone https://github.com/PanMarcipan/bratislava-transport-accessibility.git
cd ddvb
```

### 2. Run the application (IntelliJ recommended)

* Open project in IntelliJ
* Use Maven panel:

    * `clean`
    * `install`
    * `javafx:run`

---

## 🔑 Google Maps API (Optional)

The app can fetch real travel data using Google Directions API.

Set environment variable:

**Windows:**

```cmd
set GOOGLE_MAPS_API_KEY=your_key
```

**Linux/Mac:**

```bash
export GOOGLE_MAPS_API_KEY=your_key
```

If not set, the application will use existing database data.

---

## 💾 Database

The database contains precomputed travel data to ensure the application works even without an API key.

On first run:

* the database is copied from resources
* stored locally as a writable file

---

## App Preview

![App Demo](./assets/live-preview.gif)

---

## Author

Filip Barančík
[GitHub Profile](https://github.com/PanMarcipan)

---

## License

This project is for educational purposes.
