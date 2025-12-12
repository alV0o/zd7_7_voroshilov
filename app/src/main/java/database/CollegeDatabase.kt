package database

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.zd7_voroshilov.SpecDbEntity
import com.example.zd7_voroshilov.StudentDbEntity
import com.example.zd7_voroshilov.StudentWithSpecDbEntity
import com.example.zd7_voroshilov.TeacherDbEntity
import com.example.zd7_voroshilov.TeacherWithSpecDbEntity

@Database(
    version = 2,
    entities = [
        SpecDbEntity::class,
        StudentDbEntity::class,
        StudentWithSpecDbEntity::class,
        TeacherDbEntity::class,
        TeacherWithSpecDbEntity::class
    ]
)
@TypeConverters(CollegeConverters::class)
abstract class CollegeDatabase:RoomDatabase() {
    abstract fun getCollegeDao(): CollegeDao

    companion object{
        val MIGRATION_FIX_FOREIGN_KEYS = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("PRAGMA foreign_keys=OFF")

                database.execSQL(
                    "CREATE TABLE students_with_spec_new (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "student_id INTEGER NOT NULL, " +
                            "spec_id INTEGER NOT NULL, " +
                            "budget INTEGER NOT NULL, " +
                            "name_of_group TEXT NOT NULL, " +
                            "course INTEGER NOT NULL, " +
                            "FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE, " +
                            "FOREIGN KEY(spec_id) REFERENCES specialities(id) ON DELETE CASCADE)"
                )

                database.execSQL(
                    "INSERT INTO students_with_spec_new " +
                            "(id, student_id, spec_id, budget, name_of_group, course) " +
                            "SELECT id, student_id, spec_id, budget, name_of_group, course " +
                            "FROM students_with_spec"
                )

                database.execSQL("DROP TABLE students_with_spec")

                database.execSQL("ALTER TABLE students_with_spec_new RENAME TO students_with_spec")

                database.execSQL(
                    "CREATE TABLE teachers_with_spec_new (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "teacher_id INTEGER NOT NULL, " +
                            "spec_id INTEGER NOT NULL, " +
                            "hours INTEGER NOT NULL, " +
                            "FOREIGN KEY(teacher_id) REFERENCES teachers(id) ON DELETE CASCADE, " +
                            "FOREIGN KEY(spec_id) REFERENCES specialities(id) ON DELETE CASCADE)"
                )

                database.execSQL(
                    "INSERT INTO teachers_with_spec_new " +
                            "(id, teacher_id, spec_id, hours) " +
                            "SELECT id, teacher_id, spec_id, hours " +
                            "FROM teachers_with_spec"
                )

                database.execSQL("DROP TABLE teachers_with_spec")
                database.execSQL("ALTER TABLE teachers_with_spec_new RENAME TO teachers_with_spec")

                database.execSQL("PRAGMA foreign_keys=ON")
            }
        }

        fun getDb(context: Context):CollegeDatabase{
            return Room.databaseBuilder(context.applicationContext, CollegeDatabase::class.java, "college.db")
                .addMigrations(MIGRATION_FIX_FOREIGN_KEYS)
                .build()
        }
    }


}