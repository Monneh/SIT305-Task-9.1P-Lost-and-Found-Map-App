package com.example.lostandfound;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "lost_found.db";
    public static final int DATABASE_VERSION = 3;

    public static final String TABLE_ADVERTS = "adverts";
    public static final String COL_ID = "_id";
    public static final String COL_POST_TYPE = "post_type";
    public static final String COL_CATEGORY = "category";
    public static final String COL_NAME = "name";
    public static final String COL_CONTACT_NAME = "contact_name";
    public static final String COL_PHONE = "phone";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_ITEM_DATE = "item_date";
    public static final String COL_LOCATION = "location";
    public static final String COL_IMAGE_URI = "image_uri";
    public static final String COL_POSTED_AT = "posted_at";
    public static final String COL_LATITUDE = "latitude";
    public static final String COL_LONGITUDE = "longitude";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_ADVERTS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_POST_TYPE + " TEXT NOT NULL, "
                + COL_CATEGORY + " TEXT NOT NULL, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_CONTACT_NAME + " TEXT, "
                + COL_PHONE + " TEXT NOT NULL, "
                + COL_DESCRIPTION + " TEXT NOT NULL, "
                + COL_ITEM_DATE + " TEXT NOT NULL, "
                + COL_LOCATION + " TEXT NOT NULL, "
                + COL_IMAGE_URI + " TEXT NOT NULL, "
                + COL_POSTED_AT + " TEXT NOT NULL, "
                + COL_LATITUDE + " REAL NOT NULL, "
                + COL_LONGITUDE + " REAL NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ADVERTS);
        onCreate(db);
    }

    public long insertAdvert(Advert advert) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_POST_TYPE, advert.postType);
        values.put(COL_CATEGORY, advert.category);
        values.put(COL_NAME, advert.name);
        values.put(COL_CONTACT_NAME, advert.contactName);
        values.put(COL_PHONE, advert.phone);
        values.put(COL_DESCRIPTION, advert.description);
        values.put(COL_ITEM_DATE, advert.itemDate);
        values.put(COL_LOCATION, advert.location);
        values.put(COL_IMAGE_URI, advert.imageUri);
        values.put(COL_POSTED_AT, advert.postedAt);
        values.put(COL_LATITUDE, advert.latitude);
        values.put(COL_LONGITUDE, advert.longitude);
        return db.insert(TABLE_ADVERTS, null, values);
    }

    public List<Advert> getAdverts(String category) {
        List<Advert> adverts = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String selection = null;
        String[] args = null;
        if (category != null && !"All".equals(category)) {
            selection = COL_CATEGORY + " = ?";
            args = new String[]{category};
        }

        try (Cursor cursor = db.query(TABLE_ADVERTS, null, selection, args, null, null, COL_ID + " DESC")) {
            while (cursor.moveToNext()) {
                adverts.add(readAdvert(cursor));
            }
        }
        return adverts;
    }

    public Advert getAdvert(long id) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_ADVERTS, null, COL_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null)) {
            if (cursor.moveToFirst()) {
                return readAdvert(cursor);
            }
        }
        return null;
    }

    public int deleteAdvert(long id) {
        return getWritableDatabase().delete(TABLE_ADVERTS, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    private Advert readAdvert(Cursor cursor) {
        Advert advert = new Advert();
        advert.id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID));
        advert.postType = cursor.getString(cursor.getColumnIndexOrThrow(COL_POST_TYPE));
        advert.category = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY));
        advert.name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME));
        advert.contactName = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_NAME));
        advert.phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE));
        advert.description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION));
        advert.itemDate = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_DATE));
        advert.location = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION));
        advert.imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_URI));
        advert.postedAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_POSTED_AT));
        advert.latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATITUDE));
        advert.longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LONGITUDE));
        return advert;
    }
}
