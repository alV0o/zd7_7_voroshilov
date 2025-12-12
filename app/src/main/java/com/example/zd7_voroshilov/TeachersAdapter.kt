package com.example.zd7_voroshilov

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class TeachersAdapter(private val onItemClick: (TeacherDbEntity) -> Unit): RecyclerView.Adapter<TeachersAdapter.TeachersViewHolder>() {
    var data:List<TeacherDbEntity> = emptyList()
        set(newValue){
            field = newValue
            notifyDataSetChanged()
        }

    var specsWithTeachers: List<TeacherWithSpecDbEntity> = emptyList()
        set(newValue) {
            field = newValue
            notifyDataSetChanged()
        }

    var specs: List<SpecDbEntity> = emptyList()
        set(newValue) {
            field = newValue
            notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):  TeachersViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.teacher_item, parent, false)
        return TeachersViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: TeachersViewHolder, position: Int) {
        holder.fio.text = "${data[position].surname} ${data[position].name} ${data[position].lastname} "

        var textSpecs = "Номер(-а) специальностей: "

        var allHours = 0

        val teacherSpecs = specsWithTeachers.filter { it.teacher_id == data[position].id }
        teacherSpecs.forEach { spec ->
            textSpecs += "${specs.filter { it.id  == spec.spec_id}[0].title} (${spec.hours} ч.), "
            allHours+=spec.hours
        }

        textSpecs.trim(',',' ')
        holder.specsWithHours.text = textSpecs

        val bonusHours = (allHours - 1440).coerceAtLeast(0)
        val bonus = data[position].salary * 0.01 * bonusHours / 50
        val finalSalary = data[position].salary + bonus


        holder.salary.text = "Основная зарплата: ${NumberFormat.getCurrencyInstance(Locale.getDefault()).format(data[position].salary)}"
        holder.salaryWithBonus.text = "Зарплата с премией: ${NumberFormat.getCurrencyInstance(Locale.getDefault()).format(finalSalary)}"
    }

    override fun getItemCount(): Int = data.size

    inner class TeachersViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val fio: TextView = itemView.findViewById(R.id.fio)
        val specsWithHours: TextView = itemView.findViewById(R.id.specs_with_hours)
        val salary: TextView = itemView.findViewById(R.id.salary)
        val salaryWithBonus: TextView = itemView.findViewById(R.id.salary_with_bonus)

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