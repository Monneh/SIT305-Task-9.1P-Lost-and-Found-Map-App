package com.example.lostandfound;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.AutocompletePrediction;
import com.google.android.libraries.places.api.model.AutocompleteSessionToken;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.FetchPlaceRequest;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.libraries.places.widget.PlaceAutocomplete;
import com.google.android.libraries.places.widget.PlaceAutocompleteActivity;

public class CreateAdvertActivity extends Activity {
    private static final int PICK_IMAGE_REQUEST = 1001;
    private static final int PLACE_AUTOCOMPLETE_REQUEST = 1002;
    private static final int LOCATION_PERMISSION_REQUEST = 2001;

    private DatabaseHelper databaseHelper;
    private FusedLocationProviderClient fusedLocationClient;
    private RadioGroup postTypeGroup;
    private Spinner categorySpinner;
    private EditText nameInput;
    private EditText contactNameInput;
    private EditText phoneInput;
    private EditText descriptionInput;
    private EditText dateInput;
    private EditText timeInput;
    private EditText locationInput;
    private ImageView selectedImage;
    private Button chooseImageButton;
    private TextView locationStatusText;
    private Uri imageUri;
    private double selectedLatitude;
    private double selectedLongitude;
    private boolean hasSelectedLocation;
    private AutocompleteSessionToken autocompleteSessionToken;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_advert);

        databaseHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        if (!TextUtils.isEmpty(BuildConfig.MAPS_API_KEY) && !Places.isInitialized()) {
            Places.initializeWithNewPlacesApiEnabled(getApplicationContext(), BuildConfig.MAPS_API_KEY);
        }
        postTypeGroup = findViewById(R.id.postTypeGroup);
        categorySpinner = findViewById(R.id.categorySpinner);
        nameInput = findViewById(R.id.nameInput);
        contactNameInput = findViewById(R.id.contactNameInput);
        phoneInput = findViewById(R.id.phoneInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        dateInput = findViewById(R.id.dateInput);
        timeInput = findViewById(R.id.timeInput);
        locationInput = findViewById(R.id.locationInput);
        selectedImage = findViewById(R.id.selectedImage);
        chooseImageButton = findViewById(R.id.chooseImageButton);
        locationStatusText = findViewById(R.id.locationStatusText);
        Button currentLocationButton = findViewById(R.id.currentLocationButton);
        Button saveButton = findViewById(R.id.saveButton);
        TextView backArrow = findViewById(R.id.backArrow);

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.categories_array,
                android.R.layout.simple_spinner_item
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);

        dateInput.setOnClickListener(v -> showDatePicker());
        timeInput.setOnClickListener(v -> showTimePicker());
        locationInput.setOnClickListener(v -> openPlaceAutocomplete());
        chooseImageButton.setOnClickListener(v -> openImagePicker());
        currentLocationButton.setOnClickListener(v -> getCurrentLocation());
        saveButton.setOnClickListener(v -> saveAdvert());
        backArrow.setOnClickListener(v -> finish());
    }

    private void openPlaceAutocomplete() {
        if (TextUtils.isEmpty(BuildConfig.MAPS_API_KEY)) {
            Toast.makeText(this, "Please add a Google Maps API key first.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new PlaceAutocomplete.IntentBuilder()
                .setCountries(Arrays.asList("AU"))
                .build(this);
        startActivityForResult(intent, PLACE_AUTOCOMPLETE_REQUEST);
    }

    private void getCurrentLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST
            );
            return;
        }

        CancellationTokenSource tokenSource = new CancellationTokenSource();
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.getToken())
                .addOnSuccessListener(this, location -> {
                    if (location == null) {
                        Toast.makeText(this, "Could not get current location.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    saveSelectedLocation(location);
                })
                .addOnFailureListener(this, e ->
                        Toast.makeText(this, "Could not get current location.", Toast.LENGTH_SHORT).show());
    }

    private void saveSelectedLocation(Location location) {
        selectedLatitude = location.getLatitude();
        selectedLongitude = location.getLongitude();
        hasSelectedLocation = true;
        locationInput.setText(String.format(
                Locale.getDefault(),
                "Current location (%.5f, %.5f)",
                selectedLatitude,
                selectedLongitude
        ));
        locationStatusText.setText(String.format(
                Locale.getDefault(),
                "Coordinates selected: %.5f, %.5f",
                selectedLatitude,
                selectedLongitude
        ));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission is needed for map posts.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> dateInput.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, month + 1, year)),
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> timeInput.setText(String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute)),
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );
        dialog.show();
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = copyImageToAppStorage(data.getData());
            selectedImage.setImageURI(imageUri);
            chooseImageButton.setText("Change Image");
        } else if (requestCode == PLACE_AUTOCOMPLETE_REQUEST && resultCode == RESULT_OK && data != null) {
            AutocompletePrediction prediction = PlaceAutocomplete.getPredictionFromIntent(data);
            autocompleteSessionToken = PlaceAutocomplete.getSessionTokenFromIntent(data);
            fetchSelectedPlace(prediction);
        } else if (requestCode == PLACE_AUTOCOMPLETE_REQUEST && resultCode == PlaceAutocompleteActivity.RESULT_ERROR && data != null) {
            Toast.makeText(this, PlaceAutocomplete.getResultStatusFromIntent(data).getStatusMessage(), Toast.LENGTH_SHORT).show();
        } else if (requestCode == PICK_IMAGE_REQUEST) {
            Toast.makeText(this, "Image selection cancelled.", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchSelectedPlace(AutocompletePrediction prediction) {
        PlacesClient placesClient = Places.createClient(this);
        List<Place.Field> fields = Arrays.asList(
                Place.Field.DISPLAY_NAME,
                Place.Field.FORMATTED_ADDRESS,
                Place.Field.LOCATION
        );
        FetchPlaceRequest request = FetchPlaceRequest.builder(prediction.getPlaceId(), fields)
                .setSessionToken(autocompleteSessionToken)
                .build();

        placesClient.fetchPlace(request)
                .addOnSuccessListener(response -> {
                    Place place = response.getPlace();
                    String address = place.getFormattedAddress();
                    locationInput.setText(TextUtils.isEmpty(address) ? place.getDisplayName() : address);
                    com.google.android.gms.maps.model.LatLng location = place.getLocation();
                    if (location != null) {
                        selectedLatitude = location.latitude;
                        selectedLongitude = location.longitude;
                        hasSelectedLocation = true;
                        locationStatusText.setText(String.format(
                                Locale.getDefault(),
                                "Coordinates selected: %.5f, %.5f",
                                selectedLatitude,
                                selectedLongitude
                        ));
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Could not get selected place.", Toast.LENGTH_SHORT).show());
    }

    private Uri copyImageToAppStorage(Uri sourceUri) {
        File imageFolder = new File(getFilesDir(), "post_images");
        if (!imageFolder.exists()) {
            imageFolder.mkdirs();
        }

        File imageFile = new File(imageFolder, "post_" + System.currentTimeMillis() + ".jpg");
        try (InputStream input = getContentResolver().openInputStream(sourceUri);
             OutputStream output = new FileOutputStream(imageFile)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while (input != null && (bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
            return Uri.fromFile(imageFile);
        } catch (Exception e) {
            Toast.makeText(this, "Could not copy selected image.", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void saveAdvert() {
        String name = nameInput.getText().toString().trim();
        String contactName = contactNameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String date = dateInput.getText().toString().trim();
        String time = timeInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String category = (String) categorySpinner.getSelectedItem();

        if (imageUri == null) {
            Toast.makeText(this, "Please upload an image for this post.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(location) || TextUtils.isEmpty(phone)) {
            Toast.makeText(this, "Please complete all required fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!hasSelectedLocation) {
            Toast.makeText(this, "Please tap Get Current Location for the map.", Toast.LENGTH_SHORT).show();
            return;
        }

        Advert advert = new Advert();
        advert.postType = postTypeGroup.getCheckedRadioButtonId() == R.id.radioFound ? "Found" : "Lost";
        advert.category = category;
        advert.name = name;
        advert.contactName = contactName;
        advert.phone = phone;
        advert.description = TextUtils.isEmpty(description) ? "No additional description." : description;
        advert.itemDate = buildItemDate(date, time);
        advert.location = location;
        advert.imageUri = imageUri.toString();
        advert.postedAt = new SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault()).format(new Date());
        advert.latitude = selectedLatitude;
        advert.longitude = selectedLongitude;

        long id = databaseHelper.insertAdvert(advert);
        if (id > 0) {
            Toast.makeText(this, "Advert saved.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, AdvertListActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Could not save advert.", Toast.LENGTH_SHORT).show();
        }
    }

    private String buildItemDate(String date, String time) {
        if (TextUtils.isEmpty(date) && TextUtils.isEmpty(time)) {
            return "Not provided";
        }
        if (TextUtils.isEmpty(time)) {
            return date;
        }
        if (TextUtils.isEmpty(date)) {
            return time;
        }
        return date + " " + time;
    }
}
