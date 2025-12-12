package com.example.zd7_voroshilov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import database.CollegeDatabase
import java.lang.NumberFormatException

class AddTeacherFragment(val teacher:TeacherDbEntity?) : Fragment() {

    private lateinit var surnameEditText: EditText
    private lateinit var nameEditText: EditText
    private lateinit var lastnameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var loginEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var specsSpinner: Spinner
    private lateinit var salaryEditText: EditText
    private lateinit var hoursEditText: EditText
    private lateinit var addToTeacherButton: AppCompatButton
    private lateinit var addTeacherButton: AppCompatButton
    private lateinit var clearSpecs:AppCompatButton

    private lateinit var db: CollegeDatabase
    private val specsList = mutableListOf<SpecDbEntity>()
    private var selectedSpecId: Int = -1

    private data class PendingTeacherSpec(
        val specId: Int,
        val specTitle: String,
        val hours: Int
    )
    private val pendingTeacherSpecs = mutableListOf<PendingTeacherSpec>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = CollegeDatabase.getDb(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_teacher, container, false)

        surnameEditText = view.findViewById(R.id.surname)
        nameEditText = view.findViewById(R.id.name)
        lastnameEditText = view.findViewById(R.id.lastname)
        emailEditText = view.findViewById(R.id.email)
        loginEditText = view.findViewById(R.id.login)
        passwordEditText = view.findViewById(R.id.password)
        specsSpinner = view.findViewById(R.id.specs)
        hoursEditText = view.findViewById(R.id.hours)
        salaryEditText = view.findViewById(R.id.salary)
        addToTeacherButton = view.findViewById(R.id.add_to_stud)
        addTeacherButton = view.findViewById(R.id.add_student)

        clearSpecs = view.findViewById(R.id.clear_specs)

        if (teacher != null){
            clearSpecs.visibility = View.VISIBLE

            surnameEditText.setText(teacher.surname)
            nameEditText.setText(teacher.name)
            lastnameEditText.setText(teacher.lastname)
            emailEditText.setText(teacher.email)
            loginEditText.setText(teacher.login)
            passwordEditText.setText(teacher.password)
            salaryEditText.setText(teacher.salary.toString())

            Thread{
                val specs = db.getCollegeDao().getTeacherSpecsById(teacher.id)

                for(spec in specs){
                    pendingTeacherSpecs.add(
                        PendingTeacherSpec(
                            spec.spec_id,
                            "",
                            spec.hours
                        )
                    )
                }
            }.start()
        }

        loadSpecs()

        addToTeacherButton.setOnClickListener { addSpecToPendingList() }
        addTeacherButton.setOnClickListener { addTeacher() }

        clearSpecs.setOnClickListener{
            pendingTeacherSpecs.clear()
            Snackbar.make(view, "Очищено",Snackbar.LENGTH_SHORT).show()
        }

        return view
    }

    private fun loadSpecs() {
        Thread {
            val allSpecs = db.getCollegeDao().getAllSpecs()
            specsList.clear()
            specsList.addAll(allSpecs)

            activity?.runOnUiThread {
                val adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    specsList.map { it.title }
                )
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                specsSpinner.adapter = adapter

                specsSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long
                    ) {
                        selectedSpecId = specsList[position].id
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        selectedSpecId = -1
                    }
                }
            }
        }.start()
    }

    private fun addSpecToPendingList() {
        if (selectedSpecId == -1) {
            Snackbar.make(requireView(), "Выберите специальность", Snackbar.LENGTH_SHORT).show()
            return
        }

        val hoursText = hoursEditText.text.toString().trim()
        val hours = try {
            hoursText.toInt()
        } catch (e: NumberFormatException) {
            Snackbar.make(requireView(), "Введите часы (целое число)", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (hours <= 0) {
            Snackbar.make(requireView(), "Часы должны быть > 0", Snackbar.LENGTH_SHORT).show()
            return
        }

        val selectedSpec = specsList.firstOrNull { it.id == selectedSpecId }
        if (selectedSpec == null) {
            Snackbar.make(requireView(), "Не удалось найти специальность", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (pendingTeacherSpecs.any { it.specId == selectedSpecId }) {
            Snackbar.make(requireView(), "Эта специальность уже добавлена", Snackbar.LENGTH_SHORT).show()
            return
        }

        pendingTeacherSpecs.add(
            PendingTeacherSpec(
                specId = selectedSpecId,
                specTitle = selectedSpec.title,
                hours = hours
            )
        )

        hoursEditText.text.clear()
        Snackbar.make(requireView(), "Добавлено в список (${pendingTeacherSpecs.size})", Snackbar.LENGTH_SHORT).show()
    }

    private fun addTeacher() {
        val surname = surnameEditText.text.toString().trim()
        val name = nameEditText.text.toString().trim()
        val lastname = lastnameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val login = loginEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val salaryText = salaryEditText.text.toString().trim()

        if (surname.isEmpty() || name.isEmpty() || lastname.isEmpty()) {
            Snackbar.make(requireView(), "Заполните ФИО", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (email.isEmpty() || login.isEmpty() || password.isEmpty()) {
            Snackbar.make(requireView(), "Заполните email, login и password", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (pendingTeacherSpecs.isEmpty()) {
            Snackbar.make(requireView(), "Добавьте хотя бы одну специальность", Snackbar.LENGTH_SHORT).show()
            return
        }

        val salary = try {
            salaryText.toDouble()
        } catch (e: NumberFormatException) {
            Snackbar.make(requireView(), "Введите корректную зарплату", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (salary <= 0) {
            Snackbar.make(requireView(), "Зарплата должна быть > 0", Snackbar.LENGTH_SHORT).show()
            return
        }

        Thread {
            try {
                if (teacher != null){
                    db.getCollegeDao().deleteTeacher(teacher)
                }

                val newTeacher = TeacherDbEntity(
                    id = 0,
                    name = name,
                    surname = surname,
                    lastname = lastname,
                    salary = salary,
                    email = email,
                    login = login,
                    password = password
                )

                val teacherId = db.getCollegeDao().insertTeacher(newTeacher)

                pendingTeacherSpecs.forEach { pending ->
                    val teacherWithSpec = TeacherWithSpecDbEntity(
                        id = 0,
                        teacher_id = teacherId.toInt(),
                        spec_id = pending.specId,
                        hours = pending.hours
                    )
                    db.getCollegeDao().insertTeacherWithSpec(teacherWithSpec)
                }

                activity?.runOnUiThread {
                    Snackbar.make(requireView(), "Учитель успешно добавлен", Snackbar.LENGTH_SHORT).show()
                    clearForm()
                }
            } catch (e: Exception) {
                activity?.runOnUiThread {
                    Snackbar.make(requireView(), "Ошибка: ${e.message}", Snackbar.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun clearForm() {
        surnameEditText.text.clear()
        nameEditText.text.clear()
        lastnameEditText.text.clear()
        emailEditText.text.clear()
        loginEditText.text.clear()
        passwordEditText.text.clear()
        hoursEditText.text.clear()
        salaryEditText.text.clear()
        pendingTeacherSpecs.clear()
    }
}