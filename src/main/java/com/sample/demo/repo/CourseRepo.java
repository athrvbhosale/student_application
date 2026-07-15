package com.sample.demo.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sample.demo.Course;

public interface CourseRepo
extends JpaRepository<Course, Integer> {

}