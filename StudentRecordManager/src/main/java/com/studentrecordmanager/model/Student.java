package com.studentrecordmanager.model;

import java.time.LocalDate;

public class Student {
    private int id;
    private String fullName;
    private String gender;
    private LocalDate dateOfBirth;
    private String studentClass;
    private String contactNumber;
    private String address;
    private double averageScore;
    private String performanceStatus;

    public Student() {
    }

    public Student(int id, String fullName, String gender, LocalDate dateOfBirth, String studentClass,
                   String contactNumber, String address, double averageScore, String performanceStatus) {
        this.id = id;
        this.fullName = fullName;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.studentClass = studentClass;
        this.contactNumber = contactNumber;
        this.address = address;
        this.averageScore = averageScore;
        this.performanceStatus = performanceStatus;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getStudentClass() {
        return studentClass;
    }

    public void setStudentClass(String studentClass) {
        this.studentClass = studentClass;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(double averageScore) {
        this.averageScore = averageScore;
    }

    public String getPerformanceStatus() {
        return performanceStatus;
    }

    public void setPerformanceStatus(String performanceStatus) {
        this.performanceStatus = performanceStatus;
    }
}
