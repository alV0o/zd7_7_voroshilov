package com.example.zd7_voroshilov

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import database.CollegeDatabase

class ContainerActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_container)


        val db = CollegeDatabase.getDb(this)
        val userType = intent.getStringExtra("USER_TYPE") ?: ""

        val id = intent.getIntExtra("ID", 0)

        when(userType){
            "Student" -> {
                if (id > 0) {
                    Thread {
                        val student = db.getCollegeDao().getStudentById(id)
                        runOnUiThread {
                            val fragment = StudentMainFragment(student)
                            supportFragmentManager.beginTransaction()
                                .replace(R.id.fragment_container, fragment)
                                .commitNow()
                        }
                    }.start()
                }
            }
            "Teacher" -> {
                if (id > 0) {
                    Thread {
                        val teacher = db.getCollegeDao().getTeacherById(id)
                        runOnUiThread {
                            val fragment = TeacherMainFragment(teacher)
                            supportFragmentManager.beginTransaction()
                                .replace(R.id.fragment_container, fragment)
                                .commitNow()
                        }
                    }.start()
                }
            }
            "Admin" -> {
                val fragment = AdminMainFragment()
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commitNow()
            }
        }
    }
}