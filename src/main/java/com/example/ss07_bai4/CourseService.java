package com.example.ss07_bai4;

import org.springframework.stereotype.Service;

@Service
public class CourseService {

    public String getCourse(int id) {

        if (id <= 0) {
            throw new ResourceNotFoundException(
                    "Course id không tồn tại: " + id
            );
        }

        return "Java Spring";
    }
}