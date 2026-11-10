package com.gem.expensetracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.gem.expensetracker.util.toTitleCase

@Database(entities = [Expense::class], version = 1, exportSchema = false)
abstract class ExpenseDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var INSTANCE: ExpenseDatabase? = null

        fun getInstance(context: Context): ExpenseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ExpenseDatabase::class.java,
                    "expense_tracker.db"
                ).addCallback(object : Callback() {
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        try {
                            val cursor = db.query("SELECT DISTINCT category FROM expenses")
                            val updates = mutableMapOf<String, String>()
                            while (cursor.moveToNext()) {
                                val oldCategory = cursor.getString(0) ?: continue
                                val newCategory = oldCategory.toTitleCase()
                                if (oldCategory != newCategory) {
                                    updates[oldCategory] = newCategory
                                }
                            }
                            cursor.close()
                            for ((oldCat, newCat) in updates) {
                                db.execSQL("UPDATE expenses SET category = ? WHERE category = ?", arrayOf(newCat, oldCat))
                            }
                        } catch (_: Exception) {
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
