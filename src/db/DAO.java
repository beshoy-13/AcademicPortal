package db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object — Academic Course & Certification Portal
 * Schema: Phase2.sql (IS211/SIS211)
 * All SQL is written manually — no ORM used.
 */
public class DAO {

    // ═══════════════════════════════════════════════════════════════
    // INSERT OPERATIONS
    // ═══════════════════════════════════════════════════════════════

    /** INSERT 1: Add a new Student */
    public static boolean insertStudent(int id, String fullName, String email) {
        String sql = "INSERT INTO STUDENT (STUDENT_ID, FULL_NAME, EMAIL, ACCOUNT_CREATED) VALUES (?, ?, ?, GETDATE())";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id); ps.setString(2, fullName); ps.setString(3, email);
            ps.executeUpdate(); return true;
        } catch (SQLException e) { System.err.println("[DAO] insertStudent: " + e.getMessage()); return false; }
    }

    /** INSERT 2: Add a new Program */
    public static boolean insertProgram(int id, String title, String difficulty, double fee, int categoryId, int instructorId) {
        String sql = "INSERT INTO PROGRAM (PROGRAM_ID, TITLE, DIFFICYLTY_LEVEL, REGISTRATION_FEE, STATUS, CATEGORY_ID, INSTRUCTOR_ID) VALUES (?, ?, ?, ?, 'Active', ?, ?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id); ps.setString(2, title); ps.setString(3, difficulty);
            ps.setDouble(4, fee); ps.setInt(5, categoryId); ps.setInt(6, instructorId);
            ps.executeUpdate(); return true;
        } catch (SQLException e) { System.err.println("[DAO] insertProgram: " + e.getMessage()); return false; }
    }

    /** INSERT 3: Enroll a student in a program */
    public static boolean insertEnrollment(int enrollId, int studentId, int programId) {
        String sql = "INSERT INTO ENROLLMENT (ENROLLMENT_ID, STUDENT_ID, PROGRAM_ID, SIGNUP_DATE, UNITS_COMPLETED, PROGRESS_PCT) VALUES (?, ?, ?, GETDATE(), 0, 0)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, enrollId); ps.setInt(2, studentId); ps.setInt(3, programId);
            ps.executeUpdate(); return true;
        } catch (SQLException e) { System.err.println("[DAO] insertEnrollment: " + e.getMessage()); return false; }
    }

    /** INSERT 4: Issue a credential */
    public static boolean insertCredential(int credId, int studentId, int programId, String code) {
        String sql = "INSERT INTO CREDENTIAL (CREDENTIAL_ID, STUDENT_ID, PROGRAM_ID, VERIFICATION_CODE, ISSUED_DATE) VALUES (?, ?, ?, ?, GETDATE())";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, credId); ps.setInt(2, studentId); ps.setInt(3, programId); ps.setString(4, code);
            ps.executeUpdate(); return true;
        } catch (SQLException e) { System.err.println("[DAO] insertCredential: " + e.getMessage()); return false; }
    }

    // ═══════════════════════════════════════════════════════════════
    // DELETE OPERATIONS
    // ═══════════════════════════════════════════════════════════════

    /** DELETE 1: Delete enrollment by ID */
    public static boolean deleteEnrollment(int enrollmentId) {
        String sql = "DELETE FROM ENROLLMENT WHERE ENROLLMENT_ID = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, enrollmentId); return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DAO] deleteEnrollment: " + e.getMessage()); return false; }
    }

    /** DELETE 2: Delete a credential by ID */
    public static boolean deleteCredential(int credentialId) {
        String sql = "DELETE FROM CREDENTIAL WHERE CREDENTIAL_ID = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, credentialId); return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DAO] deleteCredential: " + e.getMessage()); return false; }
    }

    // ═══════════════════════════════════════════════════════════════
    // UPDATE OPERATIONS
    // ═══════════════════════════════════════════════════════════════

    /** UPDATE 1: Update student name and email */
    public static boolean updateStudent(int studentId, String newName, String newEmail) {
        String sql = "UPDATE STUDENT SET FULL_NAME = ?, EMAIL = ? WHERE STUDENT_ID = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newName); ps.setString(2, newEmail); ps.setInt(3, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DAO] updateStudent: " + e.getMessage()); return false; }
    }

    /** UPDATE 2: Update enrollment progress */
    public static boolean updateEnrollmentProgress(int enrollmentId, int unitsCompleted, int progressPct) {
        String sql = "UPDATE ENROLLMENT SET UNITS_COMPLETED = ?, PROGRESS_PCT = ? WHERE ENROLLMENT_ID = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, unitsCompleted); ps.setInt(2, progressPct); ps.setInt(3, enrollmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DAO] updateEnrollmentProgress: " + e.getMessage()); return false; }
    }

    /** UPDATE 3: Toggle program status */
    public static boolean updateProgramStatus(int programId, String status) {
        String sql = "UPDATE PROGRAM SET STATUS = ? WHERE PROGRAM_ID = ?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status); ps.setInt(2, programId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println("[DAO] updateProgramStatus: " + e.getMessage()); return false; }
    }

    // ═══════════════════════════════════════════════════════════════
    // SELECT — SINGLE TABLE
    // ═══════════════════════════════════════════════════════════════

    public static ResultSet getAllStudents() throws SQLException {
        String sql = "SELECT STUDENT_ID, FULL_NAME, EMAIL, ACCOUNT_CREATED FROM STUDENT ORDER BY STUDENT_ID";
        return DBConnection.getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY).executeQuery(sql);
    }

    public static ResultSet getAllInstructors() throws SQLException {
        String sql = "SELECT INSTRUCTOR_ID, FULL_NAME, EMAIL FROM INSTRUCTOR ORDER BY INSTRUCTOR_ID";
        return DBConnection.getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY).executeQuery(sql);
    }

    public static ResultSet getAllCategories() throws SQLException {
        String sql = "SELECT CATEGORY_ID, CATEGORY_NAME FROM CATEGORY ORDER BY CATEGORY_ID";
        return DBConnection.getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY).executeQuery(sql);
    }

    public static ResultSet getAllPrograms() throws SQLException {
        String sql = "SELECT p.PROGRAM_ID, p.TITLE, p.DIFFICYLTY_LEVEL, p.REGISTRATION_FEE, p.STATUS, c.CATEGORY_NAME, i.FULL_NAME AS INSTRUCTOR "
                   + "FROM PROGRAM p JOIN CATEGORY c ON p.CATEGORY_ID=c.CATEGORY_ID JOIN INSTRUCTOR i ON p.INSTRUCTOR_ID=i.INSTRUCTOR_ID ORDER BY p.PROGRAM_ID";
        return DBConnection.getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY).executeQuery(sql);
    }

    public static ResultSet getAllEnrollments() throws SQLException {
        String sql = "SELECT e.ENROLLMENT_ID, s.FULL_NAME AS STUDENT, p.TITLE AS PROGRAM, e.SIGNUP_DATE, e.UNITS_COMPLETED, e.PROGRESS_PCT "
                   + "FROM ENROLLMENT e JOIN STUDENT s ON e.STUDENT_ID=s.STUDENT_ID JOIN PROGRAM p ON e.PROGRAM_ID=p.PROGRAM_ID ORDER BY e.ENROLLMENT_ID";
        return DBConnection.getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY).executeQuery(sql);
    }

    public static ResultSet getAllCredentials() throws SQLException {
        String sql = "SELECT cr.CREDENTIAL_ID, s.FULL_NAME AS STUDENT, p.TITLE AS PROGRAM, cr.VERIFICATION_CODE, cr.ISSUED_DATE "
                   + "FROM CREDENTIAL cr JOIN STUDENT s ON cr.STUDENT_ID=s.STUDENT_ID JOIN PROGRAM p ON cr.PROGRAM_ID=p.PROGRAM_ID ORDER BY cr.CREDENTIAL_ID";
        return DBConnection.getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY).executeQuery(sql);
    }

    public static ResultSet getAllLearningUnits() throws SQLException {
        String sql = "SELECT lu.UNIT_ID, p.TITLE AS PROGRAM, lu.SEQUENCE_ORDER, lu.UNIT_TITLE, lu.ESTIMATED_TIME "
                   + "FROM LEARNING_UNIT lu JOIN PROGRAM p ON lu.PROGRAM_ID=p.PROGRAM_ID ORDER BY lu.PROGRAM_ID, lu.SEQUENCE_ORDER";
        return DBConnection.getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY).executeQuery(sql);
    }

    // ═══════════════════════════════════════════════════════════════
    // INQUIRY QUERIES (6 analytics — all use JOINs)
    // ═══════════════════════════════════════════════════════════════

    public static ResultSet getMostPopularProgram() throws SQLException {
        String sql = "SELECT TOP 1 p.TITLE, COUNT(e.ENROLLMENT_ID) AS TOTAL_SIGNUPS FROM PROGRAM p JOIN ENROLLMENT e ON p.PROGRAM_ID=e.PROGRAM_ID GROUP BY p.TITLE ORDER BY TOTAL_SIGNUPS DESC";
        return DBConnection.getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY).executeQuery(sql);
    }

    public static ResultSet getProgramsNoSignupsLastMonth() throws SQLException {
        String sql = "SELECT p.PROGRAM_ID, p.TITLE, p.STATUS, c.CATEGORY_NAME FROM PROGRAM p JOIN CATEGORY c ON p.CATEGORY_ID=c.CATEGORY_ID "
                   + "WHERE p.PROGRAM_ID NOT IN (SELECT DISTINCT PROGRAM_ID FROM ENROLLMENT WHERE SIGNUP_DATE >= DATEADD(MONTH,-1,GETDATE())) ORDER BY p.PROGRAM_ID";
        return DBConnection.getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY).executeQuery(sql);
    }

    public static ResultSet getTopInstructorLastMonth() throws SQLException {
        String sql = "SELECT TOP 1 i.FULL_NAME AS INSTRUCTOR, i.EMAIL, COUNT(e.ENROLLMENT_ID) AS SIGNUPS_LAST_MONTH "
                   + "FROM INSTRUCTOR i JOIN PROGRAM p ON i.INSTRUCTOR_ID=p.INSTRUCTOR_ID JOIN ENROLLMENT e ON p.PROGRAM_ID=e.PROGRAM_ID "
                   + "WHERE e.SIGNUP_DATE >= DATEADD(MONTH,-1,GETDATE()) GROUP BY i.INSTRUCTOR_ID, i.FULL_NAME, i.EMAIL ORDER BY SIGNUPS_LAST_MONTH DESC";
        return DBConnection.getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY).executeQuery(sql);
    }

    public static ResultSet getStudentsNoProgressLastMonth() throws SQLException {
        String sql = "SELECT s.STUDENT_ID, s.FULL_NAME, s.EMAIL, p.TITLE AS PROGRAM, e.SIGNUP_DATE, e.PROGRESS_PCT "
                   + "FROM STUDENT s JOIN ENROLLMENT e ON s.STUDENT_ID=e.STUDENT_ID JOIN PROGRAM p ON e.PROGRAM_ID=p.PROGRAM_ID "
                   + "WHERE e.SIGNUP_DATE >= DATEADD(MONTH,-1,GETDATE()) AND e.PROGRESS_PCT=0 ORDER BY s.STUDENT_ID";
        return DBConnection.getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY).executeQuery(sql);
    }

    public static ResultSet getActiveProgramsByCategory() throws SQLException {
        String sql = "SELECT c.CATEGORY_NAME, p.TITLE, p.DIFFICYLTY_LEVEL, p.REGISTRATION_FEE, i.FULL_NAME AS INSTRUCTOR "
                   + "FROM CATEGORY c JOIN PROGRAM p ON c.CATEGORY_ID=p.CATEGORY_ID JOIN INSTRUCTOR i ON p.INSTRUCTOR_ID=i.INSTRUCTOR_ID "
                   + "WHERE p.STATUS='Active' ORDER BY c.CATEGORY_NAME, p.TITLE";
        return DBConnection.getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY).executeQuery(sql);
    }

    public static ResultSet getStudentCredentialCounts() throws SQLException {
        String sql = "SELECT s.FULL_NAME, s.EMAIL, COUNT(cr.CREDENTIAL_ID) AS CREDENTIALS_EARNED "
                   + "FROM STUDENT s LEFT JOIN CREDENTIAL cr ON s.STUDENT_ID=cr.STUDENT_ID "
                   + "GROUP BY s.STUDENT_ID, s.FULL_NAME, s.EMAIL ORDER BY CREDENTIALS_EARNED DESC, s.FULL_NAME";
        return DBConnection.getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY).executeQuery(sql);
    }

    // ═══════════════════════════════════════════════════════════════
    // HELPERS
    // ═══════════════════════════════════════════════════════════════

    public static int getNextId(String table, String idCol) {
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT ISNULL(MAX(" + idCol + "),0)+1 FROM " + table)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { System.err.println("[DAO] getNextId: " + e.getMessage()); }
        return 1;
    }

    public static List<String[]> getCategoryList() {
        return queryList("SELECT CATEGORY_ID, CATEGORY_NAME FROM CATEGORY ORDER BY CATEGORY_ID", "CATEGORY_ID", "CATEGORY_NAME");
    }
    public static List<String[]> getInstructorList() {
        return queryList("SELECT INSTRUCTOR_ID, FULL_NAME FROM INSTRUCTOR ORDER BY INSTRUCTOR_ID", "INSTRUCTOR_ID", "FULL_NAME");
    }
    public static List<String[]> getStudentList() {
        return queryList("SELECT STUDENT_ID, FULL_NAME FROM STUDENT ORDER BY STUDENT_ID", "STUDENT_ID", "FULL_NAME");
    }
    public static List<String[]> getProgramList() {
        return queryList("SELECT PROGRAM_ID, TITLE FROM PROGRAM ORDER BY PROGRAM_ID", "PROGRAM_ID", "TITLE");
    }
    public static List<String[]> getEnrollmentList() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT e.ENROLLMENT_ID, s.FULL_NAME+' -> '+p.TITLE AS LABEL FROM ENROLLMENT e JOIN STUDENT s ON e.STUDENT_ID=s.STUDENT_ID JOIN PROGRAM p ON e.PROGRAM_ID=p.PROGRAM_ID ORDER BY e.ENROLLMENT_ID";
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new String[]{rs.getString("ENROLLMENT_ID"), rs.getString("LABEL")});
        } catch (SQLException e) { System.err.println("[DAO] getEnrollmentList: " + e.getMessage()); }
        return list;
    }
    public static List<String[]> getCredentialList() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT cr.CREDENTIAL_ID, s.FULL_NAME+' / '+p.TITLE AS LABEL FROM CREDENTIAL cr JOIN STUDENT s ON cr.STUDENT_ID=s.STUDENT_ID JOIN PROGRAM p ON cr.PROGRAM_ID=p.PROGRAM_ID ORDER BY cr.CREDENTIAL_ID";
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new String[]{rs.getString("CREDENTIAL_ID"), rs.getString("LABEL")});
        } catch (SQLException e) { System.err.println("[DAO] getCredentialList: " + e.getMessage()); }
        return list;
    }

    private static List<String[]> queryList(String sql, String col1, String col2) {
        List<String[]> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new String[]{rs.getString(col1), rs.getString(col2)});
        } catch (SQLException e) { System.err.println("[DAO] queryList: " + e.getMessage()); }
        return list;
    }
}
