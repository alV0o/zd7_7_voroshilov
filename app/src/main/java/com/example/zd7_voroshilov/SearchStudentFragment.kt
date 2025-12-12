package com.example.zd7_voroshilov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.RadioButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import database.CollegeDatabase

class SearchStudentFragment : Fragment() {

    lateinit var db:CollegeDatabase
    lateinit var allStudents:List<StudentDbEntity>
    lateinit var allSpecs:List<StudentWithSpecDbEntity>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = CollegeDatabase.getDb(requireContext())
    }
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_search_student, container, false)

        val listStudents = view.findViewById<RecyclerView>(R.id.list_students)
        val adapter = StudentsAdapter{
            studentDbEntity ->

            val items = arrayOf("Редактировать", "Удалить")

            AlertDialog.Builder(requireContext())
                .setTitle("${studentDbEntity.surname} ${studentDbEntity.name}")
                .setItems(items) { dialog, which ->
                    when (which) {
                        0 ->{
                            parentFragmentManager.beginTransaction()
                                .replace(R.id.fragment_container, AddStudentFragment(studentDbEntity))
                                .commit()
                        }
                        1 -> Thread {
                            db.getCollegeDao().deleteStudent(studentDbEntity)
                        }.start()
                    }
                }
                .show()

        }

        listStudents.adapter = adapter
        listStudents.layoutManager = LinearLayoutManager(requireContext())

        Thread {
            val students = db.getCollegeDao().getAllStudents()
            val specs = db.getCollegeDao().getStudentSpecs()

            activity?.runOnUiThread {
                adapter.data = students
                allStudents = students
                adapter.specs = specs
                allSpecs = specs
            }
        }.start()



        val btnBySurname:RadioButton = view.findViewById(R.id.by_surname)
        val btnByGroup:RadioButton = view.findViewById(R.id.by_group)
        val filterText:EditText = view.findViewById(R.id.filter_text)

        btnBySurname.setOnClickListener {
            if(filterText.text.toString().trim(' ').isNotEmpty()) {
                btnByGroup.isChecked = false

                var studentsWithFilter = ArrayList<StudentDbEntity>()

                for (student in allStudents) {
                    if (student.surname.lowercase() == filterText.text.toString().trim(' ').lowercase()) {
                        studentsWithFilter.add(student)
                    }
                }

                adapter.data = studentsWithFilter
            }
            else{
                adapter.data = allStudents
                btnBySurname.isChecked = false
            }
        }

        btnByGroup.setOnClickListener {
            if(filterText.text.toString().trim(' ').isNotEmpty()) {
                btnBySurname.isChecked = false

                var studentsWithFilter = ArrayList<StudentDbEntity>()

                for (spec in allSpecs) {
                    if (spec.name_of_group.lowercase() == filterText.text.toString().trim(' ').lowercase()) {
                        for (student in allStudents) {
                            if (student.id == spec.student_id) {
                                studentsWithFilter.add(student)
                            }
                        }
                    }
                }

                adapter.data = studentsWithFilter
            }
            else{
                adapter.data = allStudents
                btnByGroup.isChecked = false
            }
        }


        return view
    }

    override fun onStart() {
        super.onStart()
    }
}