package model;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    // ====== Fields ======
    private int usrId;
    private String usrName;
    private String password;
    private String address;
    private String phone;
    private String mail;
    private String exp;

    // ====== Getters / Setters ======
    public int getUsrId() { return usrId; }
    public void setUsrId(int usrId) { this.usrId = usrId; }
    public String getUsrName() { return usrName; }
    public void setUsrName(String usrName) { this.usrName = usrName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getMail() { return mail; }
    public void setMail(String mail) { this.mail = mail; }
    public String getExp() { return exp; }
    public void setExp(String exp) { this.exp = exp; }

    // ====== JNDI DS Helper (集中管理) ======
    private static DataSource getDataSource() throws IdealException {
        try {
            Context ic = new InitialContext();
            // context.xml 等で定義している JNDI 名を使用
            return (DataSource) ic.lookup("java:comp/env/mariadb");
        } catch (NamingException e) {
            // JNDI 解決失敗は DB 相当の障害扱いに寄せる
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }

    // ====== Row → User 変換 ======
    private static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUsrId(rs.getInt("usr_id"));
        u.setUsrName(rs.getString("usr_name"));
        u.setPassword(rs.getString("password"));
        u.setAddress(rs.getString("address"));
        u.setPhone(rs.getString("phone"));
        u.setMail(rs.getString("mail"));
        u.setExp(rs.getString("exp"));
        return u;
    }

    // ====== Login (ID+PW) 互換用 ======
    public static User login(int usrId, String password) throws IdealException {
        if (password == null) {
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
        final String sql =
            "SELECT `usr_id`,`usr_name`,`password`,`address`,`phone`,`mail`,`exp` " +
            "  FROM `user` WHERE `usr_id` = ? AND `password` = ?";
        try (Connection conn = getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, usrId);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
            return null; // 認証失敗
        } catch (SQLException e) {
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }

    // ====== Login (Name+PW) 推奨 ======
    public static User loginByName(String usrName, String password) throws IdealException {
        if (usrName == null || usrName.trim().isEmpty() || password == null) {
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
        final String sql =
            "SELECT `usr_id`,`usr_name`,`password`,`address`,`phone`,`mail`,`exp` " +
            "  FROM `user` WHERE `usr_name` = ? AND `password` = ?";
        try (Connection conn = getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usrName.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
            return null; // 認証失敗
        } catch (SQLException e) {
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }

    // ====== Get (by ID) ======
    public static User getUser(int usrId) throws IdealException {
        final String sql =
            "SELECT `usr_id`,`usr_name`,`password`,`address`,`phone`,`mail`,`exp` " +
            "  FROM `user` WHERE `usr_id` = ?";
        try (Connection conn = getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, usrId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }

    // ====== Get (by Name) 追加 ======
    public static User getUserByName(String usrName) throws IdealException {
        final String sql =
            "SELECT `usr_id`,`usr_name`,`password`,`address`,`phone`,`mail`,`exp` " +
            "  FROM `user` WHERE `usr_name` = ?";
        try (Connection conn = getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usrName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }

    // ====== Insert ======
    public static User insert(User user) throws IdealException {
        final String sql =
            "INSERT INTO `user` (`usr_name`,`password`,`address`,`phone`,`mail`,`exp`) " +
            "VALUES (?,?,?,?,?,?)";
        try (Connection conn = getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsrName());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getAddress());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getMail());
            ps.setString(6, user.getExp());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setUsrId(keys.getInt(1));
                }
            }
            return user;
        } catch (SQLException e) {
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }

    // ====== Update ======
    public static User update(User user) throws IdealException {
        final String sql =
            "UPDATE `user` " +
            "   SET `usr_name` = ?, `password` = ?, `address` = ?, `phone` = ?, `mail` = ?, `exp` = ? " +
            " WHERE `usr_id` = ?";
        try (Connection conn = getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsrName());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getAddress());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getMail());
            ps.setString(6, user.getExp());
            ps.setInt(7, user.getUsrId());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
            }
            return user;
        } catch (SQLException e) {
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }

    // ====== Delete (by entity) 既存互換 ======
    public static void delete(User user) throws IdealException {
        deleteById(user.getUsrId());
    }

    // ====== Delete (by ID) 追加 ======
    public static void deleteById(int usrId) throws IdealException {
        final String sql = "DELETE FROM `user` WHERE `usr_id` = ?";
        try (Connection conn = getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, usrId);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
            }
        } catch (SQLException e) {
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }

    // ====== Exists (by Name) 追加：ユーザー名重複チェック等に ======
    public static boolean existsUsrName(String usrName) throws IdealException {
        final String sql = "SELECT 1 FROM `user` WHERE `usr_name` = ? LIMIT 1";
        try (Connection conn = getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usrName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }
}
