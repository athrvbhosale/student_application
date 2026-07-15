package com.sample.demo.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sample.demo.Teacher;

public interface TeacherRepo
        extends JpaRepository<Teacher, Integer> {

}