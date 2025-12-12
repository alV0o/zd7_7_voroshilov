package com.example.zd7_voroshilov

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment

class AdminMainFragment : Fragment() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_admin_main, container, false)

        val addStudent:AppCompatButton = view.findViewById(R.id.addStudent)

        addStudent.setOnClickListener{
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddStudentFragment(null))
                .commit()
        }

        val addTeacher:AppCompatButton = view.findViewById(R.id.addTeacher)

        addTeacher.setOnClickListener{
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AddTeacherFragment(null))
                .commit()
        }

        val findTeachers:AppCompatButton = view.findViewById(R.id.findTeachers)

        findTeachers.setOnClickListener{
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SearchTeacherFragment())
                .commit()
        }

        val findStudents:AppCompatButton = view.findViewById(R.id.findStudents)

        findStudents.setOnClickListener{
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