package com.revpassword.manager.main;

import java.sql.*;
import java.util.Scanner;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.revpassword.manager.dao.AuditDao;
import com.revpassword.manager.db.DBConnection;
import com.revpassword.manager.service.OTPService;
import com.revpassword.manager.service.PasswordGenerator;
import com.revpassword.manager.util.SecurityUtil;

public class PasswordManagerApp {
	
	private static final Logger logger = LogManager.getLogger(PasswordManagerApp.class);

    static Scanner sc = new Scanner(System.in);
    static int loggedInUserId = -1;
    static String loggedInMasterHash = null;
    static long lastActivityTime = System.currentTimeMillis();

    public static void main(String[] args) {

        while (true) {
            if (loggedInUserId != -1) {
                checkSessionTimeout();
            }

            System.out.println("\n==== PASSWORD MANAGER ====");
            System.out.println("1. Create Account");
            System.out.println("2. Login");
            System.out.println("3. Forgot Password");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            int choice =0;
            try {
            	choice = sc.nextInt();
            }catch(Exception e) {
            	logger.error("Invalid input, please enter correct inout..");
            	System.err.println("Invalid input, please enter correct inout..");
            }
            
            sc.nextLine();

            if (choice == 1) createAccount();
            else if (choice == 2) login();
            else if (choice == 3) forgotPassword();
            else if (choice == 4) {
            	logger.info("Exited successfully...Thank you..!");
            	break;
            }
            else System.out.println("Invalid choice!");
        }
    }

    // ---------------- SESSION TIMEOUT ----------------
    static void checkSessionTimeout() {
        long now = System.currentTimeMillis();
        if ((now - lastActivityTime) > (3 * 60 * 1000)) { // 3 minutes inactivity
            System.out.println("\n");
            logger.info("Session expired! Auto-logout.");
            loggedInUserId = -1;
            loggedInMasterHash = null;
        }
    }

    static void updateActivity() {
        lastActivityTime = System.currentTimeMillis();
    }

    // ---------------- ACCOUNT MANAGEMENT ----------------
    static void createAccount() {
        try {
            System.out.print("Enter name: ");
            String name = sc.nextLine();

            System.out.print("Enter email: ");
            String email = sc.nextLine();

            System.out.print("Create master password: ");
            String pass = sc.nextLine();

            String hash = SecurityUtil.sha256(pass);

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users(name,email,master_hash) VALUES(?,?,?)");
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hash);
            ps.executeUpdate();

            con.close();
            System.out.println("Account created successfully!");

        } catch (Exception e) {
        	logger.error("Create account error: {}", e.getMessage());
            //System.out.println("Create account error: " + e.getMessage());
        }
    }

    static void login() {
        try {
            System.out.print("Enter email: ");
            String email = sc.nextLine();

            System.out.print("Enter master password: ");
            String pass = sc.nextLine();

            String hash = SecurityUtil.sha256(pass);

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM users WHERE email=? AND master_hash=?");
            ps.setString(1, email);
            ps.setString(2, hash);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                loggedInUserId = rs.getInt("id");
                loggedInMasterHash = rs.getString("master_hash");
                updateActivity();
                System.out.println("Login successful!");
                AuditDao.log(loggedInUserId, "User logged in");
                userMenu();
            } else {
                System.out.println("Invalid login!");
            }
            con.close();

        } catch (Exception e) {
        	logger.error("Login error: " + e.getMessage());
            //System.out.println("Login error: " + e.getMessage());
        }
    }

    static void forgotPassword() {
        try {
            System.out.print("Enter your email: ");
            String email = sc.nextLine();

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT id FROM users WHERE email=?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                System.out.println("No account found!");
                con.close();
                return;
            }

            int userId = rs.getInt("id");

            PreparedStatement ps2 = con.prepareStatement(
                    "SELECT * FROM security_questions WHERE user_id=?");
            ps2.setInt(1, userId);
            ResultSet rs2 = ps2.executeQuery();

            int count = 0;
            while (rs2.next()) {
                count++;
                System.out.println("Q" + count + ": " + rs2.getString("question"));
                System.out.print("Answer: ");
                String ans = sc.nextLine();

                String ansHash = SecurityUtil.sha256(ans);
                if (!ansHash.equals(rs2.getString("answer_hash"))) {
                    System.out.println("Wrong answers! Recovery failed.");
                    con.close();
                    return;
                }
            }

            if (count == 0) {
                System.out.println("No security questions set. Cannot recover.");
                con.close();
                return;
            }

            System.out.print("Enter new master password: ");
            String newPass = sc.nextLine();
            String newHash = SecurityUtil.sha256(newPass);

            PreparedStatement ps3 = con.prepareStatement(
                    "UPDATE users SET master_hash=? WHERE id=?");
            ps3.setString(1, newHash);
            ps3.setInt(2, userId);
            ps3.executeUpdate();

            System.out.println("Master password reset successful!");
            con.close();

        } catch (Exception e) {
        	logger.error("Forgot password error: " + e.getMessage());
            //System.out.println("Forgot password error: " + e.getMessage());
        }
    }

    // ---------------- USER MENU ----------------
    static void userMenu() {
        while (loggedInUserId != -1) {
            updateActivity();

            System.out.println("\n==== USER MENU ====");
            System.out.println("1. Update Profile");
            System.out.println("2. Change Master Password");
            System.out.println("3. Add Security Question");
            System.out.println("4. View Vault Entries");
            System.out.println("5. Add Vault Entry");
            System.out.println("6. Search by Account Name");
            System.out.println("7. Generate Password");
            System.out.println("8. View Audit Log");
            System.out.println("9. Logout");

            System.out.print("Enter choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            if (ch == 1) updateProfile();
            else if (ch == 2) changeMasterPassword();
            else if (ch == 3) addSecurityQuestion();
            else if (ch == 4) viewVault();
            else if (ch == 5) addVaultEntry();
            else if (ch == 6) searchVault();
            else if (ch == 7) generatePasswordMenu();
            else if (ch == 8) viewAuditLog();
            else if (ch == 9) {
                AuditDao.log(loggedInUserId, "User logged out");
                loggedInUserId = -1;
                loggedInMasterHash = null;
                System.out.println("Logged out!");
            } else System.out.println("Invalid choice!");
        }
    }

    static void updateProfile() {
        try {
            System.out.print("Enter new name: ");
            String name = sc.nextLine();
            System.out.print("Enter new email: ");
            String email = sc.nextLine();

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("UPDATE users SET name=?, email=? WHERE id=?");
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, loggedInUserId);
            ps.executeUpdate();

            AuditDao.log(loggedInUserId, "Updated profile");
            System.out.println("Profile updated!");
            con.close();
        } catch (Exception e) {
        	logger.error("Update profile error: " + e.getMessage());
            //System.out.println("Update profile error: " + e.getMessage());
        }
    }

    static void changeMasterPassword() {
        try {
            System.out.print("Enter current master password: ");
            String oldPass = sc.nextLine();

            String oldHash = SecurityUtil.sha256(oldPass);
            if (!oldHash.equals(loggedInMasterHash)) {
                System.out.println("Wrong master password!");
                return;
            }

            String otp = OTPService.generateOTP();
            OTPService.storeOTP(loggedInUserId, "CHANGE_MASTER", otp);

            System.out.println("Verification code (OTP): " + otp + " (valid 2 minutes)");

            System.out.print("Enter OTP: ");
            String inputOtp = sc.nextLine();

            if (!OTPService.verifyOTP(loggedInUserId, "CHANGE_MASTER", inputOtp)) {
                System.out.println("OTP invalid/expired!");
                return;
            }

            System.out.print("Enter new master password: ");
            String newPass = sc.nextLine();
            String newHash = SecurityUtil.sha256(newPass);

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("UPDATE users SET master_hash=? WHERE id=?");
            ps.setString(1, newHash);
            ps.setInt(2, loggedInUserId);
            ps.executeUpdate();
            con.close();

            loggedInMasterHash = newHash;
            AuditDao.log(loggedInUserId, "Changed master password");
            System.out.println("Master password changed successfully!");

        } catch (Exception e) {
        	logger.error("Change password error: " + e.getMessage());
            //System.out.println("Change password error: " + e.getMessage());
        }
    }

    static void addSecurityQuestion() {
        try {
            System.out.print("Enter security question: ");
            String q = sc.nextLine();
            System.out.print("Enter answer: ");
            String ans = sc.nextLine();

            String ansHash = SecurityUtil.sha256(ans);

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO security_questions(user_id, question, answer_hash) VALUES(?,?,?)");
            ps.setInt(1, loggedInUserId);
            ps.setString(2, q);
            ps.setString(3, ansHash);
            ps.executeUpdate();
            con.close();

            AuditDao.log(loggedInUserId, "Added security question");
            System.out.println("Security question added!");

        } catch (Exception e) {
        	logger.error("Security question error: " + e.getMessage());
            //System.out.println("Security question error: " + e.getMessage());
        }
    }

    // ---------------- VAULT ----------------
    static void addVaultEntry() {
        try {
            System.out.print("Account name: ");
            String account = sc.nextLine();
            System.out.print("Username: ");
            String username = sc.nextLine();
            System.out.print("Email: ");
            String email = sc.nextLine();
            System.out.print("Password: ");
            String password = sc.nextLine();
            System.out.print("URL: ");
            String url = sc.nextLine();
            System.out.print("Category: ");
            String category = sc.nextLine();

            String key16 = SecurityUtil.getKey16(loggedInMasterHash);
            String encPass = SecurityUtil.encryptAES(password, key16);

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO vault_entries(user_id,account_name,username,email,password_enc,url,category) VALUES(?,?,?,?,?,?,?)");
            ps.setInt(1, loggedInUserId);
            ps.setString(2, account);
            ps.setString(3, username);
            ps.setString(4, email);
            ps.setString(5, encPass);
            ps.setString(6, url);
            ps.setString(7, category);
            ps.executeUpdate();

            con.close();
            AuditDao.log(loggedInUserId, "Added vault entry: " + account);
            System.out.println("Vault entry added!");
            System.out.println("Password strength: " + SecurityUtil.strength(password));

        } catch (Exception e) {
        	logger.error("Add vault error: " + e.getMessage());
            //System.out.println("Add vault error: " + e.getMessage());
        }
    }

    static void viewVault() {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT id, account_name, category, created_at, updated_at FROM vault_entries WHERE user_id=?");
            ps.setInt(1, loggedInUserId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n--- Vault Entries ---");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " +
                        rs.getString("account_name") + " | " +
                        rs.getString("category") + " | Added: " +
                        rs.getString("created_at")); 
                        //+ " | Updated: " + rs.getString("updated_at"));
            }

            System.out.print("\nEnter entry ID to view details (0 to skip): ");
            int id = sc.nextInt();
            sc.nextLine();

            if (id != 0) viewVaultDetails(id);

            con.close();
        } catch (Exception e) {
        	logger.error("View vault error: " + e.getMessage());
            //System.out.println("View vault error: " + e.getMessage());
        }
    }

    static void viewVaultDetails(int entryId) {
        try {
            System.out.print("Re-enter master password: ");
            String mp = sc.nextLine();
            String hash = SecurityUtil.sha256(mp);

            if (!hash.equals(loggedInMasterHash)) {
                System.out.println("Wrong master password!");
                return;
            }

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM vault_entries WHERE id=? AND user_id=?");
            ps.setInt(1, entryId);
            ps.setInt(2, loggedInUserId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String key16 = SecurityUtil.getKey16(loggedInMasterHash);
                String decrypted = SecurityUtil.decryptAES(rs.getString("password_enc"), key16);

                System.out.println("\n--- Entry Details ---");
                System.out.println("Account: " + rs.getString("account_name"));
                System.out.println("Username: " + rs.getString("username"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("URL: " + rs.getString("url"));
                System.out.println("Category: " + rs.getString("category"));

                System.out.print("Show password? (yes/no): ");
                String show = sc.nextLine();

                if (show.equalsIgnoreCase("yes")) {
                    System.out.println("Password: " + decrypted);
                } else {
                    System.out.println("Password: ********");
                }
                System.out.println("show: " +decrypted);

                System.out.println("Strength: " + SecurityUtil.strength(decrypted));

                System.out.print("\n1.Update  2.Delete  0.Back : ");
                int ch = sc.nextInt();
                sc.nextLine();

                if (ch == 1) updateVault(entryId);
                else if (ch == 2) deleteVault(entryId);
            } else {
                System.out.println("Entry not found!");
            }
            con.close();

        } catch (Exception e) {
        	logger.error("View details error: " + e.getMessage());
            //System.out.println("View details error: " + e.getMessage());
            e.printStackTrace();
            //Password: null
            //View details error: Cannot invoke "String.length()" because "pass" is null
        }
    }

    static void updateVault(int entryId) {
        try {
            System.out.print("Enter new password: ");
            String newPass = sc.nextLine();

            String otp = OTPService.generateOTP();
            OTPService.storeOTP(loggedInUserId, "UPDATE_ENTRY", otp);
            System.out.println("OTP: " + otp + " (valid 2 minutes)");

            System.out.print("Enter OTP: ");
            String inputOtp = sc.nextLine();

            if (!OTPService.verifyOTP(loggedInUserId, "UPDATE_ENTRY", inputOtp)) {
                System.out.println("OTP invalid/expired!");
                return;
            }

            String key16 = SecurityUtil.getKey16(loggedInMasterHash);
            String enc = SecurityUtil.encryptAES(newPass, key16);

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE vault_entries SET password_enc=? WHERE id=? AND user_id=?");
            ps.setString(1, enc);
            ps.setInt(2, entryId);
            ps.setInt(3, loggedInUserId);
            ps.executeUpdate();

            con.close();
            AuditDao.log(loggedInUserId, "Updated vault entry id: " + entryId);
            System.out.println("Updated successfully!");
            System.out.println("Strength: " + SecurityUtil.strength(newPass));

        } catch (Exception e) {
        	logger.error("Update vault error: " + e.getMessage());
            //System.out.println("Update vault error: " + e.getMessage());
        }
    }

    static void deleteVault(int entryId) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM vault_entries WHERE id=? AND user_id=?");
            ps.setInt(1, entryId);
            ps.setInt(2, loggedInUserId);
            ps.executeUpdate();

            con.close();
            AuditDao.log(loggedInUserId, "Deleted vault entry id: " + entryId);
            System.out.println("Deleted successfully!");

        } catch (Exception e) {
            System.out.println("Delete vault error: " + e.getMessage());
        }
    }

    static void searchVault() {
        try {
            System.out.print("Enter account name to search: ");
            String keyword = sc.nextLine();

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT id, account_name, category FROM vault_entries WHERE user_id=? AND account_name LIKE ?");
            ps.setInt(1, loggedInUserId);
            ps.setString(2, "%" + keyword + "%");

            ResultSet rs = ps.executeQuery();
            System.out.println("\n--- Search Results ---");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | " + rs.getString("account_name") +
                        " | " + rs.getString("category"));
            }
            con.close();

        } catch (Exception e) {
        	logger.error("Search error: " + e.getMessage());
//            System.out.println("Search error: " + e.getMessage());
        }
    }

    // ---------------- PASSWORD GENERATOR ----------------
    static void generatePasswordMenu() {
        System.out.print("Length: ");
        int len = sc.nextInt();
        sc.nextLine();

        System.out.print("Include letters? (yes/no): ");
        boolean letters = sc.nextLine().equalsIgnoreCase("yes");

        System.out.print("Include numbers? (yes/no): ");
        boolean nums = sc.nextLine().equalsIgnoreCase("yes");

        System.out.print("Include special chars? (yes/no): ");
        boolean special = sc.nextLine().equalsIgnoreCase("yes");

        String pass = PasswordGenerator.generate(len, letters, nums, special);

        if (pass.equals("")) {
            System.out.println("No character set selected!");
            return;
        }

        System.out.println("Generated Password: " + pass);
        System.out.println("Strength: " + SecurityUtil.strength(pass));
        System.out.println("(Copy manually from console)");
    }

    // ---------------- AUDIT LOG ----------------
    
    static void viewAuditLog() {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
            	    "SELECT action_desc, timestamp FROM (" +
            	    " SELECT action_desc, timestamp FROM audit_log " +
            	    " WHERE user_id=? ORDER BY id DESC" +
            	    ") WHERE ROWNUM <= 10"
            	);

            ps.setInt(1, loggedInUserId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n--- Last 10 Activities ---");
            while (rs.next()) {
                System.out.println(rs.getString("timestamp") + " -> " + rs.getString("action_desc"));
            }
            con.close();

        } 
        catch (Exception e) {
        	logger.error("Audit log error: " + e.getMessage());
            //System.out.println("Audit log error: " + e.getMessage());
        }
    }
}

