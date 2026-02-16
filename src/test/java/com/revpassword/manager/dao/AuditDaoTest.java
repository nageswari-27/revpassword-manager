package com.revpassword.manager.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.revpassword.manager.db.DBConnection;

public class AuditDaoTest {

    private Connection testConn;

    @BeforeEach
    public void setUp() throws Exception {
        // Create H2 in-memory database
        testConn = DriverManager.getConnection("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1");

        // Create audit_log table
        try (Statement stmt = testConn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS audit_log (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "user_id INT NOT NULL, " +
                    "action_desc VARCHAR(255) NOT NULL)");
        }

        // Inject H2 connection into DBConnection
        DBConnection.setTestConnection(testConn);
    }

    @AfterEach
    public void tearDown() throws Exception {
        // Drop table and close connection
        try (Statement stmt = testConn.createStatement()) {
            stmt.execute("DROP TABLE audit_log");
        }
        testConn.close();

        // Clear test connection
        DBConnection.clearTestConnection();
    }

    @Test
    public void testLog() throws Exception {
        // Call the service method
        AuditDao.log(1, "Test action");

        // Verify that the row was inserted
        try (Statement stmt = testConn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM audit_log")) {

            rs.next(); // Move to first row
            int userId = rs.getInt("user_id");
            String action = rs.getString("action_desc");

            assertEquals(1, userId);
            assertEquals("Test action", action);
        }
    }
}
