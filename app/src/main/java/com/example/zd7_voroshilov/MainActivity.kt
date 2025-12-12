package com.example.zd7_voroshilov

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.constraintlayout.helper.widget.Carousel
import androidx.constraintlayout.motion.widget.MotionLayout
import com.google.android.material.snackbar.Snackbar
import database.CollegeDatabase

class MainActivity : AppCompatActivity() {

    private lateinit var motionLayout: MotionLayout
    private val states = listOf(
        R.id.state_student,
        R.id.state_teacher,
        R.id.state_admin
    )
    private var currentStateIndex = 1

    private var startX = 0f

    private lateinit var loginStudent:EditText
    private lateinit var emailStudent:EditText
    private lateinit var passwordStudent:EditText
    private lateinit var loginTeacher:EditText
    private lateinit var emailTeacher:EditText
    private lateinit var passwordTeacher:EditText
    private lateinit var loginAdmin:EditText
    private lateinit var emailAdmin:EditText
    private lateinit var passwordAdmin:EditText

    lateinit var pref: SharedPreferences

    private lateinit var studentBtn:AppCompatButton
    private lateinit var teacherBtn:AppCompatButton
    private lateinit var adminBtn:AppCompatButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val db= CollegeDatabase.getDb(this)

        motionLayout = findViewById(R.id.main)

        motionLayout.transitionToState(states[currentStateIndex])

        loginStudent = findViewById(R.id.login_student)
        emailStudent = findViewById(R.id.email_student)
        passwordStudent = findViewById(R.id.password_student)
        loginTeacher = findViewById(R.id.login_teacher)
        emailTeacher = findViewById(R.id.email_teacher)
        passwordTeacher = findViewById(R.id.password_teacher)
        loginAdmin = findViewById(R.id.login_admin)
        emailAdmin = findViewById(R.id.email_admin)
        passwordAdmin = findViewById(R.id.password_admin)

        studentBtn = findViewById(R.id.btn_student)
        teacherBtn = findViewById(R.id.btn_teacher)
        adminBtn = findViewById(R.id.btn_admin)

        pref = getPreferences(MODE_PRIVATE)
        loginAdmin.setText(pref.getString("login",""))
        emailAdmin.setText(pref.getString("email", ""))
        passwordAdmin.setText(pref.getString("password", ""))


        studentBtn.setOnClickListener{
            val login = loginStudent.text.toString().trim()
            val email = emailStudent.text.toString().trim()
            val password = passwordStudent.text.toString().trim()

            if (login.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Snackbar.make(findViewById(android.R.id.content), "Заполните все поля", Snackbar.LENGTH_SHORT).show()
            }
            else {
                Thread {
                    val students = db.getCollegeDao().getAllStudents()
                    var found = false

                    for (student in students) {
                        if (student.login == login && student.email == email && student.password == password) {
                            found = true
                            val intent =
                                Intent(this@MainActivity, ContainerActivity::class.java).apply {
                                    putExtra("USER_TYPE", "Student")
                                    putExtra("ID", student.id)
                                }
                            runOnUiThread {
                                startActivity(intent)
                            }
                            break
                        }
                    }

                    if (!found) {
                        runOnUiThread {
                            Snackbar.make(
                                findViewById(android.R.id.content),
                                "Такого студента нет.",
                                Snackbar.LENGTH_SHORT
                            ).show()
                        }
                    }
                }.start()
            }
        }

        teacherBtn.setOnClickListener{
            val login = loginTeacher.text.toString().trim()
            val email = emailTeacher.text.toString().trim()
            val password = passwordTeacher.text.toString().trim()

            if (login.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Snackbar.make(findViewById(android.R.id.content), "Заполните все поля", Snackbar.LENGTH_SHORT).show()
            }
            else {
                Thread {
                    val teachers = db.getCollegeDao().getAllTeachers()
                    var found = false

                    for (teacher in teachers) {
                        if (teacher.login == login && teacher.email == email && teacher.password == password) {
                            found = true
                            val intent =
                                Intent(this@MainActivity, ContainerActivity::class.java).apply {
                                    putExtra("USER_TYPE", "Teacher")
                                    putExtra("ID", teacher.id)
                                }
                            runOnUiThread {
                                startActivity(intent)
                            }
                            break
                        }
                    }

                    if (!found) {
                        runOnUiThread {
                            Snackbar.make(
                                findViewById(android.R.id.content),
                                "Такого учителя нет.",
                                Snackbar.LENGTH_SHORT
                            ).show()
                        }
                    }
                }.start()
            }
        }

        adminBtn.setOnClickListener{

            val login = loginAdmin.text.toString().trim()
            val email = emailAdmin.text.toString().trim()
            val password = passwordAdmin.text.toString().trim()

            if (login.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Snackbar.make(findViewById(android.R.id.content), "Заполните все поля", Snackbar.LENGTH_SHORT).show()
            }
            else {
                pref.edit()
                    .putString("login", login)
                    .putString("password", password)
                    .putString("email", email)
                    .apply()

                intent = Intent(this, ContainerActivity::class.java).apply {
                    putExtra("USER_TYPE", "Admin")
                }
                startActivity(intent)
            }
        }

    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                startX = event.x
                return true
            }
            MotionEvent.ACTION_UP -> {
                val diff = event.x - startX

                if (Math.abs(diff) > 100) {
                    if (diff > 0) {
                        goToPreviousState()
                    } else {
                        goToNextState()
                    }
                    motionLayout.transitionToState(states[currentStateIndex], 300)

                    return true
                }
            }
        }
        return super.onTouchEvent(event)
    }

    private fun goToNextState() {
        if (currentStateIndex < states.size - 1) {
            currentStateIndex++
        } else {
            currentStateIndex = 0
        }
    }

    private fun goToPreviousState() {
        if (currentStateIndex > 0) {
            currentStateIndex--
        } else {
            currentStateIndex = states.size - 1
        }
    }

}