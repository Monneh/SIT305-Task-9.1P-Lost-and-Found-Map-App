package com.example.lostandfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import android.app.Activity;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button createAdvertButton = findViewById(R.id.createAdvertButton);
        Button showItemsButton = findViewById(R.id.showItemsButton);
        Button showMapButton = findViewById(R.id.showMapButton);

        createAdvertButton.setOnClickListener(v -> startActivity(new Intent(this, CreateAdvertActivity.class)));
        showItemsButton.setOnClickListener(v -> startActivity(new Intent(this, AdvertListActivity.class)));
        showMapButton.setOnClickListener(v -> startActivity(new Intent(this, MapActivity.class)));
    }
}
