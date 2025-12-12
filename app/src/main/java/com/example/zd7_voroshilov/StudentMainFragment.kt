package com.example.zd7_voroshilov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment
import database.CollegeDatabase
import java.text.SimpleDateFormat
import java.util.*

class StudentMainFragment(val student:StudentDbEntity) : Fragment() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_student_main, container, false)

        val fio = view.findViewById<TextView>(R.id.fio)
        val birthday = view.findViewById<TextView>(R.id.birthday)
        val specsListView = view.findViewById<ListView>(R.id.specs)
        val photo = view.findViewById<ImageView>(R.id.photo)

        fio.text = "${student.surname} ${student.name} ${student.lastname}"
        
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        birthday.text = "Дата рождения: ${dateFormat.format(student.birthday)}"
        
        if (student.photo == "man") photo.setImageResource(R.drawable.man)
        else photo.setImageResource(R.drawable.woman)

        val db = CollegeDatabase.getDb(requireContext())
        Thread {
            val studentSpecs = db.getCollegeDao().getStudentSpecsById(student.id)
            val specsList = mutableListOf<String>()
            
            for (studentSpec in studentSpecs) {
                val spec = db.getCollegeDao().getSpecById(studentSpec.spec_id)
                val budgetText = if (studentSpec.budget) "Бюджет" else "Платное"
                specsList.add("${spec.title} - ${studentSpec.name_of_group}, курс ${studentSpec.course}, $budgetText")
            }
            
            activity?.runOnUiThread {
                if (specsList.isEmpty()) {
                    specsList.add("Специальности не найдены")
                }
                val adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_list_item_1,
                    specsList
                )
                specsListView.adapter = adapter
            }
        }.start()

        return view
    }

    override fun onStart() {
        super.onStart()
    }
}