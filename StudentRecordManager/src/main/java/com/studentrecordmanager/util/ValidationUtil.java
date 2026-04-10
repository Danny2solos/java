package com.studentrecordmanager.util;

import com.studentrecordmanager.model.Student;

import java.time.LocalDate;

public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static String validateStudent(Student student) {
        if (student.getFullName() == null || student.getFullName().isBlank()) {
            return "Full name is required.";
        }

        if (student.getStudentClass() == null || student.getStudentClass().isBlank()) {
            return "Class is required.";
        }

        if (student.getDateOfBirth() != null && student.getDateOfBirth().isAfter(LocalDate.now())) {
            return "Date of birth cannot be in the future.";
        }

        return null;
    }

    public static String validateAcademicRecord(String subject, String scoreText) {
        if (subject == null || subject.isBlank()) {
            return "Subject is required.";
        }

        if (scoreText == null || scoreText.isBlank()) {
            return "Score is required.";
        }

        try {
            int score = Integer.parseInt(scoreText.trim());
            if (score < 0 || score > 100) {
                return "Score must be between 0 and 100.";
            }
        } catch (NumberFormatException exception) {
            return "Score must be a valid whole number.";
        }

        return null;
    }
}
