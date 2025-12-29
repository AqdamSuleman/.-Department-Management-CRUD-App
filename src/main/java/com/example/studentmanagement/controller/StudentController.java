package com.example.studentmanagement.controller;

import com.example.studentmanagement.model.Student;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/students")
public class StudentController {

    private List<Student> students = new ArrayList<>();
    private int idCounter = 1;

    // --------- FRONTEND: Show students page ----------
    @GetMapping("/view")
    public String viewStudents(Model model) {
        model.addAttribute("students", students);
        return "students"; // renders students.html
    }

    // Handle form submission from frontend - Add student
    @PostMapping("/add")
    public String addStudentFromForm(@RequestParam String name,
                                     @RequestParam String course,
                                     Model model) {
        Student student = new Student();
        student.setId(idCounter++);
        student.setName(name);
        student.setCourse(course);
        students.add(student);
        model.addAttribute("students", students);
        return "students"; // refresh page to show updated list
    }

    // Handle form submission from frontend - Update student
    @PostMapping("/update")
    public String updateStudentFromForm(@RequestParam int id,
                                        @RequestParam String name,
                                        @RequestParam String course,
                                        Model model) {
        for (Student student : students) {
            if (student.getId() == id) {
                student.setName(name);
                student.setCourse(course);
                break;
            }
        }
        model.addAttribute("students", students);
        return "students";
    }

    // Handle form submission from frontend - Delete student
    @PostMapping("/delete")
    public String deleteStudentFromForm(@RequestParam int id, Model model) {
        students.removeIf(student -> student.getId() == id);
        model.addAttribute("students", students);
        return "students";
    }

    // --------- BACKEND APIs for Postman / REST ----------

    // POST - Add a student via JSON
    @PostMapping
    @ResponseBody
    public ResponseEntity<Student> addStudent(@RequestBody Student student) {
        if (student.getName() == null || student.getCourse() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        student.setId(idCounter++);
        students.add(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }

    // GET - Get all students via JSON
    @GetMapping
    @ResponseBody
    public List<Student> getAllStudents() {
        return students;
    }

    // PUT - Update student by id via JSON
    @PutMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Student> updateStudent(@PathVariable int id, @RequestBody Student updatedStudent) {
        for (Student student : students) {
            if (student.getId() == id) {
                student.setName(updatedStudent.getName());
                student.setCourse(updatedStudent.getCourse());
                return ResponseEntity.ok(student);
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    // DELETE - Delete student by id via JSON
    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<String> deleteStudent(@PathVariable int id) {
        boolean removed = students.removeIf(student -> student.getId() == id);
        if (removed) {
            return ResponseEntity.ok("Student deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found");
        }
    }
}
