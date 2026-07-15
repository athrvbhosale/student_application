package com.sample.demo.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sample.demo.StudentCard;

public interface StudentCardRepo
extends JpaRepository<StudentCard, Integer> {

}


