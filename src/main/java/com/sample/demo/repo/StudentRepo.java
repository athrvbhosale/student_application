package com.sample.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sample.demo.Student;

public interface StudentRepo extends JpaRepository<Student, Integer>,StudentRepoCustom {
	List<Student> findByOrderByAgeAsc();
	List<Student> findByName(String name);
	List<Student> findByAgeGreaterThan(Integer age);
	
	@Query(
		value = """
				select * from students
				where age between :min and :max
				""",
		nativeQuery = true
		)
	List<Student> getStudentsBetweenAges(
	        @Param("min") Integer min,
	        @Param("max") Integer max);
}