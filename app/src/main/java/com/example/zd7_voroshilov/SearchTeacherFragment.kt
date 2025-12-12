package com.example.zd7_voroshilov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import database.CollegeDatabase

class SearchTeacherFragment : Fragment() {

    lateinit var db:CollegeDatabase
    lateinit var allTeachers:List<TeacherDbEntity>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = CollegeDatabase.getDb(requireContext())
    }
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_search_teacher, container, false)

        val listTeachers = view.findViewById<RecyclerView>(R.id.teachers_list)

        val adapter = TeachersAdapter{
                teacherDbEntity ->

            val items = arrayOf("Редактировать", "Удалить")

            AlertDialog.Builder(requireContext())
                .setTitle("${teacherDbEntity.surname} ${teacherDbEntity.name}")
                .setItems(items) { dialog, which ->
                    when (which) {
                        0 ->{
                            parentFragmentManager.beginTransaction()
                                .replace(R.id.fragment_container, AddTeacherFragment(teacherDbEntity))
                                .commit()
                        }
                        1 -> Thread {
                            db.getCollegeDao().deleteTeacher(teacherDbEntity)
                        }.start()
                    }
                }
                .show()

        }

        listTeachers.adapter = adapter
        listTeachers.layoutManager = LinearLayoutManager(requireContext())

        Thread {
            val teachers = db.getCollegeDao().getAllTeachers()
            val specsWithTeachers = db.getCollegeDao().getTeacherSpecs()
            val specs = db.getCollegeDao().getAllSpecs()

            activity?.runOnUiThread {
                adapter.data = teachers
                allTeachers = teachers
                adapter.specs = specs
                adapter.specsWithTeachers = specsWithTeachers
            }
        }.start()


        val searchBtn = view.findViewById<AppCompatButton>(R.id.search)
        val surnameText = view.findViewById<EditText>(R.id.surname)
        searchBtn.setOnClickListener {
            if(surnameText.text.toString().trim(' ').isNotEmpty()) {

                var teachersWithFilter = ArrayList<TeacherDbEntity>()

                for (teacher in allTeachers) {
                    if (teacher.surname.lowercase() == surnameText.text.toString().trim(' ').lowercase()) {
                        teachersWithFilter.add(teacher)
                    }
                }

                adapter.data = teachersWithFilter
            }
            else{
                adapter.data = allTeachers
            }
        }

        return view
    }

    override fun onStart() {
        super.onStart()
    }
}