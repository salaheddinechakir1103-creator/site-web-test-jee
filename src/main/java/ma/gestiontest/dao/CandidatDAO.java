package ma.gestiontest.dao;

import ma.gestiontest.model.Candidat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CandidatDAO {

    public long insert(Candidat c) throws SQLException {
        String sql = "INSERT INTO candidat(nom, prenom, ecole, filiere, email, gsm) VALUES (?,?,?,?,?,?)";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getPrenom());
            ps.setString(3, c.getEcole());
            ps.setString(4, c.getFiliere());
            ps.setString(5, c.getEmail());
            ps.setString(6, c.getGsm());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Insert candidat failed (no generated key)");
    }

    public Candidat findById(long id) throws SQLException {
        String sql = "SELECT id, nom, prenom, ecole, filiere, email, gsm FROM candidat WHERE id=?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Candidat c = new Candidat();
                c.setId(rs.getLong("id"));
                c.setNom(rs.getString("nom"));
                c.setPrenom(rs.getString("prenom"));
                c.setEcole(rs.getString("ecole"));
                c.setFiliere(rs.getString("filiere"));
                c.setEmail(rs.getString("email"));
                c.setGsm(rs.getString("gsm"));
                return c;
            }
        }
    }
}
