package com.example.ebillestimator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "bills.db";
    private static final int DB_VERSION = 1;
    private static final String T = "bills";

    public DbHelper(Context c) {
        super(c, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "month_index INTEGER NOT NULL,"
                + "month TEXT NOT NULL,"
                + "units INTEGER NOT NULL,"
                + "total REAL NOT NULL,"
                + "rebate REAL NOT NULL,"
                + "final_cost REAL NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int o, int n) {
        db.execSQL("DROP TABLE IF EXISTS " + T);
        onCreate(db);
    }

    private ContentValues values(Bill b) {
        ContentValues v = new ContentValues();
        v.put("month_index", b.monthIndex);
        v.put("month", b.month);
        v.put("units", b.units);
        v.put("total", b.total);
        v.put("rebate", b.rebate);
        v.put("final_cost", b.finalCost);
        return v;
    }

    public long insert(Bill b) {
        return getWritableDatabase().insert(T, null, values(b));
    }

    public int update(Bill b) {
        return getWritableDatabase().update(T, values(b), "id=?", new String[]{String.valueOf(b.id)});
    }

    public int delete(long id) {
        return getWritableDatabase().delete(T, "id=?", new String[]{String.valueOf(id)});
    }

    private Bill from(Cursor c) {
        Bill b = new Bill();
        b.id = c.getLong(c.getColumnIndexOrThrow("id"));
        b.monthIndex = c.getInt(c.getColumnIndexOrThrow("month_index"));
        b.month = c.getString(c.getColumnIndexOrThrow("month"));
        b.units = c.getInt(c.getColumnIndexOrThrow("units"));
        b.total = c.getDouble(c.getColumnIndexOrThrow("total"));
        b.rebate = c.getDouble(c.getColumnIndexOrThrow("rebate"));
        b.finalCost = c.getDouble(c.getColumnIndexOrThrow("final_cost"));
        return b;
    }

    public Bill get(long id) {
        Cursor c = getReadableDatabase().query(T, null, "id=?", new String[]{String.valueOf(id)},
                null, null, null);
        try {
            return c.moveToFirst() ? from(c) : null;
        } finally {
            c.close();
        }
    }

    public List<Bill> getAll() {
        List<Bill> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query(T, null, null, null, null, null,
                "month_index ASC, id ASC");
        while (c.moveToNext()) list.add(from(c));
        c.close();
        return list;
    }
}
