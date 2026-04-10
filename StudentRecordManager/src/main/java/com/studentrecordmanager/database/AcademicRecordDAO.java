package com.studentrecordmanager.database;

import com.studentrecordmanager.model.AcademicRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AcademicRecordDAO {

    public List<AcademicRecord> findByStudentId(int studentId) throws SQLException {
        List<AcademicRecord> records = new ArrayList<>();

        String sql = "SELECT id, student_id, subject, score FROM academic_records WHERE student_id = ? ORDER BY subject";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    AcademicRecord record = new AcademicRecord();
                    record.setId(resultSet.getInt("id"));
                    record.setStudentId(resultSet.getInt("student_id"));
                    record.setSubject(resultSet.getString("subject"));
                    record.setScore(resultSet.getInt("score"));
                    records.add(record);
                }
            }
        }

        return records;
    }

    public int insert(AcademicRecord record) throws SQLException {
        String sql = "INSERT INTO academic_records (student_id, subject, score) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, record.getStudentId());
            statement.setString(2, record.getSubject());
            statement.setInt(3, record.getScore());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        return -1;
    }

    public void update(AcademicRecord record) throws SQLException {
        String sql = "UPDATE academic_records SET subject = ?, score = ? WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, record.getSubject());
            statement.setInt(2, record.getScore());
            statement.setInt(3, record.getId());
            statement.executeUpdate();
        }
    }

    public void delete(int recordId) throws SQLException {
        String sql = "DELETE FROM academic_records WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, recordId);
            statement.executeUpdate();
        }
    }
}
