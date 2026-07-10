package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentCollegeEmailAuth {

    private Long studentId;
    @Exclude
    private Student student; // reference helper
    private String collegeEmail;
    private String googleSub;
    private String updatedAt;

    public StudentCollegeEmailAuth() {}

    @Exclude
    public Student getStudent() {
        if (student == null && studentId != null) {
            student = new Student();
            student.setStudentId(studentId);
        }
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
        if (student != null) {
            this.studentId = student.getStudentId();
        }
    }
}
