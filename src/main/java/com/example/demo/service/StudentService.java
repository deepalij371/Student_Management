package com.example.demo.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.demo.Entity.Student;
import com.example.demo.dto.StudentDTO;

public interface StudentService 
{
	public Student createStudent(Student student);
	public Student getById(Long id);
	public Student updateStudent(Long id, Student student);
	public void deleteStudent(Long id);
	public List<Student> getAllStudent();
	public Page<Student> getAllStudentsWithPagination(Pageable pageable);
}
