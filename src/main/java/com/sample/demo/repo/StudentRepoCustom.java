package com.sample.demo.repo; // use your actual package

import java.util.List;
import com.sample.demo.Student;

public interface StudentRepoCustom {

    List<Student> search(
            String name,
            Integer minAge,
            Integer maxAge);
}