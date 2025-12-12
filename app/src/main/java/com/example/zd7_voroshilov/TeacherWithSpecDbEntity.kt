package com.example.zd7_voroshilov

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "teachers_with_spec",
    foreignKeys = [
    ForeignKey(
        entity = TeacherDbEntity::class,
        parentColumns = ["id"],
        childColumns = ["teacher_id"],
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
data class TeacherWithSpecDbEntity(
    @PrimaryKey(autoGenerate = true)
    val id:Int = 0,
    @ColumnInfo(name="teacher_id")
    val teacher_id:Int,
    @ColumnInfo(name="spec_id")
    val spec_id:Int,
    @ColumnInfo(name="hours")
    var hours:Int
)
