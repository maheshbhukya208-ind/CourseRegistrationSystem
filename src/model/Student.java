package model;

import java.util.HashSet;
import java.util.Set;

public class Student {
    private String studentId;
    private String name;
    private Set<String> enrolledCourses; // HashSet prevents duplicate course enrollment

    public Student(String studentId, String name) {
        this.studentId = studentId;
        this.name = name;
        this.enrolledCourses = new HashSet<>();
    }

    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public Set<String> getEnrolledCourses() { return enrolledCourses; }

    @Override
    public String toString() {
        return String.format("[%s] %s | Enrolled Courses: %s",
                studentId, name, enrolledCourses.isEmpty() ? "None" : enrolledCourses);
    }
}
