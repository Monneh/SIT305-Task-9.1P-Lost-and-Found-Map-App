package com.example.lostandfound;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class DetailActivity extends Activity {
    public static final String EXTRA_ADVERT_ID = "advert_id";

    private DatabaseHelper databaseHelper;
    private long advertId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        databaseHelper = new DatabaseHelper(this);
        advertId = getIntent().getLongExtra(EXTRA_ADVERT_ID, -1);
        showAdvert();
    }

    private void showAdvert() {
        Advert advert = databaseHelper.getAdvert(advertId);
        if (advert == null) {
            Toast.makeText(this, "Advert not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageView image = findViewById(R.id.detailImage);
        TextView title = findViewById(R.id.detailTitle);
        TextView category = findViewById(R.id.detailCategory);
        TextView posted = findViewById(R.id.detailPosted);
        TextView date = findViewById(R.id.detailDate);
        TextView location = findViewById(R.id.detailLocation);
        TextView phone = findViewById(R.id.detailPhone);
        TextView contactName = findViewById(R.id.detailContactName);
        TextView description = findViewById(R.id.detailDescription);
        TextView backArrow = findViewById(R.id.backArrow);
        TextView badge = findViewById(R.id.detailBadge);
        Button viewOnMapButton = findViewById(R.id.viewOnMapButton);
        Button removeButton = findViewById(R.id.removeButton);

        image.setImageURI(Uri.parse(advert.imageUri));
        badge.setText(advert.postType.toUpperCase());
        badge.setBackgroundResource("Found".equals(advert.postType) ? R.drawable.badge_found : R.drawable.badge_lost);
        title.setText(advert.name);
        category.setText(advert.category);
        posted.setText(advert.postedAt);
        date.setText(advert.itemDate);
        location.setText(advert.location);
        contactName.setText(advert.contactName == null || advert.contactName.isEmpty() ? "Not provided" : advert.contactName);
        phone.setText(advert.phone);
        description.setText(advert.description);
        backArrow.setOnClickListener(v -> finish());
        viewOnMapButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, MapActivity.class);
            intent.putExtra(MapActivity.EXTRA_FOCUS_ADVERT_ID, advert.id);
            startActivity(intent);
        });
        removeButton.setOnClickListener(v -> confirmRemove());
    }

    private void confirmRemove() {
        new AlertDialog.Builder(this)
                .setTitle("Remove advert")
                .setMessage("Remove this advert after the item has been returned?")
                .setPositiveButton("Remove", (dialog, which) -> {
                    databaseHelper.deleteAdvert(advertId);
                    Toast.makeText(this, "Advert removed.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
