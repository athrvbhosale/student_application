package com.sample.demo;

import java.util.List;

import org.hibernate.annotations.CacheConcurrencyStrategy;

import jakarta.persistence.Cacheable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Cacheable
@org.hibernate.annotations.Cache(
    usage = CacheConcurrencyStrategy.READ_WRITE
)
@Table(name = "students")
public class Student {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@NotBlank(message = "Name cannot be empty")
	private String name;
	
	@Min(value = 1, message = "Age must be at least 1")
	@Max(value = 120, message = "Age cannot exceed 120")
	private Integer age;
	
	@ManyToMany
	@JoinTable(
	    name = "student_course",
	    joinColumns = @JoinColumn(name = "student_id"),
	    inverseJoinColumns = @JoinColumn(name = "course_id")
	)
	private List<Course> courses;
	
	@ManyToOne
	@JoinColumn(name = "teacher_id")
	private Teacher teacher;
	
	@OneToOne(
		    mappedBy = "student",
		    cascade = CascadeType.ALL,
		    orphanRemoval = true
		)
	private StudentCard card;
	
	public Student() {
	}
	
	public Student(Integer id, String name, Integer age) {
		this.id = id;
		this.name = name;
		this.age = age;
	}
	
	public List<Course> getCourses() {
	    return courses;
	}

	public void setCourses(List<Course> courses) {
	    this.courses = courses;
	}
	
	public Teacher getTeacher() {
	    return teacher;
	}

	public void setTeacher(Teacher teacher) {
	    this.teacher = teacher;
	}

	public Integer getId() {
		return id;
	}
	
	public String getName() {
		return name;
	}
	
	public Integer getAge() {
		return age;
	}
	
	public void setId(Integer id) {
		this.id = id;
	}
	public void setName(String name) {
		this.name = name;
	}
	public void setAge(Integer age) {
		this.age = age;
	}
	
	public StudentCard getCard() {
	    return card;
	}

	public void setCard(StudentCard card) {
	    this.card = card;
	}
	
	@Override
    public String toString() {
        return "Student [id=" + id +
                ", name=" + name +
                ", age=" + age + "]";
    }
}
