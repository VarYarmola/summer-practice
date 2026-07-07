package dev.vorstu.controllers;

import dev.vorstu.dto.Student;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import dev.vorstu.service.StudentService;

import java.util.List;

@RestController
@RequestMapping("api/base")
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping(value = "students", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }

    @GetMapping(value = "students/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Student getStudentById(@PathVariable("id") Long id) {
        return studentService.getStudentById(id);
    }

    @GetMapping(value = "students/filter", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Student> getStudentsByGroupId(@RequestParam(value = "group") Long groupId) {
        return studentService.getStudentsByGroupId(groupId);
    }
    @GetMapping("/group/name/{groupName}")
    public List<Student> getStudentsByGroupName(@PathVariable String groupName) {
        return studentService.getStudentsByGroupName(groupName);
    }

    @PostMapping(value = "students", produces = MediaType.APPLICATION_JSON_VALUE)
    public Student createStudent(@RequestBody Student newStudent) {
        return studentService.createStudent(newStudent);
    }

    @PutMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public Student updateStudent(@PathVariable("id") Long id, @RequestBody Student student) {
        student.setId(id);  // Устанавливаем ID из пути
        return studentService.updateStudent(student);
    }

    @DeleteMapping(value = "students/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public String deleteStudent(@PathVariable("id") Long id) {
        studentService.deleteStudent(id);
        return "Student with ID " + id + " was removed";
    }

    @GetMapping("check")
    public String greetJava() {
        return "Hello World from database!";
    }
}
