package service;

import java.sql.*;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

/**
 * Only READ-ONLY aggregated queries for charts.
 * Keeps backend safe: no inserts/updates here.
 */
public class ChartDataService {

    private final Connection conn;

    public ChartDataService(Connection conn) {
        this.conn = conn;
    }

    /** Returns totals per month (1..12) for the given year, split by type. */
    public Map<Integer, Double> getTotalsByMonth(int year, String type) throws SQLException {
        // SQLite: strftime('%m', date) returns '01'..'12'
        String sql = """
            SELECT CAST(strftime('%m', date) AS INTEGER) AS mois,
                   SUM(montant) AS total
            FROM operations
            WHERE strftime('%Y', date) = ?
              AND type = ?
            GROUP BY mois
            ORDER BY mois
        """;

        Map<Integer, Double> result = new HashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(year));
            ps.setString(2, type);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int mois = rs.getInt("mois");          // 1..12
                    double total = rs.getDouble("total");
                    result.put(mois, total);
                }
            }
        }
        return result;
    }

    /** Returns expense totals by category for a given YearMonth (e.g., 2026-01). */
    public Map<String, Double> getExpensesByCategory(YearMonth ym) throws SQLException {
        String sql = """
            SELECT categorie, SUM(montant) AS total
            FROM operations
            WHERE type = 'DEPENSE'
              AND strftime('%Y-%m', date) = ?
            GROUP BY categorie
            ORDER BY total DESC
        """;

        Map<String, Double> result = new HashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ym.toString()); // "YYYY-MM"
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String cat = rs.getString("categorie");
                    double total = rs.getDouble("total");
                    result.put(cat, total);
                }
            }
        }
        return result;
    }
}
