package edu.uiuc.cs427app;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "cities.db";
    private static final int DATABASE_VERSION = 5; // Upgraded version to apply changes
    public static final String TABLE_CITIES = "cities";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_CITY_NAME = "city_name";
    public static final String COLUMN_THEME = "theme";

    private static final String DATABASE_CREATE = "CREATE TABLE " + TABLE_CITIES + " ("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_USERNAME + " TEXT, " // Changed NOT NULL to allow NULL values
            + COLUMN_PASSWORD + " TEXT, " // Changed NOT NULL to allow NULL values
            + COLUMN_CITY_NAME + " TEXT, " // Changed NOT NULL to allow NULL values
            + COLUMN_THEME + " TEXT);"; // Changed NOT NULL to allow NULL values

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(DATABASE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CITIES);
        onCreate(db);
    }
}
