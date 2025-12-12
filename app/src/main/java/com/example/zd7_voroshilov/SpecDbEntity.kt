package com.example.zd7_voroshilov

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "specialities")
data class SpecDbEntity (
    @PrimaryKey (autoGenerate = true)
    val id:Int,
    @ColumnInfo(name= "title")
    val title:String
)