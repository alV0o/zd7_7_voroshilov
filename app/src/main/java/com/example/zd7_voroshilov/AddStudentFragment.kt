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
import java.util.*

class AddStudentFragment(val student:StudentDbEntity?) : Fragment() {

    private lateinit var surnameEditText: EditText
    private lateinit var nameEditText: EditText
    private lateinit var lastnameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var loginEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var datePicker: DatePicker
    private lateinit var specEditText: EditText
    private lateinit var specsSpinner: Spinner
    private lateinit var budgetCheckBox: CheckBox
    private lateinit var groupNameEditText: EditText
    private lateinit var courseEditText: EditText
    private lateinit var manRadioButton: RadioButton
    private lateinit var womanRadioButton: RadioButton
    private lateinit var addSpecButton: Button
    private lateinit var addStudentButton: Button
    private lateinit var addToStudent:AppCompatButton
    private lateinit var clearSpecs:AppCompatButton

    private lateinit var db: CollegeDatabase
    private val specsList = mutableListOf<SpecDbEntity>()
    private var selectedSpecId: Int = -1

    private val pendingStudentSpecs = mutableListOf<PendingStudentSpec>()

    private data class PendingStudentSpec(
        val specId: Int,
        val specTitle: String,
        val budget: Boolean,
        val groupName: String,
        val course: Int
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = CollegeDatabase.getDb(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_student, container, false)

        surnameEditText = view.findViewById(R.id.surname)
        nameEditText = view.findViewById(R.id.name)
        lastnameEditText = view.findViewById(R.id.lastname)
        emailEditText = view.findViewById(R.id.email)
        loginEditText = view.findViewById(R.id.login)
        passwordEditText = view.findViewById(R.id.password)
        datePicker = view.findViewById(R.id.date_picker)
        specEditText = view.findViewById(R.id.spec)
        specsSpinner = view.findViewById(R.id.specs)
        budgetCheckBox = view.findViewById(R.id.idBudget)
        groupNameEditText = view.findViewById(R.id.group_name)
        courseEditText = view.findViewById(R.id.course)
        manRadioButton = view.findViewById(R.id.man)
        womanRadioButton = view.findViewById(R.id.woman)
        addSpecButton = view.findViewById(R.id.add_spec)
        addStudentButton = view.findViewById(R.id.add_student)
        addToStudent = view.findViewById(R.id.add_to_stud)

        clearSpecs = view.findViewById(R.id.clear_specs)

        if(student != null){
            clearSpecs.visibility = View.VISIBLE

            surnameEditText.setText(student.surname)
            nameEditText.setText(student.name)
            lastnameEditText.setText(student.lastname)
            emailEditText.setText(student.email)
            loginEditText.setText(student.login)
            passwordEditText.setText(student.password)

            val calendar = Calendar.getInstance()
            calendar.time = student.birthday

            datePicker.updateDate(
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            if(student.photo == "man") manRadioButton.isChecked = true
            else womanRadioButton.isChecked = true

            Thread{
                val specs = db.getCollegeDao().getStudentSpecsById(student.id)

                for(spec in specs){
                    pendingStudentSpecs.add(
                        PendingStudentSpec(
                            spec.spec_id,
                            "",
                            spec.budget,
                            spec.name_of_group,
                            spec.course
                        )
                    )
                }
            }.start()
        }


        loadSpecs()

        clearSpecs.setOnClickListener{
            pendingStudentSpecs.clear()
            Snackbar.make(view, "Очищено", Snackbar.LENGTH_SHORT).show()
        }

        addToStudent.setOnClickListener{
            addSpecToPendingList()
        }

        addSpecButton.setOnClickListener {
            addSpec()
        }

        addStudentButton.setOnClickListener {
            addStudent()
        }

        manRadioButton.setOnClickListener{
            womanRadioButton.isChecked = false
        }

        womanRadioButton.setOnClickListener{
            manRadioButton.isChecked = false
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

    private fun addSpec() {
        val specTitle = specEditText.text.toString().trim()
        if (specTitle.isEmpty()) {
            Snackbar.make(requireView(), "Введите название специальности", Snackbar.LENGTH_SHORT).show()
            return
        }

        Thread {

            val newSpec = SpecDbEntity(0, specTitle)
            val checkTitle = db.getCollegeDao().getSpecCountByTitle(specTitle)

            if (checkTitle == 0) {
                val specId = db.getCollegeDao().insertSpec(newSpec)
                loadSpecs()
                activity?.runOnUiThread {
                    specEditText.text.clear()
                    Snackbar.make(requireView(), "Специальность добавлена", Snackbar.LENGTH_SHORT)
                        .show()
                }
            }
            else{
                activity?.runOnUiThread {
                    Snackbar.make(requireView(), "Такая специальность есть!", Snackbar.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun addSpecToPendingList() {
        if (selectedSpecId == -1) {
            Snackbar.make(requireView(), "Выберите специальность", Snackbar.LENGTH_SHORT).show()
            return
        }

        val groupName = groupNameEditText.text.toString().trim()
        val courseText = courseEditText.text.toString().trim()

        if (groupName.isEmpty()) {
            Snackbar.make(requireView(), "Введите название группы", Snackbar.LENGTH_SHORT).show()
            return
        }

        val course = try {
            courseText.toInt()
        } catch (e: NumberFormatException) {
            Snackbar.make(requireView(), "Введите корректный курс", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (course < 1 || course > 6) {
            Snackbar.make(requireView(), "Курс должен быть от 1 до 6", Snackbar.LENGTH_SHORT).show()
            return
        }

        val selectedSpec = specsList.firstOrNull { it.id == selectedSpecId }
        if (selectedSpec == null) {
            Snackbar.make(requireView(), "Не удалось найти специальность", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (pendingStudentSpecs.any { it.specId == selectedSpecId }) {
            Snackbar.make(requireView(), "Эта специальность уже добавлена", Snackbar.LENGTH_SHORT).show()
            return
        }

        var isUsed = false
        for(specs in pendingStudentSpecs){
            if (specs.budget == true){
                isUsed = true
                break
            }
        }

        if (isUsed == true && budgetCheckBox.isChecked == true){
            Snackbar.make(requireView(), "Бюджет только 1!", Snackbar.LENGTH_SHORT).show()
        }
        else{
        pendingStudentSpecs.add(
            PendingStudentSpec(
                specId = selectedSpecId,
                specTitle = selectedSpec.title,
                budget = budgetCheckBox.isChecked,
                groupName = groupName,
                course = course
            )
        )

        groupNameEditText.text.clear()
        courseEditText.text.clear()
        budgetCheckBox.isChecked = false

        Snackbar.make(requireView(), "Добавлено в список (${pendingStudentSpecs.size})", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun addStudent() {
        val surname = surnameEditText.text.toString().trim()
        val name = nameEditText.text.toString().trim()
        val lastname = lastnameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val login = loginEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val groupName = groupNameEditText.text.toString().trim()
        val courseText = courseEditText.text.toString().trim()

        if (surname.isEmpty() || name.isEmpty() || lastname.isEmpty()) {
            Snackbar.make(requireView(), "Заполните ФИО", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (email.isEmpty() || login.isEmpty() || password.isEmpty()) {
            Snackbar.make(requireView(), "Заполните email, login и password", Snackbar.LENGTH_SHORT).show()
            return
        }

        if (pendingStudentSpecs.isEmpty()) {
            Snackbar.make(requireView(), "Добавьте хотя бы одну специальность", Snackbar.LENGTH_SHORT).show()
            return
        }

        val gender = if (manRadioButton.isChecked) "М" else if (womanRadioButton.isChecked) "Ж" else ""
        if (gender.isEmpty()) {
            Snackbar.make(requireView(), "Выберите пол", Snackbar.LENGTH_SHORT).show()
            return
        }

        val calendar = Calendar.getInstance()
        calendar.set(datePicker.year, datePicker.month, datePicker.dayOfMonth)
        val birthday = calendar.time


        val photo = if (gender == "М") "man" else "woman"

        Thread {
            try {

                if(student!=null){
                    db.getCollegeDao().deleteStudent(student)
                }

                val newStudent = StudentDbEntity(
                    id = 0,
                    name = name,
                    surname = surname,
                    lastname = lastname,
                    birthday = birthday,
                    photo = photo,
                    email = email,
                    login = login,
                    password = password
                )

                val studentId = db.getCollegeDao().insertStudent(newStudent)

                pendingStudentSpecs.forEach { pending ->
                    val studentWithSpec = StudentWithSpecDbEntity(
                        id = 0,
                        student_id = studentId.toInt(),
                        spec_id = pending.specId,
                        budget = pending.budget,
                        name_of_group = pending.groupName,
                        course = pending.course
                    )
                    db.getCollegeDao().insertStudentWithSpec(studentWithSpec)
                }

                activity?.runOnUiThread {
                    Snackbar.make(requireView(), "Студент успешно добавлен", Snackbar.LENGTH_SHORT).show()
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
        groupNameEditText.text.clear()
        courseEditText.text.clear()
        budgetCheckBox.isChecked = false
        manRadioButton.isChecked = false
        womanRadioButton.isChecked = false
        val calendar = Calendar.getInstance()
        datePicker.updateDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
    }
}