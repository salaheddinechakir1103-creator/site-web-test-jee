package ma.gestiontest.dao;

import ma.gestiontest.model.OptionReponse;
import ma.gestiontest.model.Question;
import ma.gestiontest.model.AdminQuestionRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class QuestionDAO {

    public long insertQuestion(long themeId, Question.Type type, String enonce) throws SQLException {
        String sql = "INSERT INTO question(theme_id, type, enonce) VALUES (?,?,?)";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, themeId);
            ps.setString(2, type.name());
            ps.setString(3, enonce);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Insert question failed (no generated key)");
    }

    public void insertOption(long questionId, String label, boolean correct) throws SQLException {
        String sql = "INSERT INTO option_reponse(question_id, label, is_correct) VALUES (?,?,?)";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, questionId);
            ps.setString(2, label);
            ps.setBoolean(3, correct);
            ps.executeUpdate();
        }
    }

    public List<Question> listByTheme(long themeId) throws SQLException {
        String sql = "SELECT id, theme_id, type, enonce FROM question WHERE theme_id=? ORDER BY id";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, themeId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Question> out = new ArrayList<>();
                while (rs.next()) {
                    Question q = new Question();
                    q.setId(rs.getLong("id"));
                    q.setThemeId(rs.getLong("theme_id"));
                    q.setType(Question.Type.valueOf(rs.getString("type")));
                    q.setEnonce(rs.getString("enonce"));
                    out.add(q);
                }
                return out;
            }
        }
    }

    public Map<Long, List<OptionReponse>> listOptionsByTheme(long themeId) throws SQLException {
        String sql = "SELECT o.id, o.question_id, o.label, o.is_correct FROM option_reponse o JOIN question q ON q.id=o.question_id WHERE q.theme_id=? ORDER BY o.question_id, o.id";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, themeId);
            try (ResultSet rs = ps.executeQuery()) {
                Map<Long, List<OptionReponse>> out = new LinkedHashMap<>();
                while (rs.next()) {
                    long qid = rs.getLong("question_id");
                    out.computeIfAbsent(qid, k -> new ArrayList<>());
                    OptionReponse o = new OptionReponse();
                    o.setId(rs.getLong("id"));
                    o.setQuestionId(qid);
                    o.setLabel(rs.getString("label"));
                    o.setCorrect(rs.getBoolean("is_correct"));
                    out.get(qid).add(o);
                }
                return out;
            }
        }
    }

    public Question findById(long id) throws SQLException {
        String sql = "SELECT id, theme_id, type, enonce FROM question WHERE id=?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Question q = new Question();
                q.setId(rs.getLong("id"));
                q.setThemeId(rs.getLong("theme_id"));
                q.setType(Question.Type.valueOf(rs.getString("type")));
                q.setEnonce(rs.getString("enonce"));
                return q;
            }
        }
    }

    public List<OptionReponse> listOptionsByQuestion(long questionId) throws SQLException {
        String sql = "SELECT id, question_id, label, is_correct FROM option_reponse WHERE question_id=? ORDER BY id";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, questionId);
            try (ResultSet rs = ps.executeQuery()) {
                List<OptionReponse> out = new ArrayList<>();
                while (rs.next()) {
                    OptionReponse o = new OptionReponse();
                    o.setId(rs.getLong("id"));
                    o.setQuestionId(rs.getLong("question_id"));
                    o.setLabel(rs.getString("label"));
                    o.setCorrect(rs.getBoolean("is_correct"));
                    out.add(o);
                }
                return out;
            }
        }
    }

    public List<Long> listCorrectOptionIds(long questionId) throws SQLException {
        String sql = "SELECT id FROM option_reponse WHERE question_id=? AND is_correct=TRUE ORDER BY id";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, questionId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Long> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(rs.getLong("id"));
                }
                return out;
            }
        }
    }

    public List<Long> pickRandomQuestionIdsByTheme(long themeId, int limit) throws SQLException {
        String sql = "SELECT id FROM question WHERE theme_id=?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, themeId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Long> ids = new ArrayList<>();
                while (rs.next()) {
                    ids.add(rs.getLong("id"));
                }
                if (ids.isEmpty()) {
                    return ids;
                }
                Collections.shuffle(ids, new Random());
                if (ids.size() <= limit) {
                    return ids;
                }
                return new ArrayList<>(ids.subList(0, limit));
            }
        }
    }

    public int deletePlaceholderQuestionsByTheme(long themeId) throws SQLException {
        String deleteOptions = "DELETE o FROM option_reponse o JOIN question q ON q.id=o.question_id " +
                "WHERE q.theme_id=? AND (q.enonce LIKE 'Question % (thème %' OR q.enonce LIKE 'Question supplémentaire %')";
        String deleteQuestions = "DELETE FROM question WHERE theme_id=? AND (enonce LIKE 'Question % (thème %' OR enonce LIKE 'Question supplémentaire %')";

        try (Connection con = DB.getConnection()) {
            int deletedQuestions;
            try (PreparedStatement ps = con.prepareStatement(deleteOptions)) {
                ps.setLong(1, themeId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(deleteQuestions)) {
                ps.setLong(1, themeId);
                deletedQuestions = ps.executeUpdate();
            }
            return deletedQuestions;
        }
    }

    public List<AdminQuestionRow> listAllForAdmin() throws SQLException {
        String sql = "SELECT q.id AS question_id, t.libelle AS theme_libelle, q.type, q.enonce, " +
                "(SELECT COUNT(*) FROM option_reponse o WHERE o.question_id=q.id) AS option_count " +
                "FROM question q JOIN theme t ON t.id=q.theme_id ORDER BY t.libelle, q.id";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<AdminQuestionRow> out = new ArrayList<>();
            while (rs.next()) {
                AdminQuestionRow row = new AdminQuestionRow();
                row.setQuestionId(rs.getLong("question_id"));
                row.setThemeLibelle(rs.getString("theme_libelle"));
                row.setType(rs.getString("type"));
                row.setEnonce(rs.getString("enonce"));
                row.setOptionCount(rs.getInt("option_count"));
                out.add(row);
            }
            return out;
        }
    }

    public void deleteQuestion(long questionId) throws SQLException {
        String sqlOptions = "DELETE FROM option_reponse WHERE question_id=?";
        String sqlQuestion = "DELETE FROM question WHERE id=?";
        try (Connection con = DB.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(sqlOptions)) {
                ps.setLong(1, questionId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(sqlQuestion)) {
                ps.setLong(1, questionId);
                ps.executeUpdate();
            }
        }
    }
}
