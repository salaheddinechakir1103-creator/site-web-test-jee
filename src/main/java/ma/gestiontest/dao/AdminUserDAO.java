package ma.gestiontest.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminUserDAO {

    public boolean authenticate(String username, String password) throws SQLException {
        String sql = "SELECT 1 FROM admin_user WHERE username=? AND enabled=TRUE AND password_hash=SHA2(?, 256)";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean tableExists() {
        String sql = "SELECT 1 FROM admin_user LIMIT 1";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.executeQuery();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
