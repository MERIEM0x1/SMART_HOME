package com.example.smarthome;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "SmartHome.db";
    public static final String TABLE_USERS = "users";

    private static final String TABLE_LED_CONTROLS = "led_controls";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_LABEL = "label";
    private static final String COLUMN_VPIN = "vpin";
    private static final String COLUMN_CREATED_AT = "created_at";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (email TEXT PRIMARY KEY, password TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_LED_CONTROLS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_LABEL + " TEXT, " +
                COLUMN_VPIN + " INTEGER, " +
                COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    public boolean addUser(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("email", email);
        contentValues.put("password", password);
        long result = db.insert(TABLE_USERS, null, contentValues);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE email=? AND password=?", new String[]{email, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }
    public ArrayList<String> getAllUsersEmails() {
        ArrayList<String> emails = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USERS,
                new String[]{"email"},
                null, null, null, null, null);

        while (cursor.moveToNext()) {
            emails.add(cursor.getString(0));
        }
        cursor.close();
        return emails;
    }
    public long addLedControl(String label, int vPin) {
        SQLiteDatabase db = this.getWritableDatabase();
        long id = -1;
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_LABEL, label);
            values.put(COLUMN_VPIN, vPin);
            id = db.insert(TABLE_LED_CONTROLS, null, values);
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error inserting into led_controls: " + e.getMessage());
        } finally {
            db.close();
        }
        return id;
    }

    public List<LedControl> getAllLedControls() {
        List<LedControl> ledControls = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(TABLE_LED_CONTROLS,
                    new String[]{COLUMN_ID, COLUMN_LABEL, COLUMN_VPIN, COLUMN_CREATED_AT},
                    null, null, null, null, COLUMN_CREATED_AT + " DESC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    LedControl control = new LedControl();
                    control.id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                    control.label = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LABEL));
                    control.vPin = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_VPIN));
                    control.createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT));
                    ledControls.add(control);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error querying led_controls: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return ledControls;
    }

    public int updateLedControl(int id, String label, int vPin) {
        SQLiteDatabase db = this.getWritableDatabase();
        int count = 0;
        try {
            ContentValues values = new ContentValues();
            values.put(COLUMN_LABEL, label);
            values.put(COLUMN_VPIN, vPin);
            count = db.update(TABLE_LED_CONTROLS, values, COLUMN_ID + " = ?",
                    new String[]{String.valueOf(id)});
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error updating led_controls: " + e.getMessage());
        } finally {
            db.close();
        }
        return count;
    }

    public void deleteLedControl(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_LED_CONTROLS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error deleting from led_controls: " + e.getMessage());
        } finally {
            db.close();
        }
    }
    public static class LedControl {
        public int id;
        public String label;
        public int vPin;
        public String createdAt;
    }
}