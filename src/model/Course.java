package model;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

public class Course {
    private String courseId;
    private String courseName;
    private int maxCapacity;
    private Set<String> enrolledStudents; // Unique enrolled student IDs
    private Queue<String> waitlist;       // FIFO waitlist when course is full

    public Course(String courseId, String courseName, int maxCapacity) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.maxCapacity = maxCapacity;
        this.enrolledStudents = new HashSet<>();
        this.waitlist = new LinkedList<>();
    }

    public String getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public int getMaxCapacity() { return maxCapacity; }
    public Set<String> getEnrolledStudents() { return enrolledStudents; }
    public Queue<String> getWaitlist() { return waitlist; }

    public int getAvailableSeats() {
        return maxCapacity - enrolledStudents.size();
    }

    public boolean hasSeats() {
        return enrolledStudents.size() < maxCapacity;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-22s | Seats: %d/%d | Waitlist: %d",
                courseId, courseName, getAvailableSeats(), maxCapacity, waitlist.size());
    }
}
