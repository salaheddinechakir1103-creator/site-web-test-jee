package ma.gestiontest.dao;

import ma.gestiontest.model.AdminResultRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AdminResultDAO {

    public List<AdminResultRow> search(String q, int limit) throws SQLException {
        String pattern;
        if (q == null || q.isBlank()) {
            pattern = "%";
        } else {
            pattern = "%" + q.trim() + "%";
        }

        String sql = "SELECT r.id AS resultat_id, se.code_session, c.nom, c.prenom, c.ecole, t.libelle AS theme_libelle, " +
                "r.score, r.nb_correct, r.nb_total, r.date_resultat, cr.date_exam, cr.heure_debut, cr.heure_fin " +
                "FROM resultat r " +
                "JOIN session_exam se ON se.id=r.session_exam_id " +
                "JOIN candidat c ON c.id=se.candidat_id " +
                "JOIN theme t ON t.id=r.theme_id " +
                "JOIN creneau cr ON cr.id=se.creneau_id " +
                "WHERE (c.nom LIKE ? OR c.prenom LIKE ? OR c.ecole LIKE ? OR se.code_session LIKE ?) " +
                "ORDER BY r.date_resultat DESC LIMIT ?";

        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setInt(5, Math.max(1, limit));

            try (ResultSet rs = ps.executeQuery()) {
                List<AdminResultRow> out = new ArrayList<>();
                while (rs.next()) {
                    AdminResultRow row = new AdminResultRow();
                    row.setResultatId(rs.getLong("resultat_id"));
                    row.setCodeSession(rs.getString("code_session"));
                    row.setCandidatNom(rs.getString("nom"));
                    row.setCandidatPrenom(rs.getString("prenom"));
                    row.setCandidatEcole(rs.getString("ecole"));
                    row.setThemeLibelle(rs.getString("theme_libelle"));
                    row.setScore(rs.getInt("score"));
                    row.setNbCorrect(rs.getInt("nb_correct"));
                    row.setNbTotal(rs.getInt("nb_total"));

                    Timestamp ts = rs.getTimestamp("date_resultat");
                    if (ts != null) {
                        row.setDateResultat(ts.toLocalDateTime());
                    }

                    java.sql.Date d = rs.getDate("date_exam");
                    if (d != null) {
                        row.setDateExam(d.toLocalDate());
                    }

                    java.sql.Time tStart = rs.getTime("heure_debut");
                    if (tStart != null) {
                        row.setHeureDebut(tStart.toLocalTime());
                    }

                    java.sql.Time tEnd = rs.getTime("heure_fin");
                    if (tEnd != null) {
                        row.setHeureFin(tEnd.toLocalTime());
                    }

                    out.add(row);
                }
                return out;
            }
        }
    }

    public void deleteById(long resultatId) throws SQLException {
        String sql = "DELETE FROM resultat WHERE id=?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, resultatId);
            ps.executeUpdate();
        }
    }
}
