package ma.gestiontest.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AppSettingDAO {

    public String get(String key) throws SQLException {
        String sql = "SELECT setting_value FROM app_setting WHERE setting_key=?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return rs.getString("setting_value");
            }
        }
    }

    public int getInt(String key, int defaultValue) {
        try {
            String v = get(key);
            if (v == null || v.isBlank()) {
                return defaultValue;
            }
            return Integer.parseInt(v.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public void upsert(String key, String value) throws SQLException {
        String sql = "INSERT INTO app_setting(setting_key, setting_value) VALUES (?,?) " +
                "ON DUPLICATE KEY UPDATE setting_value=VALUES(setting_value)";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.executeUpdate();
        }
    }
}
