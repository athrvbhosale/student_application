package com.sample.demo.repo;

import java.util.ArrayList;
import java.util.List;

import com.sample.demo.Student;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class StudentRepoCustomImpl
        implements StudentRepoCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Student> search(
            String name,
            Integer minAge,
            Integer maxAge) {

        CriteriaBuilder cb =
                entityManager.getCriteriaBuilder();

        CriteriaQuery<Student> cq =
                cb.createQuery(Student.class);

        Root<Student> student =
                cq.from(Student.class);
        
        cq.select(student);
        
        List<Predicate> predicates =
                new ArrayList<>();
        
        if(name != null && !name.isBlank()) {

            predicates.add(
                cb.like(
                    cb.lower(student.get("name")),
                    "%" + name.toLowerCase() + "%"
                )
            );
        }
        
        if(minAge != null) {

            predicates.add(
                cb.greaterThanOrEqualTo(
                    student.get("age"),
                    minAge
                )
            );
        }
        
        if(maxAge != null) {

            predicates.add(
                cb.lessThanOrEqualTo(
                    student.get("age"),
                    maxAge
                )
            );
        }
        
        cq.where(
        	    predicates.toArray(new Predicate[0])
        	);
        
        return entityManager
                .createQuery(cq)
                .getResultList();
    }
}