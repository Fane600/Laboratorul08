package ro.pub.cs.systems.eim.lab08.calculatorwebservice.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import ro.pub.cs.systems.eim.lab08.calculatorwebservice.general.Constants

class OperationsDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "operations.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE operations (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "operator1 TEXT, " +
                    "operator2 TEXT, " +
                    "operation TEXT, " +
                    "method TEXT, " +
                    "result TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS operations")
        onCreate(db)
    }

    fun insertOperation(operator1: String, operator2: String, operation: String, method: String, result: String) {
        val values = ContentValues()
        values.put("operator1", operator1)
        values.put("operator2", operator2)
        values.put("operation", operation)
        values.put("method", method)
        values.put("result", result)
        writableDatabase.insert("operations", null, values)
    }

    fun logAllOperations() {
        val cursor = readableDatabase.rawQuery("SELECT * FROM operations", null)
        Log.d(Constants.TAG, "===== HISTORY =====")
        if (cursor.count == 0) {
            Log.d(Constants.TAG, "No operations saved")
        }
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val operator1 = cursor.getString(cursor.getColumnIndexOrThrow("operator1"))
            val operator2 = cursor.getString(cursor.getColumnIndexOrThrow("operator2"))
            val operation = cursor.getString(cursor.getColumnIndexOrThrow("operation"))
            val method = cursor.getString(cursor.getColumnIndexOrThrow("method"))
            val result = cursor.getString(cursor.getColumnIndexOrThrow("result"))
            Log.d(Constants.TAG, "#$id: $operator1 $operation $operator2 ($method) = $result")
        }
        cursor.close()
    }
}