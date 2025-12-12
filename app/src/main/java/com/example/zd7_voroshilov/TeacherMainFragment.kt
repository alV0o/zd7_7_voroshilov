package com.example.zd7_voroshilov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import database.CollegeDatabase
import java.text.NumberFormat
import java.util.Locale

class TeacherMainFragment(private val teacher: TeacherDbEntity) : Fragment() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_teacher_main, container, false)

        val fio = view.findViewById<TextView>(R.id.fio)
        val specsListView = view.findViewById<ListView>(R.id.specs)
        val salaryText = view.findViewById<TextView>(R.id.salary)
        val calcSalaryText = view.findViewById<TextView>(R.id.calc_salary)
        fio.text = "${teacher.surname} ${teacher.name} ${teacher.lastname}"

        val currency = NumberFormat.getCurrencyInstance(Locale.getDefault())
        salaryText.text = "Базовая зарплата: ${currency.format(teacher.salary)}"


        val db = CollegeDatabase.getDb(requireContext())
        Thread {
            val teacherSpecs = db.getCollegeDao().getTeacherSpecsById(teacher.id)
            val items = mutableListOf<String>()
            var totalHours = 0

            teacherSpecs.forEach { ts ->
                val spec = db.getCollegeDao().getSpecById(ts.spec_id)
                items.add("${spec.title} — ${ts.hours} ч.")
                totalHours += ts.hours
            }

            val bonusHours = (totalHours - 1440).coerceAtLeast(0)
            val bonus = teacher.salary * 0.01 * bonusHours / 50
            val finalSalary = teacher.salary + bonus

            activity?.runOnUiThread {
                if (items.isEmpty()) items.add("Специальности не найдены")
                specsListView.adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_list_item_1,
                    items
                )
                calcSalaryText.text = "Итоговая зарплата: ${currency.format(finalSalary)} (часы: $totalHours, бонус за ${bonusHours} ч.)"
            }
        }.start()

        val searchBtn:AppCompatButton = view.findViewById(R.id.search)

        searchBtn.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SearchStudentFragment())
                .commit()
        }

        return view
    }

    override fun onStart() {
        super.onStart()
    }
}