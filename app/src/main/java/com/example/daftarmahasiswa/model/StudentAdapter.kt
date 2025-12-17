package com.example.daftarmahasiswa.model

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.daftarmahasiswa.R

class StudentAdapter(
    private val studentList: ArrayList<Student>,
    private val listener: OnAdapterListener // Listener untuk komunikasi ke Activity
) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    // Interface untuk menangani klik tombol edit dan hapus
    interface OnAdapterListener {
        fun onDelete(student: Student)
        fun onEdit(student: Student)
    }

    class StudentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val itemNama: TextView = view.findViewById(R.id.itemNama)
        val itemNim: TextView = view.findViewById(R.id.itemNim)
        // Pastikan Anda sudah menambahkan ImageView dengan ID btnDelete di item_student.xml
        val btnDelete: ImageView = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view = inflater.inflate(R.layout.item_student, parent, false)
        return StudentViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val student = studentList[position]

        // Set data ke TextView
        holder.itemNama.text = student.nama
        holder.itemNim.text = student.nim

        // Event Klik pada Ikon Sampah (Delete)
        holder.btnDelete.setOnClickListener {
            listener.onDelete(student)
        }

        // Event Klik pada Item List (Edit)
        holder.itemView.setOnClickListener {
            listener.onEdit(student)
        }
    }

    override fun getItemCount(): Int {
        return studentList.size
    }

    // Fungsi untuk memperbarui data adapter dari Activity
    fun setData(students: List<Student>) {
        studentList.clear()
        studentList.addAll(students)
        notifyDataSetChanged()
    }
}