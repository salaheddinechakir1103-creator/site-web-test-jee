package ma.gestiontest.dao;

import ma.gestiontest.model.Creneau;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CreneauDAO {

    public List<Creneau> listAll() throws SQLException {
        String sql = "SELECT id, date_exam, heure_debut, heure_fin FROM creneau ORDER BY date_exam, heure_debut";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Creneau> out = new ArrayList<>();
            while (rs.next()) {
                Creneau c = new Creneau();
                c.setId(rs.getLong("id"));
                c.setDate(rs.getDate("date_exam").toLocalDate());
                c.setHeureDebut(rs.getTime("heure_debut").toLocalTime());
                c.setHeureFin(rs.getTime("heure_fin").toLocalTime());
                out.add(c);
            }
            return out;
        }
    }

    public Creneau findById(long id) throws SQLException {
        String sql = "SELECT id, date_exam, heure_debut, heure_fin FROM creneau WHERE id=?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Creneau c = new Creneau();
                c.setId(rs.getLong("id"));
                c.setDate(rs.getDate("date_exam").toLocalDate());
                c.setHeureDebut(rs.getTime("heure_debut").toLocalTime());
                c.setHeureFin(rs.getTime("heure_fin").toLocalTime());
                return c;
            }
        }
    }

    public void seedIfEmpty() throws SQLException {
        if (!listAll().isEmpty()) {
            return;
        }
        String sql = "INSERT INTO creneau(date_exam, heure_debut, heure_fin) VALUES (?,?,?)";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            LocalDate start = LocalDate.now().plusDays(1);
            for (int day = 0; day < 14; day++) {
                LocalDate d = start.plusDays(day);

                ps.setDate(1, java.sql.Date.valueOf(d));
                ps.setTime(2, java.sql.Time.valueOf(LocalTime.of(9, 0)));
                ps.setTime(3, java.sql.Time.valueOf(LocalTime.of(10, 0)));
                ps.addBatch();

                ps.setDate(1, java.sql.Date.valueOf(d));
                ps.setTime(2, java.sql.Time.valueOf(LocalTime.of(10, 30)));
                ps.setTime(3, java.sql.Time.valueOf(LocalTime.of(11, 30)));
                ps.addBatch();

                ps.setDate(1, java.sql.Date.valueOf(d));
                ps.setTime(2, java.sql.Time.valueOf(LocalTime.of(14, 0)));
                ps.setTime(3, java.sql.Time.valueOf(LocalTime.of(15, 0)));
                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    public long findOrCreate(LocalDate date, LocalTime heureDebut, LocalTime heureFin) throws SQLException {
        String findSql = "SELECT id FROM creneau WHERE date_exam=? AND heure_debut=? AND heure_fin=?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(findSql)) {
            ps.setDate(1, java.sql.Date.valueOf(date));
            ps.setTime(2, java.sql.Time.valueOf(heureDebut));
            ps.setTime(3, java.sql.Time.valueOf(heureFin));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                }
            }
        }

        String insertSql = "INSERT INTO creneau(date_exam, heure_debut, heure_fin) VALUES (?,?,?)";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, java.sql.Date.valueOf(date));
            ps.setTime(2, java.sql.Time.valueOf(heureDebut));
            ps.setTime(3, java.sql.Time.valueOf(heureFin));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Create creneau failed (no generated key)");
    }
}
