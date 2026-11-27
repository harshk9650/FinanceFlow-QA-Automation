package com.financeflow.utils;

import java.math.BigDecimal;
import java.sql.*;

/** Tiny JDBC helper so UI numbers can be compared against what is really in MySQL. */
public class DbUtil {

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(
                ConfigReader.get("db.url"), ConfigReader.get("db.user"), ConfigReader.get("db.password"));
    }

    public static BigDecimal sumByType(String email, String type, String from, String to) {
        String sql = "SELECT COALESCE(SUM(t.amount),0) FROM transactions t JOIN users u ON u.id = t.user_id "
                + "WHERE u.email = ? AND t.type = ? AND t.txn_date BETWEEN ? AND ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, type);
            ps.setString(3, from);
            ps.setString(4, to);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB query failed: " + e.getMessage(), e);
        }
    }

    public static int countByDescription(String email, String description) {
        String sql = "SELECT COUNT(*) FROM transactions t JOIN users u ON u.id = t.user_id "
                + "WHERE u.email = ? AND t.description = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, description);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB query failed: " + e.getMessage(), e);
        }
    }

    public static void deleteByDescriptionPrefix(String prefix) {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(
                "DELETE FROM transactions WHERE description LIKE ?")) {
            ps.setString(1, prefix + "%");
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("DB cleanup failed: " + e.getMessage(), e);
        }
    }
}
