package com.example.daftarmahasiswa

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.daftarmahasiswa.model.AppDatabase
import com.example.daftarmahasiswa.model.Student
import com.example.daftarmahasiswa.model.StudentAdapter
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var studentAdapter: StudentAdapter

    // Deklarasi view sebagai variabel global agar bisa diakses di fungsi lain
    private lateinit var etNama: EditText
    private lateinit var etNim: EditText
    private lateinit var btnSave: Button
    private lateinit var rvStudent: RecyclerView

    // Variabel untuk melacak mode edit
    private var isEditMode = false
    private var studentToEdit: Student? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Inisialisasi View
        etNama = findViewById(R.id.etNama)
        etNim = findViewById(R.id.etNim)
        btnSave = findViewById(R.id.btnSave)
        rvStudent = findViewById(R.id.rvStudent)

        // 2. Inisialisasi Database
        db = AppDatabase.getDatabase(this)

        // 3. Setup RecyclerView & Adapter dengan Listener
        setupRecyclerView()

        // 4. Load Data Awal
        loadData()

        // 5. Aksi Tombol Simpan / Update
        btnSave.setOnClickListener {
            val nama = etNama.text.toString()
            val nim = etNim.text.toString()

            if (nama.isNotEmpty() && nim.isNotEmpty()) {
                if (isEditMode && studentToEdit != null) {
                    val updatedStudent = Student(
                        id = studentToEdit!!.id,
                        nama = nama,
                        nim = nim
                    )
                    updateStudent(updatedStudent)
                } else {
                    val newStudent = Student(nama = nama, nim = nim)
                    insertStudent(newStudent)
                }
            } else {
                Toast.makeText(this, "Nama dan NIM tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        // Inisialisasi adapter dengan Listener Interface yang kita buat di StudentAdapter
        studentAdapter = StudentAdapter(arrayListOf(), object : StudentAdapter.OnAdapterListener {
            override fun onDelete(student: Student) {
                // Panggil fungsi hapus ketika tombol sampah diklik
                deleteStudent(student)
            }

            override fun onEdit(student: Student) {
                // Panggil fungsi setup edit ketika item diklik
                setupEditMode(student)
            }
        })

        rvStudent.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = studentAdapter
        }
    }

    // --- FUNGSI CRUD DATABASE (COROUTINES) ---

    private fun loadData() {
        lifecycleScope.launch {
            val students = db.studentDao().getAllStudents()
            studentAdapter.setData(students)
        }
    }

    private fun insertStudent(student: Student) {
        lifecycleScope.launch {
            db.studentDao().insertStudent(student)
            loadData() // Refresh list
            clearInput() // Bersihkan form
            Toast.makeText(applicationContext, "Data Berhasil Disimpan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateStudent(student: Student) {
        lifecycleScope.launch {
            // Memanggil fungsi @Update di DAO
            db.studentDao().updateStudent(student)
            loadData() // Refresh list
            clearInput() // Reset form ke mode simpan
            Toast.makeText(applicationContext, "Data Berhasil Diupdate", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteStudent(student: Student) {
        lifecycleScope.launch {
            // Memanggil fungsi @Delete di DAO
            db.studentDao().deleteStudent(student)
            loadData() // Refresh list
            Toast.makeText(applicationContext, "Data Dihapus", Toast.LENGTH_SHORT).show()
        }
    }

    // --- FUNGSI HELPER UI ---

    // Menyiapkan tampilan saat masuk mode Edit
    private fun setupEditMode(student: Student) {
        isEditMode = true
        studentToEdit = student

        // Isi EditText dengan data yang mau diedit
        etNama.setText(student.nama)
        etNim.setText(student.nim)

        // Ubah teks tombol menjadi Update
        btnSave.text = "Update"
    }

    // Membersihkan input dan mengembalikan mode ke awal
    private fun clearInput() {
        etNama.text.clear()
        etNim.text.clear()

        isEditMode = false
        studentToEdit = null
        btnSave.text = "Simpan" // Kembalikan tombol jadi Simpan
    }
}