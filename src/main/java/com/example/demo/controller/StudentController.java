package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Entity.Student;
import com.example.demo.dto.StudentDTO;
import com.example.demo.service.StudentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/students")
public class StudentController 
{
	@Autowired
    private StudentService studentService;
	
	
	@PostMapping("/save")
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) 
	{
        Student saved = studentService.createStudent(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
	
	@GetMapping("/{id}")
	public ResponseEntity<Student> getStudent(@PathVariable Long id) 
	{
        Student student = studentService.getById(id);
        return ResponseEntity.ok(student);
	}
	 
	// Get all students without pagination (for backward compatibility)
	@GetMapping
	public ResponseEntity<List<Student>> getAllStudents() 
	{
        return ResponseEntity.ok(studentService.getAllStudent());
    }
	
	// Get all students with pagination and sorting
	@GetMapping("/paginated")
	public ResponseEntity<Page<Student>> getAllStudentsPaginated(
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        @RequestParam(defaultValue = "id") String sortBy,
	        @RequestParam(defaultValue = "asc") String sortDir) 
	{
	    Sort sort = sortDir.equalsIgnoreCase("desc") 
	            ? Sort.by(sortBy).descending() 
	            : Sort.by(sortBy).ascending();
	    
	    Pageable pageable = PageRequest.of(page, size, sort);
	    Page<Student> students = studentService.getAllStudentsWithPagination(pageable);
	    
	    return ResponseEntity.ok(students);
	}
	 
	@PutMapping("/{id}")
	public ResponseEntity<Student> updateStudent(@PathVariable Long id, @Valid @RequestBody Student student) 
	{
        Student updated = studentService.updateStudent(id, student);
        return ResponseEntity.ok(updated);
    }
	 
	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteStudent(@PathVariable Long id) 
	{
        studentService.deleteStudent(id);
        return ResponseEntity.ok("Student deleted successfully with ID: " + id);
    }
}
