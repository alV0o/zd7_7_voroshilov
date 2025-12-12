package com.example.zd7_voroshilov

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "students")
data class StudentDbEntity (
    @PrimaryKey (autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name="name")
    var name: String,
    @ColumnInfo(name="surname")
    var surname:String,
    @ColumnInfo(name="lastname")
    var lastname:String,
    @ColumnInfo(name="birthday")
    var birthday: Date,
    @ColumnInfo(name="photo")
    var photo:String,
    @ColumnInfo(name="email")
    var email:String,
    @ColumnInfo(name="login")
    var login:String,
    @ColumnInfo(name="password")
    var password:String
)