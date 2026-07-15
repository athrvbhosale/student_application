package com.sample.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sample.demo.Student;
import com.sample.demo.repo.StudentRepo;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/students")
public class StudentController {
	@Autowired
	private StudentRepo repo;
	
	@GetMapping
    public List<Student> getStudents() {
        return repo.findAll();
    }
	
	@GetMapping("/{id:\\d+}")
	public Student getStudentById(
	        @PathVariable Integer id) {

	    return repo.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException("Student with ID " + id + " not found"));
	}
	
	@GetMapping("/age/asc")
	public List<Student> getStudentByAge() {
		return repo.findByOrderByAgeAsc();
	}
	
	@GetMapping("/age")
	public List<Student> getByAge(
	        @Valid @RequestParam Integer age) {

	    return repo.findByAgeGreaterThan(age);
	}

	@GetMapping("/name")
	public List<Student> getByName(
	        @Valid @RequestParam String name) {

	    return repo.findByName(name);
	}
	
	@GetMapping("/age/range")
	public List<Student> getAgeRange(
	        @RequestParam Integer min,
	        @RequestParam Integer max) {

	    return repo.getStudentsBetweenAges(min, max);
	}
	
	@PostMapping("/single")
	public Student addStudent(
	        @Valid @RequestBody Student student) {

	    return repo.save(student);
	}
	
	@PostMapping("/bulk")
	public List<Student> addStudents(
	        @RequestBody List<@Valid Student> students) {

	    return repo.saveAll(students);
	}
	
	@PutMapping("/modify/{id}")
	public Student updateStudent(
			@PathVariable Integer id, @Valid @RequestBody Student updatedStudent) {
		Student student = repo.findById(id)
	            .orElseThrow(() ->
	                    new RuntimeException("Student with ID " + id + " not found"));

	    student.setName(updatedStudent.getName());
	    student.setAge(updatedStudent.getAge());

	    return repo.save(student);
	}
	
	@DeleteMapping("/delete/{id}")
	public String deleteStudent(@PathVariable Integer id) {

	    if (!repo.existsById(id)) {
	        throw new RuntimeException(
	                "Student with ID " + id + " does not exist");
	    }

	    repo.deleteById(id);

	    return "Student deleted successfully";
	}
}
