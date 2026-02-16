package com.revpassword.manager.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.revpassword.manager.db.DBConnection;

public class AuditDao {
	
	private static final Logger logger = LogManager.getLogger(AuditDao.class);


    public static void log(int userId, String action) {
    	Connection con = null;
        PreparedStatement ps = null;
        try {
             con = DBConnection.getConnection();
             ps = con.prepareStatement(
                    "INSERT INTO audit_log(user_id, action_desc) VALUES(?,?)");
            ps.setInt(1, userId);
            ps.setString(2, action);
            ps.executeUpdate();
            
            
        } catch (Exception e) {
        	logger.error("Audit error: " + e.getMessage());
        	//System.out.println("Audit error: " + e.getMessage());
        }finally {
            try { if (ps != null) ps.close(); } 
            catch (Exception ex) { logger.warn("Failed to close PreparedStatement", ex); }

            try {
                if (con != null && con != DBConnection.getTestConnection()) {
                    con.close();
                }
            } catch (Exception ex) {
                logger.warn("Failed to close Connection", ex);
            }
        }
    }
}
