package database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.zd7_voroshilov.SpecDbEntity
import com.example.zd7_voroshilov.StudentDbEntity
import com.example.zd7_voroshilov.StudentWithSpecDbEntity
import com.example.zd7_voroshilov.TeacherDbEntity
import com.example.zd7_voroshilov.TeacherWithSpecDbEntity

@Dao
interface CollegeDao {
    @Query("SELECT * FROM students")
    fun getAllStudents():List<StudentDbEntity>

    @Query("SELECT * FROM students WHERE id =:id")
    fun getStudentById(id:Int):StudentDbEntity

    @Query("SELECT * FROM teachers")
    fun getAllTeachers():List<TeacherDbEntity>

    @Query("SELECT * FROM teachers WHERE id =:id")
    fun getTeacherById(id:Int):TeacherDbEntity

    @Query("SELECT * FROM specialities")
    fun getAllSpecs():List<SpecDbEntity>

    @Query("SELECT * FROM students_with_spec")
    fun getStudentSpecs(): List<StudentWithSpecDbEntity>

    @Query("SELECT * FROM students_with_spec WHERE student_id = :studentId")
    fun getStudentSpecsById(studentId: Int): List<StudentWithSpecDbEntity>

    @Query("SELECT * FROM specialities WHERE id = :specId")
    fun getSpecById(specId: Int): SpecDbEntity

    @Query("SELECT COUNT(*) FROM specialities WHERE title = :specTitle")
    fun getSpecCountByTitle(specTitle: String): Int

    @Insert
    fun insertStudent(student: StudentDbEntity): Long

    @Insert
    fun insertStudentWithSpec(studentWithSpec: StudentWithSpecDbEntity)

    @Insert
    fun insertSpec(spec: SpecDbEntity): Long

    @Insert
    fun insertTeacher(teacher: TeacherDbEntity): Long

    @Insert
    fun insertTeacherWithSpec(teacherWithSpecDbEntity: TeacherWithSpecDbEntity)

    @Query("SELECT * FROM teachers_with_spec")
    fun getTeacherSpecs():List<TeacherWithSpecDbEntity>

    @Query("SELECT * FROM teachers_with_spec WHERE teacher_id = :teacherId")
    fun getTeacherSpecsById(teacherId: Int): List<TeacherWithSpecDbEntity>

    @Delete
    fun deleteStudent(student: StudentDbEntity)

    @Delete
    fun deleteTeacher(teacher: TeacherDbEntity)

    @Delete
    fun deleteSpecs(spec: SpecDbEntity)

}