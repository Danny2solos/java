package com.studentrecordmanager.database;

import com.studentrecordmanager.model.Student;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public List<Student> findAllWithStats() throws SQLException {
        List<Student> students = new ArrayList<>();

        String sql = """
                SELECT s.id,
                       s.full_name,
                       s.gender,
                       s.date_of_birth,
                       s.student_class,
                       s.contact_number,
                       s.address,
                       AVG(CAST(ar.score AS FLOAT)) AS average_score,
                       CASE
                           WHEN COUNT(ar.id) = 0 THEN 'No Record'
                           WHEN AVG(CAST(ar.score AS FLOAT)) >= 50 THEN 'Pass'
                           ELSE 'Fail'
                       END AS performance_status
                FROM students s
                LEFT JOIN academic_records ar ON ar.student_id = s.id
                GROUP BY s.id, s.full_name, s.gender, s.date_of_birth, s.student_class, s.contact_number, s.address
                ORDER BY s.full_name
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Student student = new Student();
                student.setId(resultSet.getInt("id"));
                student.setFullName(resultSet.getString("full_name"));
                student.setGender(resultSet.getString("gender"));

                Date dob = resultSet.getDate("date_of_birth");
                if (dob != null) {
                    student.setDateOfBirth(dob.toLocalDate());
                }

                student.setStudentClass(resultSet.getString("student_class"));
                student.setContactNumber(resultSet.getString("contact_number"));
                student.setAddress(resultSet.getString("address"));

                double average = resultSet.getDouble("average_score");
                if (resultSet.wasNull()) {
                    average = 0;
                }
                student.setAverageScore(average);
                student.setPerformanceStatus(resultSet.getString("performance_status"));

                students.add(student);
            }
        }

        return students;
    }

    public int insert(Student student) throws SQLException {
        String sql = """
                INSERT INTO students (full_name, gender, date_of_birth, student_class, contact_number, address)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, student.getFullName());
            statement.setString(2, student.getGender());
            statement.setDate(3, student.getDateOfBirth() == null ? null : Date.valueOf(student.getDateOfBirth()));
            statement.setString(4, student.getStudentClass());
            statement.setString(5, student.getContactNumber());
            statement.setString(6, student.getAddress());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        return -1;
    }

    public void update(Student student) throws SQLException {
        String sql = """
                UPDATE students
                SET full_name = ?, gender = ?, date_of_birth = ?, student_class = ?, contact_number = ?, address = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, student.getFullName());
            statement.setString(2, student.getGender());
            statement.setDate(3, student.getDateOfBirth() == null ? null : Date.valueOf(student.getDateOfBirth()));
            statement.setString(4, student.getStudentClass());
            statement.setString(5, student.getContactNumber());
            statement.setString(6, student.getAddress());
            statement.setInt(7, student.getId());
            statement.executeUpdate();
        }
    }

    public void delete(int studentId) throws SQLException {
        try (Connection connection = DatabaseManager.getConnection()) {
            connection.setAutoCommit(false);

            try {
                try (PreparedStatement deleteAcademicRecords = connection.prepareStatement(
                        "DELETE FROM academic_records WHERE student_id = ?")) {
                    deleteAcademicRecords.setInt(1, studentId);
                    deleteAcademicRecords.executeUpdate();
                }

                try (PreparedStatement deleteStudent = connection.prepareStatement(
                        "DELETE FROM students WHERE id = ?")) {
                    deleteStudent.setInt(1, studentId);
                    deleteStudent.executeUpdate();
                }

                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}
