package com.example.zd7_voroshilov

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teachers")
data class TeacherDbEntity(
    @PrimaryKey(autoGenerate = true)
    val id:Int = 0,
    @ColumnInfo(name="name")
    var name:String,
    @ColumnInfo(name="surname")
    var surname:String,
    @ColumnInfo(name="lastname")
    var lastname:String,
    @ColumnInfo(name="salary")
    var salary:Double,
    @ColumnInfo(name="email")
    var email:String,
    @ColumnInfo(name="login")
    var login:String,
    @ColumnInfo(name="password")
    var password:String
)