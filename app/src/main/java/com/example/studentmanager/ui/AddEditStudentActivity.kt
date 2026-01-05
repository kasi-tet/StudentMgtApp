package com.example.studentmanager.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.studentmanager.data.Student
import com.example.studentmanager.data.StudentDao
import com.example.studentmanager.data.StudentDatabaseHelper
import com.example.studentmanager.databinding.ActivityAddEditStudentBinding

class AddEditStudentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditStudentBinding
    private lateinit var dao: StudentDao
    private var studentId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditStudentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dao = StudentDao(StudentDatabaseHelper(this))
        studentId = intent.getIntExtra("student_id", -1).takeIf { it != -1 }

        if (studentId != null) {
            val student = dao.getStudentById(studentId!!)
            student?.let {
                binding.etName.setText(it.name)
                binding.etCourse.setText(it.course)
                binding.etEmail.setText(it.email)
                binding.etPhone.setText(it.phone)
            }
            binding.btnSave.visibility = View.GONE
            binding.btnEdit.visibility = View.VISIBLE

            binding.btnEdit.setOnClickListener {
                updateStudent()
            }
        } else {
            binding.btnSave.visibility = View.VISIBLE
            binding.btnEdit.visibility = View.GONE

            binding.btnSave.setOnClickListener {
                addStudent()
            }
        }
    }

    private fun addStudent() {
        val name = binding.etName.text.toString().trim()
        val course = binding.etCourse.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()

        var hasError = false
        if (name.isEmpty()) { binding.etName.error = "Name required"; hasError = true }
        if (course.isEmpty()) { binding.etCourse.error = "Course required"; hasError = true }
        if (email.isEmpty()) { binding.etEmail.error = "Email required"; hasError = true }
        if (phone.isEmpty()) { binding.etPhone.error = "Phone required"; hasError = true }

        if (hasError) return

        val newStudent = Student(0, name, course, email, phone)
        dao.addStudent(newStudent)
        Toast.makeText(this, "Student added successfully", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun updateStudent() {
        val name = binding.etName.text.toString().trim()
        val course = binding.etCourse.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()

        var hasError = false
        if (name.isEmpty()) { binding.etName.error = "Name required"; hasError = true }
        if (course.isEmpty()) { binding.etCourse.error = "Course required"; hasError = true }
        if (email.isEmpty()) { binding.etEmail.error = "Email required"; hasError = true }
        if (phone.isEmpty()) { binding.etPhone.error = "Phone required"; hasError = true }

        if (hasError) return

        val updatedStudent = Student(studentId!!, name, course, email, phone)
        dao.updateStudent(updatedStudent)
        Toast.makeText(this, "Student updated successfully", Toast.LENGTH_SHORT).show()
        finish()
    }
}
