package com.example.studentmanager.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studentmanager.R
import com.example.studentmanager.data.Student
import com.example.studentmanager.data.StudentDao
import com.example.studentmanager.data.StudentDatabaseHelper
import com.example.studentmanager.databinding.ActivityStudentManagerBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentManagerBinding
    private lateinit var dao: StudentDao
    private lateinit var adapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentManagerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        dao = StudentDao(StudentDatabaseHelper(this))

        adapter = StudentAdapter(
            students = dao.getAllStudents(),
            onClick = { student -> showStudentDetails(student) },
            onDelete = { student -> deleteStudent(student) }
        )

        binding.recyclerViewStudents.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewStudents.adapter = adapter

        binding.fabAddStudent.setOnClickListener {
            val intent = Intent(this, AddEditStudentActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.updateData(dao.getAllStudents())
    }

    private fun showStudentDetails(student: Student) {
        AlertDialog.Builder(this)
            .setTitle("Student Details")
            .setMessage(
                "Name: ${student.name}\n" +
                        "Course: ${student.course}\n" +
                        "Email: ${student.email}\n" +
                        "Phone: ${student.phone}"
            )
            .setPositiveButton("Edit") { _, _ ->
                val intent = Intent(this, AddEditStudentActivity::class.java)
                intent.putExtra("student_id", student.id)
                startActivity(intent)
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun deleteStudent(student: Student) {
        dao.deleteStudent(student.id)
        adapter.updateData(dao.getAllStudents())
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_student_manager, menu)

        val searchItem = menu?.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as SearchView

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterStudents(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterStudents(newText)
                return true
            }
        })

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return super.onOptionsItemSelected(item)
    }

    private fun filterStudents(query: String?) {
        val allStudents = dao.getAllStudents()
        val filtered = if (query.isNullOrBlank()) {
            allStudents
        } else {
            allStudents.filter { it.name.contains(query, ignoreCase = true) }
        }
        adapter.updateData(filtered)
    }
}
