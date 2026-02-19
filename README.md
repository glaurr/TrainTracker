# 🚆 TrainTracker

A native Android application for tracking commutes and train journeys. 
The app allows users to log their routes, calculate distances, and get detailed statistics about the time and kilometers spent traveling.

## ✨ Key Features

* **⏱️ Live Mode (Timer):** Start the timer when boarding and stop it when getting off to automatically calculate the trip duration.
* **✍️ Manual Entry:** Forgot to start the timer? You can add past trips by selecting the exact date, departure, and arrival times.
* **📊 Detailed Statistics:** View the total kilometers and hours spent in the train, filtered by specific months or for the entire year.
* **📱 Interactive Widget:** Control your trip (Start/Stop) and see a summary of your journeys directly from your phone's home screen.
* **💾 Backup & Restore:** Export your local database to your phone storage or Google Drive and import it anytime so you never lose your history.
* **🌙 Hardcore Dark Mode:** A fully dark interface, optimized to reduce eye strain and save battery life on OLED screens.

## 📸 Screenshots

| Main Screen | Statistics | History |
| :---: | :---: | :---: |
| <img src="https://github.com/user-attachments/assets/4ce35065-86dc-4b0f-a20e-2866ed409418" width="250" /> | <img src="https://github.com/user-attachments/assets/5411c94e-2662-41fa-a5a0-93b48843bef7" width="250" /> | <img src="https://github.com/user-attachments/assets/6442d2a2-e843-462e-a4cc-269e56deeaa5" width="250" /> |



## 🛠️ Built With

* **Language:** Java
* **UI/Design:** XML (Native Android Views)
* **Database:** SQLite (Local trip management)
* **Architecture:** MVC (Model-View-Controller adapted for Android)

## ⚙️ How to Install

1. Download the latest `.apk` file from the **Releases** section (or build the project locally).
2. Transfer the file to your Android phone.
3. Allow installation from "Unknown sources" in your phone's security settings.
4. Install and enjoy the app!

## 📜 License

This project is licensed under the [MIT License](LICENSE) - see the LICENSE file for details.

## 🗺️ Roadmap (Upcoming Features)

Here are some of the planned features and improvements for future releases:

* **🌍 Multi-language Support:** Add full bilingual support (English & Romanian) by extracting and managing all text resources within localized `values/strings.xml` and `values-en/strings.xml` directories.
* **🚉 Dynamic Station Management:** Allow users to add, modify, or delete custom train stations directly from the app. This will include a feature to manually set and save the distance (in km) between new stations and existing ones.
* **🛡️ Safe Database Migrations:** Refactor the `onUpgrade` method in the SQLite `DatabaseHelper` to perform safe schema migrations (e.g., using `ALTER TABLE`) instead of dropping the database, ensuring zero data loss during app updates.
