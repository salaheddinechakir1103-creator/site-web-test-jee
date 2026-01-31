package ma.gestiontest.dao;

import ma.gestiontest.model.Theme;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ThemeDAO {

    public List<Theme> listAll() throws SQLException {
        String sql = "SELECT id, libelle FROM theme ORDER BY libelle";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Theme> out = new ArrayList<>();
            while (rs.next()) {
                Theme t = new Theme();
                t.setId(rs.getLong("id"));
                t.setLibelle(rs.getString("libelle"));
                out.add(t);
            }
            return out;
        }
    }

    public long insert(String libelle) throws SQLException {
        String sql = "INSERT INTO theme(libelle) VALUES (?)";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, libelle);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Insert theme failed (no generated key)");
    }

    public void seedIfEmpty() throws SQLException {
        if (!listAll().isEmpty()) {
            return;
        }
        insert("Développement");
        insert("SQL");
        insert("Réseaux");
    }
}
