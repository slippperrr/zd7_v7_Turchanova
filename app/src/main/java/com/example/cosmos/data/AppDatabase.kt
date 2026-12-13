package com.example.cosmos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.RoomDatabase.Callback
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.cosmos.dao.StudentDao
import com.example.cosmos.dao.TeacherDao
import com.example.cosmos.entities.StudentEntity
import com.example.cosmos.entities.TeacherEntity

@Database(
    entities = [StudentEntity::class, TeacherEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun teacherDao(): TeacherDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "college_db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            insertDemoData(db)
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }

        private fun insertDemoData(db: SupportSQLiteDatabase) {
            db.execSQL("""
                INSERT INTO students
                (fio, birthDate, groupName, course, specialtyCode, isBudget, photoUri)
                VALUES
                ('Анна Смирнова', '15.03.2005', 'ИС-21', 2, '09.02.07', 1, NULL),
                ('Максим Иванов', '20.07.2004', 'ИС-22', 2, '09.02.07', 0, NULL),
                ('Елена Кузнецова', '11.11.2003', 'ДИ-31', 3, '54.02.01', 1, NULL)
            """.trimIndent())

            db.execSQL("""
                INSERT INTO teachers
                (fio, specialties, hours, salary)
                VALUES
                ('Ольга Петрова', 'Информатика', 1200, 45000),
                ('Сергей Волков', 'Программирование', 1500, 55000),
                ('Мария Соколова', 'Дизайн', 1300, 48000)
            """.trimIndent())
        }
    }
}
