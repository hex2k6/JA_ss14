package Bai1;

import java.sql.*;
import java.math.BigDecimal;

public class SafeTransferOptimized {
    public static void transfer(String fromId, String toId, BigDecimal amount) throws SQLException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Amount must be > 0");

        try (Connection conn = DriverManager.getConnection(DBConfig.JDBC_URL, DBConfig.DB_USER, DBConfig.DB_PASSWORD)) {
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);

            String checkSql = "SELECT Balance FROM Accounts WHERE AccountId = ?";
            String callSql = "{call sp_UpdateBalance(?, ?)}";
            String resultSql = "SELECT AccountId, FullName, Balance FROM Accounts WHERE AccountId IN (?, ?) ORDER BY AccountId";

            try (PreparedStatement psCheck = conn.prepareStatement(checkSql);
                 CallableStatement cs = conn.prepareCall(callSql);
                 PreparedStatement psResult = conn.prepareStatement(resultSql)) {

                psCheck.setString(1, fromId);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Sender not found: " + fromId);
                    BigDecimal bal = rs.getBigDecimal("Balance");
                    if (bal == null || bal.compareTo(amount) < 0) throw new SQLException("Insufficient funds");
                }

                cs.setString(1, fromId);
                cs.setBigDecimal(2, amount.negate());
                cs.executeUpdate();

                cs.setString(1, toId);
                cs.setBigDecimal(2, amount);
                cs.executeUpdate();

                conn.commit();
                System.out.println("Transfer successful: " + amount + " from " + fromId + " to " + toId);

                psResult.setString(1, fromId);
                psResult.setString(2, toId);
                try (ResultSet rs = psResult.executeQuery()) {
                    System.out.printf("%-10s %-20s %15s%n", "AccountId", "FullName", "Balance");
                    while (rs.next()) {
                        System.out.printf("%-10s %-20s %15.2f%n",
                                rs.getString("AccountId"),
                                rs.getString("FullName"),
                                rs.getBigDecimal("Balance"));
                    }
                }

            } catch (SQLException ex) {
                try { conn.rollback(); } catch (SQLException rb) { System.err.println("Rollback error: " + rb.getMessage()); }
                throw ex;
            } finally {
                try { conn.setAutoCommit(true); } catch (SQLException ignore) {}
            }
        }
    }
}

