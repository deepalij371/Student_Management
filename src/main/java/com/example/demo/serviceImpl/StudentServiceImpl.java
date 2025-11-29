package com.example.demo.serviceImpl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.example.demo.Entity.Student;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.StudentRepository;
import com.example.demo.service.StudentService;

@Service
public class StudentServiceImpl implements StudentService
{
	@Autowired
	private StudentRepository studentrepository;

	@Override
	public Student createStudent(Student student)
	{
		return studentrepository.save(student);
	}           
         
	@Override
    public Student getById(Long id) 
	{
        return studentrepository.findById(id)
                .orElseThrow(()->
                        new ResourceNotFoundException("Student not found with ID: " + id)
                );
    }

	@Override
    public Student updateStudent(Long id, Student updatedStudent) 
    {
        Student existing = studentrepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cannot update. Student not found with ID: " + id)
                );

        existing.setName(updatedStudent.getName());
        existing.setCourse(updatedStudent.getCourse());
        existing.setAddress(updatedStudent.getAddress());
        existing.setPhnNumber(updatedStudent.getPhnNumber());
        existing.setJoinDate(updatedStudent.getJoinDate());
        existing.setDob(updatedStudent.getDob());
        
        return studentrepository.save(existing);
    }

    @Override
	public void deleteStudent(Long id) 
	{
    	Student student = studentrepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cannot delete. Student not found with ID: " + id)
                );
       studentrepository.delete(student);
    }

    @Override
	public List<Student> getAllStudent() 
	{
    	List<Student> students = studentrepository.findAll();

        if (students.isEmpty()) {
            throw new ResourceNotFoundException("No student records found.");
        }

        return students;
    }
    
    @Override
    public Page<Student> getAllStudentsWithPagination(Pageable pageable) 
    {
        Page<Student> students = studentrepository.findAll(pageable);
        
        if (students.isEmpty()) {
            throw new ResourceNotFoundException("No student records found.");
        }
        
        return students;
    }
}