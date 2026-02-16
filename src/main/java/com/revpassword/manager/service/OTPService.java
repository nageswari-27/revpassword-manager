package com.revpassword.manager.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Random;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.revpassword.manager.db.DBConnection;

public class OTPService {
	private static final Logger logger = LogManager.getLogger(OTPService.class);


    public static String generateOTP() {
        Random r = new Random();
        int otp = 100000 + r.nextInt(900000);
        return String.valueOf(otp);
    }

    public static void storeOTP(int userId, String purpose, String otp) {
        try {
            long expiresAt = System.currentTimeMillis() + (2 * 60 * 1000); // 2 minutes
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO verification_codes(user_id, code, purpose, expires_at, used) VALUES(?,?,?,?,'N')");
            ps.setInt(1, userId);
            ps.setString(2, otp);
            ps.setString(3, purpose);
            ps.setLong(4, expiresAt);
            ps.executeUpdate();
            con.close();
        } catch (Exception e) {
        	logger.error("OTP store error: {}", e.getMessage());
            //System.out.println("OTP store error: " + e.getMessage());
        }
    }

    public static boolean verifyOTP(int userId, String purpose, String inputOtp) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
            	    "SELECT * FROM verification_codes " +
            	    "WHERE user_id=? AND purpose=? AND code=? AND used=? " +
            	    "ORDER BY id DESC " +
            	    "FETCH FIRST 1 ROW ONLY"
            	);

            ps.setInt(1, userId);
            ps.setString(2, purpose);
            ps.setString(3, inputOtp);
            ps.setString(4, "N");


            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                long exp = rs.getLong("expires_at");
                int id = rs.getInt("id");

                if (System.currentTimeMillis() <= exp) {
                	PreparedStatement ps2 = con.prepareStatement(
                		    "UPDATE verification_codes SET used='Y' WHERE id=?"
                		);

                    ps2.setInt(1, id);
                    ps2.executeUpdate();
                    con.close();
                    return true;
                }
            }
            con.close();
        } catch (Exception e) {
        	logger.error("OTP verify error: " + e.getMessage());
            //System.out.println("OTP verify error: " + e.getMessage());
        }
        return false;
    }
}
