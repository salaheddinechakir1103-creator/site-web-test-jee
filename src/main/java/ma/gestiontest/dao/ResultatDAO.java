package ma.gestiontest.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ResultatDAO {

    public void insert(long sessionExamId, long themeId, int nbCorrect, int nbTotal, int score) throws SQLException {
        String sql = "INSERT INTO resultat(session_exam_id, theme_id, nb_correct, nb_total, score) VALUES (?,?,?,?,?)";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, sessionExamId);
            ps.setLong(2, themeId);
            ps.setInt(3, nbCorrect);
            ps.setInt(4, nbTotal);
            ps.setInt(5, score);
            ps.executeUpdate();
        }
    }
}
