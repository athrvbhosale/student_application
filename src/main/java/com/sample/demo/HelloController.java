package com.sample.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/yo")
    public String hello() {
        return "Hola athrv";
    }

    @GetMapping("/student")
    public String getStudent() {
        return "Student Page";
    }
    
	/*
	 * @PostMapping("/student/fetch") public String addStudent(@RequestBody Student
	 * student) {
	 * 
	 * return "Student added: " + student.getName() + ", Age: " + student.getAge();
	 * }
	 */
	 
}