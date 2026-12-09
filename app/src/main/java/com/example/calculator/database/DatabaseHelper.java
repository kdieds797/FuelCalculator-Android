package com.example.calculatortopliva.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "fuel_history.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE = "trips";
    public static final String COL_ID = "_id";
    public static final String COL_DATE = "date";
    public static final String COL_CAR = "car_name";
    public static final String COL_FUEL = "fuel_type";
    public static final String COL_DISTANCE = "distance";
    public static final String COL_LITERS = "liters";
    public static final String COL_COST = "cost";
    public static final String COL_REMAINING = "remaining";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_DATE + " INTEGER, " +
                COL_CAR + " TEXT, " +
                COL_FUEL + " TEXT, " +
                COL_DISTANCE + " REAL, " +
                COL_LITERS + " REAL, " +
                COL_COST + " REAL, " +
                COL_REMAINING + " REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    /** Сохранить поездку. Вызывать из фонового потока или через Executor. */
    public long saveTrip(String carName, String fuel,
                         double distance, double liters,
                         double cost, double remaining) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_DATE, System.currentTimeMillis());
        values.put(COL_CAR, carName);
        values.put(COL_FUEL, fuel);
        values.put(COL_DISTANCE, distance);
        values.put(COL_LITERS, liters);
        values.put(COL_COST, cost);
        values.put(COL_REMAINING, remaining);

        long id = db.insert(TABLE, null, values);
        db.close();
        return id;
    }

    /** Получить все поездки (новые сверху). */
    public List<TripRecord> getAllTrips() {
        List<TripRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE, null, null, null, null, null,
                COL_DATE + " DESC"
        );

        while (cursor.moveToNext()) {
            TripRecord r = new TripRecord();
            r.id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID));
            r.date = cursor.getLong(cursor.getColumnIndexOrThrow(COL_DATE));
            r.carName = cursor.getString(cursor.getColumnIndexOrThrow(COL_CAR));
            r.fuel = cursor.getString(cursor.getColumnIndexOrThrow(COL_FUEL));
            r.distance = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DISTANCE));
            r.liters = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LITERS));
            r.cost = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_COST));
            r.remaining = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_REMAINING));
            list.add(r);
        }

        cursor.close();
        db.close();
        return list;
    }

    public static class TripRecord {
        public long id;
        public long date;
        public String carName;
        public String fuel;
        public double distance;
        public double liters;
        public double cost;
        public double remaining;
    }
    /** Удалить всю историю поездок. */
    public void clearAllTrips() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE, null, null); // Удаляем все записи из таблицы
        db.close();
    }
}