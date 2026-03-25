package Bai1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBInit {
    public static void main(String[] args) {
        try {
            init();
            System.out.println("Init completed.");
        } catch (SQLException e) {
            System.err.println("Init failed: " + e.getMessage());
        }
    }

    public static void init() throws SQLException {
        try (Connection conn = DriverManager.getConnection(DBConfig.JDBC_URL, DBConfig.DB_USER, DBConfig.DB_PASSWORD);
             Statement st = conn.createStatement()) {

            String dropTable = "DROP TABLE IF EXISTS Accounts;";
            String createTable =
                    "CREATE TABLE Accounts (" +
                            "AccountId VARCHAR(10) PRIMARY KEY, " +
                            "FullName NVARCHAR(50), " +
                            "Balance DECIMAL(18,2)" +
                            ");";
            String deleteData = "DELETE FROM Accounts WHERE 1=1;"; // an toàn nếu table tồn tại
            String insertData =
                    "INSERT INTO Accounts (AccountId, FullName, Balance) VALUES " +
                            "('ACC01', 'Nguyen Van A', 5000.00), " +
                            "('ACC02', 'Tran Thi B', 2000.00);";

            String dropProc = "DROP PROCEDURE IF EXISTS sp_UpdateBalance;";
            String createProc =
                    "CREATE PROCEDURE sp_UpdateBalance(IN Id VARCHAR(10), IN Amount DECIMAL(18,2)) " +
                            "BEGIN " +
                            "  UPDATE Accounts SET Balance = Balance + Amount WHERE AccountId = Id; " +
                            "END;";

            st.executeUpdate(dropTable);
            st.executeUpdate(createTable);
            st.executeUpdate(insertData);
            st.executeUpdate(dropProc);
            st.executeUpdate(createProc);
        }
    }
}

