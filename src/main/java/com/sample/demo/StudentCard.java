package com.sample.demo;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToOne;

@Entity
public class StudentCard {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private String cardNumber;
	
	@Enumerated(EnumType.STRING)
	private BloodGroup bloodGroup;
	
	private LocalDate issueDate;
	
	private LocalDate expiryDate;
	
	@Lob
	private byte[] photo;
	private String photoType;
	
	@OneToOne
	@JoinColumn(name = "student_id")
	private Student student;
	
	public String getPhotoType() {
	    return photoType;
	}

	public void setPhotoType(String photoType) {
	    this.photoType = photoType;
	}
	
	public Student getStudent() {
	    return student;
	}

	public void setStudent(Student student) {
	    this.student = student;
	}
	
	public Integer getId() {
	    return id;
	}

	public void setId(Integer id) {
	    this.id = id;
	}
	
	public byte[] getPhoto() {
	    return photo;
	}

	public void setPhoto(byte[] photo) {
	    this.photo = photo;
	}

	public String getCardNumber() {
	    return cardNumber;
	}

	public void setCardNumber(String cardNumber) {
	    this.cardNumber = cardNumber;
	}

	public BloodGroup getBloodGroup() {
	    return bloodGroup;
	}

	public void setBloodGroup(BloodGroup bloodGroup) {
	    this.bloodGroup = bloodGroup;
	}

	public LocalDate getIssueDate() {
	    return issueDate;
	}

	public void setIssueDate(LocalDate issueDate) {
	    this.issueDate = issueDate;
	}

	public LocalDate getExpiryDate() {
	    return expiryDate;
	}

	public void setExpiryDate(LocalDate expiryDate) {
	    this.expiryDate = expiryDate;
	}
}



