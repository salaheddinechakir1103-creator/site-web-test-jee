package ma.gestiontest.dao;

import ma.gestiontest.model.SessionExam;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class SessionExamDAO {

    public long create(SessionExam s) throws SQLException {
        String sql = "INSERT INTO session_exam(code_session, candidat_id, creneau_id, status) VALUES (?,?,?,?)";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getCodeSession());
            ps.setLong(2, s.getCandidatId());
            ps.setLong(3, s.getCreneauId());
            ps.setString(4, s.getStatus().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Create session_exam failed (no generated key)");
    }

    public SessionExam findById(long id) throws SQLException {
        String sql = "SELECT id, code_session, candidat_id, creneau_id, status, created_at FROM session_exam WHERE id=?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                SessionExam s = new SessionExam();
                s.setId(rs.getLong("id"));
                s.setCodeSession(rs.getString("code_session"));
                s.setCandidatId(rs.getLong("candidat_id"));
                s.setCreneauId(rs.getLong("creneau_id"));
                s.setStatus(SessionExam.Status.valueOf(rs.getString("status")));
                java.sql.Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) {
                    s.setCreatedAt(ts.toLocalDateTime());
                }
                return s;
            }
        }
    }

    public SessionExam findByCode(String codeSession) throws SQLException {
        String sql = "SELECT id, code_session, candidat_id, creneau_id, status, created_at FROM session_exam WHERE code_session=?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codeSession);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                SessionExam s = new SessionExam();
                s.setId(rs.getLong("id"));
                s.setCodeSession(rs.getString("code_session"));
                s.setCandidatId(rs.getLong("candidat_id"));
                s.setCreneauId(rs.getLong("creneau_id"));
                s.setStatus(SessionExam.Status.valueOf(rs.getString("status")));
                java.sql.Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) {
                    s.setCreatedAt(ts.toLocalDateTime());
                }
                return s;
            }
        }
    }
}
