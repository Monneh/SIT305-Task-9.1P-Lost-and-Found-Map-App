# Foundify

Post it. Find it. Return it.

Foundify is an Android lost-and-found app built for SIT305 Tasks 7.1P and 9.1P. The app lets users create lost or found item adverts, upload an image, save the advert in SQLite, browse saved items, view item details, remove resolved adverts, and show item locations on a Google Map.

Task 9.1 extends the Task 7.1 app by adding geo features. Users can choose a location using Google Places autocomplete or use the device's current location. Saved adverts store latitude and longitude, so the app can show lost/found items as map markers and filter them by radius.

## Features

- Create lost or found item adverts
- Required image upload before saving
- Category field with list filtering
- SQLite storage using `SQLiteOpenHelper`
- Automatic posting date/time stamp
- Advert detail screen with remove action
- Location autocomplete using Google Places
- Get current location for advert location
- Store latitude and longitude for each advert
- Google Map screen with lost/found markers
- Marker item card showing advert details
- Radius-based map search using the user's current location

## Tech Stack

- Java
- XML layouts
- SQLite with `SQLiteOpenHelper`
- Google Maps SDK for Android
- Google Places SDK for Android
- Fused Location Provider

## How to Run

1. Open this folder in Android Studio.
2. Let Gradle sync the project.
3. Add your Google Maps API key to `local.properties`.

```properties
sdk.dir=C\:\\Users\\yourname\\AppData\\Local\\Android\\Sdk
MAPS_API_KEY=your_api_key_here
```

4. Make sure these APIs are enabled in Google Cloud:

- Maps SDK for Android
- Places API (New)

5. Run the `app` configuration on an emulator or Android device.

The emulator should use a Google Play or Google APIs system image for Google Maps, Places autocomplete, and current location features.

## Testing Notes

- Tap the Location field on Create Advert to test autocomplete.
- Tap Get Current Location to save the current GPS coordinates.
- Tap Show On Map from the home screen to view saved advert markers.
- Use the radius dropdown and My Location button to show only items within the selected distance.
- On an emulator, the current location is simulated. Set the emulator location manually if testing around Melbourne/Burwood.
