package gestiondepenses.service;

import gestiondepenses.dao.Db;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserService {

    public boolean register(String username, String password) {
        if (username == null || password == null) return false;

        String u = username.trim();
        String p = password.trim();
        if (u.isEmpty() || p.isEmpty()) return false;

        String sql = "INSERT INTO users(username, password) VALUES(?, ?)";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u);
            ps.setString(2, p); // simple for school project
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            // username exists or other issue
            return false;
        }
    }

    public Integer login(String username, String password) {
        if (username == null || password == null) return null;

        String u = username.trim();
        String p = password.trim();

        String sql = "SELECT id FROM users WHERE username=? AND password=?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, u);
            ps.setString(2, p);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
                return null;
            }
        } catch (Exception e) {
            throw new RuntimeException("Login error", e);
        }
    }
}
