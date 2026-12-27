
package com.training.studentmanagement.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.training.studentmanagement.entity.Student;
import com.training.studentmanagement.exception.DuplicateEmailException;
import com.training.studentmanagement.repository.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Add student
    public Student addStudent(Student student) {

        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new DuplicateEmailException("Email already exists!");
        }

        return studentRepository.save(student);
    }

    // Get all students
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // Get student by ID
    public Student getStudentById(Long id) {

        return studentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Student not found with ID: " + id));
    }

    // Update student
    public Student updateStudent(Long id, Student updatedStudent) {

        Student existingStudent = getStudentById(id);

        // Check whether another student is using this email
        studentRepository.findById(id);

        boolean emailUsedByAnotherStudent =
                studentRepository.existsByEmail(updatedStudent.getEmail())
                && !existingStudent.getEmail().equalsIgnoreCase(updatedStudent.getEmail());

        if (emailUsedByAnotherStudent) {
            throw new DuplicateEmailException("Email already exists!");
        }

        existingStudent.setFullName(updatedStudent.getFullName());
        existingStudent.setEmail(updatedStudent.getEmail());
        existingStudent.setCourse(updatedStudent.getCourse());
        existingStudent.setAge(updatedStudent.getAge());

        return studentRepository.save(existingStudent);
    }

    // Delete student
    public void deleteStudent(Long id) {

        Student existingStudent = getStudentById(id);

        studentRepository.delete(existingStudent);
    }
}
