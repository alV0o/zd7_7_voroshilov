package com.example.zd7_voroshilov

import androidx.room.ColumnInfo
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "students_with_spec",
    foreignKeys = [
    ForeignKey(
        entity = StudentDbEntity::class,
        parentColumns = ["id"],
        childColumns = ["student_id"],
        onDelete = ForeignKey.CASCADE,
        onUpdate = ForeignKey.NO_ACTION
    ),
    ForeignKey(
        entity = SpecDbEntity::class,
        parentColumns = ["id"],
        childColumns = ["spec_id"],
        onDelete = ForeignKey.CASCADE,
        onUpdate = ForeignKey.NO_ACTION
    )
])
data class StudentWithSpecDbEntity (
    @PrimaryKey(autoGenerate = true)
    val id:Int = 0,
    @ColumnInfo(name="student_id")
    val student_id:Int,
    @ColumnInfo(name="spec_id")
    val spec_id:Int,
    @ColumnInfo(name="budget")
    var budget:Boolean,
    @ColumnInfo(name="name_of_group")
    var name_of_group:String,
    @ColumnInfo(name="course")
    var course:Int
)