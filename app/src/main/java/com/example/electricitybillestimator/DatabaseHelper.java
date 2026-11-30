package com.example.electricitybillestimator;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "ElectricityBills.db";
    private static final int DATABASE_VERSION = 1;
    public static final String TABLE_BILLS = "bills";
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_TOTAL = "total_charges";
    public static final String COL_REBATE_PERCENT = "rebate_percentage";
    public static final String COL_REBATE_AMOUNT = "rebate_amount";
    public static final String COL_FINAL_COST = "final_cost";
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT, " +
                COL_UNITS + " INTEGER, " +
                COL_TOTAL + " REAL, " +
                COL_REBATE_PERCENT + " INTEGER, " +
                COL_REBATE_AMOUNT + " REAL, " +
                COL_FINAL_COST + " REAL)";

        db.execSQL(createTable);
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }
    // Insert a new bill
    public long insertBill(String month, int units,
                           double totalCharges, int rebatePercentage,
                           double rebateAmount, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE_PERCENT, rebatePercentage);
        values.put(COL_REBATE_AMOUNT, rebateAmount);
        values.put(COL_FINAL_COST, finalCost);
        return db.insert(TABLE_BILLS, null, values);
    }
    // Retrieve all saved bills
    public Cursor getAllBills() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_BILLS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        );
    }
    // Retrieve one bill using its ID
    public Cursor getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_BILLS,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
    }
    // Update an existing bill
    public int updateBill(int id, String month, int units,
                          double totalCharges, int rebatePercentage,
                          double rebateAmount, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE_PERCENT, rebatePercentage);
        values.put(COL_REBATE_AMOUNT, rebateAmount);
        values.put(COL_FINAL_COST, finalCost);
        return db.update(
                TABLE_BILLS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }
    // Delete a saved bill
    public int deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(
                TABLE_BILLS,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }
}
