package com.revpassword.manager.db;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.h2.jdbcx.JdbcDataSource;

public class DBConnectionTest {

    private Connection testConn;

    @BeforeEach
    public void setUp() throws Exception {
        // Create H2 in-memory test connection
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1");
        ds.setUser("sa");
        ds.setPassword("");

        testConn = ds.getConnection();

        // Inject the test connection into DBConnection
        DBConnection.setTestConnection(testConn);
    }

    @AfterEach
    public void tearDown() throws Exception {
        // Clear test connection
        DBConnection.clearTestConnection();

        if (testConn != null && !testConn.isClosed()) {
            testConn.close();
        }
    }

    @Test
    public void testSetAndGetTestConnection() {
        assertNotNull(DBConnection.getTestConnection(), "Test connection should not be null");
        assertEquals(testConn, DBConnection.getTestConnection(), "Returned connection should match injected test connection");
    }

    @Test
    public void testClearTestConnection() {
        DBConnection.clearTestConnection();
        assertNull(DBConnection.getTestConnection(), "Test connection should be null after clearing");
    }

    @Test
    public void testGetConnectionReturnsTestConnection() throws Exception {
        Connection conn = DBConnection.getConnection();
        assertNotNull(conn, "getConnection should return a connection");
        assertEquals(testConn, conn, "getConnection should return the test connection if set");
    }

    @Test
    public void testConnectionUsable() throws SQLException {
        // Ensure we can execute a simple query
        try (Statement stmt = testConn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS test_table(id INT PRIMARY KEY, name VARCHAR(50))");
        }
    }
}
