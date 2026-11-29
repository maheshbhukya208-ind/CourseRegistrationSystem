package service;

import model.Course;
import model.Student;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class RegistrationService {
    // O(1) lookup for Students and Courses
    private Map<String, Student> studentMap = new HashMap<>();
    private Map<String, Course> courseMap = new HashMap<>();

    // Chronological log of all enrollments, drops, and waitlist promotions
    private List<String> transactionHistory = new ArrayList<>();

    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public RegistrationService() {
        seedInitialData();
    }

    private void seedInitialData() {
        // CS101 has 2 seats so you can easily test the FIFO waitlist
        addCourse(new Course("CS101", "Data Structures", 2));
        addCourse(new Course("CS102", "Database Systems", 3));
        addCourse(new Course("CS103", "Operating Systems", 2));

        registerStudent(new Student("S101", "Rahul"));
        registerStudent(new Student("S102", "Priya"));
        registerStudent(new Student("S103", "Kiran"));
    }

    public void addCourse(Course course) {
        courseMap.put(course.getCourseId(), course);
    }

    public void registerStudent(Student student) {
        studentMap.put(student.getStudentId(), student);
    }

    public void displayCourses() {
        System.out.println("\n--- Available Courses ---");
        for (Course c : courseMap.values()) {
            System.out.println(c);
        }
    }

    public void enrollCourse(String studentId, String courseId) {
        Student student = studentMap.get(studentId);
        Course course = courseMap.get(courseId);

        if (student == null) {
            System.out.println("Error: Student ID '" + studentId + "' not found.");
            return;
        }
        if (course == null) {
            System.out.println("Error: Course ID '" + courseId + "' not found.");
            return;
        }

        // Prevent duplicate enrollment using HashSet
        if (student.getEnrolledCourses().contains(courseId)) {
            System.out.println("Notice: " + student.getName() + " is already enrolled in " + courseId + ".");
            return;
        }

        if (course.hasSeats()) {
            student.getEnrolledCourses().add(courseId);
            course.getEnrolledStudents().add(studentId);
            String log = String.format("[%s] ENROLLED: %s (%s) -> %s (%s)",
                    LocalDateTime.now().format(dtf), student.getName(), studentId, course.getCourseName(), courseId);
            transactionHistory.add(log);
            System.out.println("Success! " + student.getName() + " enrolled in " + course.getCourseName()
                    + ". Remaining seats: " + course.getAvailableSeats());
        } else {
            if (course.getWaitlist().contains(studentId)) {
                System.out.println("Notice: " + student.getName() + " is already on the waitlist for " + courseId + ".");
                return;
            }
            course.getWaitlist().offer(studentId);
            String log = String.format("[%s] WAITLISTED: %s (%s) -> %s (%s)",
                    LocalDateTime.now().format(dtf), student.getName(), studentId, course.getCourseName(), courseId);
            transactionHistory.add(log);
            System.out.println("Course full! Added " + student.getName() + " to FIFO waitlist (Position: "
                    + course.getWaitlist().size() + ").");
        }
    }

    public void dropCourse(String studentId, String courseId) {
        Student student = studentMap.get(studentId);
        Course course = courseMap.get(courseId);

        if (student == null || course == null) {
            System.out.println("Error: Invalid Student ID or Course ID.");
            return;
        }

        if (!student.getEnrolledCourses().remove(courseId)) {
            System.out.println("Error: " + student.getName() + " is not enrolled in " + courseId + ".");
            return;
        }

        course.getEnrolledStudents().remove(studentId);
        String dropLog = String.format("[%s] DROPPED: %s (%s) from %s (%s)",
                LocalDateTime.now().format(dtf), student.getName(), studentId, course.getCourseName(), courseId);
        transactionHistory.add(dropLog);
        System.out.println(student.getName() + " successfully dropped " + course.getCourseName() + ".");

        // Auto-promote the next student from the FIFO waitlist
        if (!course.getWaitlist().isEmpty()) {
            String nextStudentId = course.getWaitlist().poll();
            Student nextStudent = studentMap.get(nextStudentId);
            if (nextStudent != null) {
                nextStudent.getEnrolledCourses().add(courseId);
                course.getEnrolledStudents().add(nextStudentId);
                String promoLog = String.format("[%s] AUTO-ENROLLED (Waitlist): %s (%s) -> %s (%s)",
                        LocalDateTime.now().format(dtf), nextStudent.getName(), nextStudentId, course.getCourseName(), courseId);
                transactionHistory.add(promoLog);
                System.out.println("Waitlist Update: " + nextStudent.getName() + " (" + nextStudentId
                        + ") has been automatically enrolled in " + courseId + "!");
            }
        }
    }

    public void viewStudentSchedule(String studentId) {
        Student student = studentMap.get(studentId);
        if (student == null) {
            System.out.println("Error: Student ID not found.");
            return;
        }
        System.out.println("\n--- Schedule for " + student.getName() + " (" + studentId + ") ---");
        if (student.getEnrolledCourses().isEmpty()) {
            System.out.println("No courses enrolled yet.");
            return;
        }
        for (String cId : student.getEnrolledCourses()) {
            Course c = courseMap.get(cId);
            System.out.println("  - " + c.getCourseId() + ": " + c.getCourseName());
        }
    }

    public void viewWaitlist(String courseId) {
        Course course = courseMap.get(courseId);
        if (course == null) {
            System.out.println("Error: Course ID not found.");
            return;
        }
        System.out.println("\n--- Waitlist for " + course.getCourseName() + " (" + courseId + ") ---");
        if (course.getWaitlist().isEmpty()) {
            System.out.println("Waitlist is empty.");
        } else {
            System.out.println("Queue (FIFO): " + course.getWaitlist());
        }
    }

    public void viewHistory() {
        System.out.println("\n--- Registration Transaction History ---");
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions recorded yet.");
            return;
        }
        for (String record : transactionHistory) {
            System.out.println(record);
        }
    }
}
