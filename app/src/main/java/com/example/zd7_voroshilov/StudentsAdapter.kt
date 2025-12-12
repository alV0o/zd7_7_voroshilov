package com.example.zd7_voroshilov

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import database.CollegeDatabase

class StudentsAdapter(private val onItemClick: (StudentDbEntity) -> Unit):RecyclerView.Adapter<StudentsAdapter.StudentsViewHolder>() {

    var data:List<StudentDbEntity> = emptyList()
        set(newValue){
            field = newValue
            notifyDataSetChanged()
        }

    var specs: List<StudentWithSpecDbEntity> = emptyList()
        set(newValue) {
            field = newValue
            notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentsViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.student_item, parent, false)
        return StudentsViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: StudentsViewHolder, position: Int) {
        holder.fio.text = "${data[position].surname} ${data[position].name} ${data[position].lastname} "
        if (data[position].photo == "man") holder.photo.setImageResource(R.drawable.man)
        else holder.photo.setImageResource(R.drawable.woman)

        var textGroups = "Группa(-ы): "
        var textCourses = "Курс(-ы): "

        val studentSpecs = specs.filter { it.student_id == data[position].id }
        studentSpecs.forEach { spec ->
            textGroups += "${spec.name_of_group}, "
            textCourses += "${spec.course}, "
        }

        textGroups = textGroups.trimEnd(',', ' ')
        textCourses = textCourses.trimEnd(',', ' ')

        holder.groups.text = textGroups
        holder.courses.text = textCourses

    }

    override fun getItemCount(): Int = data.size

    inner class StudentsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val photo: ImageView = itemView.findViewById(R.id.photo)
        val fio:TextView = itemView.findViewById(R.id.fio)
        val groups:TextView = itemView.findViewById(R.id.groups)
        val courses:TextView = itemView.findViewById(R.id.courses)

        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(data[position])
                }
            }
        }
    }
}