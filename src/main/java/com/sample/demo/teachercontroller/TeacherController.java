package com.sample.demo.teachercontroller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.sample.demo.Student;
import com.sample.demo.Teacher;
import com.sample.demo.repo.StudentRepo;
import com.sample.demo.repo.TeacherRepo;

@RestController
public class TeacherController {

    @Autowired
    private TeacherRepo teacherRepo;

    @PostMapping("/teachers")
    public Teacher addTeacher(
            @RequestBody Teacher teacher) {

        return teacherRepo.save(teacher);
    }
    
    @Autowired
    private StudentRepo studentRepo;

    @PostMapping("/assign")
    public String assignTeacher() {

        Student student =
                studentRepo.findById(1).get();

        Teacher teacher =
                teacherRepo.findById(1).get();

        student.setTeacher(teacher);

        studentRepo.save(student);

        return "Done";
    }
}