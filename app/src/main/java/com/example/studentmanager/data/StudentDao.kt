package com.example.studentmanager.data

import android.content.ContentValues

class StudentDao(private val dbHelper: StudentDatabaseHelper) {

    fun getAllStudents(): List<Student> {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM students", null)
        val students = mutableListOf<Student>()
        while (cursor.moveToNext()) {
            students.add(
                Student(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    course = cursor.getString(cursor.getColumnIndexOrThrow("course")),
                    email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                    phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"))
                )
            )
        }
        cursor.close()
        return students
    }

    fun addStudent(student: Student) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("name", student.name)
            put("course", student.course)
            put("email", student.email)
            put("phone", student.phone)
        }
        db.insert("students", null, values)
    }

    fun updateStudent(student: Student) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("name", student.name)
            put("course", student.course)
            put("email", student.email)
            put("phone", student.phone)
        }
        db.update("students", values, "id=?", arrayOf(student.id.toString()))
    }

    fun deleteStudent(id: Int) {
        val db = dbHelper.writableDatabase
        db.delete("students", "id=?", arrayOf(id.toString()))
    }

    fun getStudentById(id: Int): Student? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM students WHERE id=?", arrayOf(id.toString()))
        return if (cursor.moveToFirst()) {
            Student(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                course = cursor.getString(cursor.getColumnIndexOrThrow("course")),
                email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"))
            )
        } else null
    }
}
