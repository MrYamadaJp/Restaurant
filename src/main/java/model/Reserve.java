package model;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class Reserve {

    // ====== フィールド ======
    private int rsvId;
    private int usrId;
    private String usrName; // 未使用想定（表示はセッションの userInfo を利用）
    // 表示用の分割成分（JSP互換用）
    private int rsvYy;
    private int rsvMm;
    private int rsvDd;
    private int rsvHh;
    private int rsvMi;
    private int person;
    private int tableId;
    private String tableName;
    private int courseId;
    private String courseName;
    private String appDate;
    private int appYy;
    private int appMm;
    private int appDd;
    private int appHh;
    private int appMi;

    // ★ 追加：実体の予約日時（TIMESTAMP 相当）
    private LocalDateTime rsvDate;

    // ====== JNDI DataSource ======
    private static DataSource ds;
    private static DataSource getDataSource() throws NamingException {
        if (ds == null) {
            InitialContext ic = new InitialContext();
            // あなたの context.xml の <Resource name="mariadb" .../> に合わせる
            ds = (DataSource) ic.lookup("java:comp/env/mariadb");
        }
        return ds;
    }
    private Connection getConnection() throws SQLException, NamingException {
        return getDataSource().getConnection();
    }

    // ====== Getter / Setter ======
    public int getRsvId() { return rsvId; }
    public void setRsvId(int rsvId) { this.rsvId = rsvId; }
    public int getUsrId() { return usrId; }
    public void setUsrId(int usrId) { this.usrId = usrId; }
    public String getUsrName() { return usrName; }
    public void setUsrName(String useName) { this.usrName = useName; }
    public int getRsvYy() { return rsvYy; }
    public void setRsvYy(int rsvYy) { this.rsvYy = rsvYy; }
    public int getRsvMm() { return rsvMm; }
    public void setRsvMm(int rsvMm) { this.rsvMm = rsvMm; }
    public int getRsvDd() { return rsvDd; }
    public void setRsvDd(int rsvDd) { this.rsvDd = rsvDd; }
    public int getRsvHh() { return rsvHh; }
    public void setRsvHh(int rsvHh) { this.rsvHh = rsvHh; }
    public int getRsvMi() { return rsvMi; }
    public void setRsvMi(int rsvMi) { this.rsvMi = rsvMi; }
    public int getPerson() { return person; }
    public void setPerson(int person) { this.person = person; }
    public int getTableId() { return tableId; }
    public void setTableId(int tableId) { this.tableId = tableId; }
    public String getTableName() { return tableName; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public String getAppDate() { return appDate; }
    public void setAppDate(String appDate) { this.appDate = appDate; }
    public int getAppYy() { return appYy; }
    public void setAppYy(int appYy) { this.appYy = appYy; }
    public int getAppMm() { return appMm; }
    public void setAppMm(int appMm) { this.appMm = appMm; }
    public int getAppDd() { return appDd; }
    public void setAppDd(int appDd) { this.appDd = appDd; }
    public int getAppHh() { return appHh; }
    public void setAppHh(int appHh) { this.appHh = appHh; }
    public int getAppMi() { return appMi; }
    public void setAppMi(int appMi) { this.appMi = appMi; }

    // ★ 追加：rsv_date の getter / setter（既存呼び出し互換）
    public LocalDateTime getRsvLocalDateTime() { return rsvDate; }
    public void setRsvLocalDateTime(LocalDateTime rsvDate) {
        this.rsvDate = rsvDate;
        if (rsvDate != null) {
            this.rsvYy = rsvDate.getYear();
            this.rsvMm = rsvDate.getMonthValue();
            this.rsvDd = rsvDate.getDayOfMonth();
            this.rsvHh = rsvDate.getHour();
            this.rsvMi = rsvDate.getMinute();
        }
    }

    // ====== 予約一覧取得 ======
    public ArrayList<Reserve> getReserveList(int usrId) throws IdealException {
        ArrayList<Reserve> list = new ArrayList<>();

        final String sql =
            "SELECT r.rsv_id, r.app_date, r.usr_id, r.rsv_date, r.person, r.table_id, t.table_name, " +
            "       r.c_id, c.c_name AS course_name " +
            "  FROM reserve r " +
            "  LEFT JOIN table_loc t ON t.table_id = r.table_id " +
            "  LEFT JOIN course c ON c.c_id = r.c_id " +
            " WHERE r.usr_id = ? " +
            " ORDER BY r.rsv_date DESC";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, usrId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reserve r = new Reserve();
                    r.setRsvId(rs.getInt("rsv_id"));
                    r.setUsrId(rs.getInt("usr_id"));

                    Timestamp ts = rs.getTimestamp("rsv_date");
                    if (ts != null) {
                        LocalDateTime dt = ts.toLocalDateTime();
                        r.setRsvLocalDateTime(dt);
                    }
                    r.setPerson(rs.getInt("person"));
                    r.setTableId(rs.getInt("table_id"));
                    try { r.setTableName(rs.getString("table_name")); } catch (Exception ignore) {}
                    r.setCourseId(rs.getInt("c_id"));
                    try { r.setCourseName(rs.getString("course_name")); } catch (Exception ignore) {}

                    Timestamp appTs = rs.getTimestamp("app_date");
                    r.setAppDate(appTs == null ? null : appTs.toString());
                    if (appTs != null) {
                        LocalDateTime app = appTs.toLocalDateTime();
                        r.setAppYy(app.getYear());
                        r.setAppMm(app.getMonthValue());
                        r.setAppDd(app.getDayOfMonth());
                        r.setAppHh(app.getHour());
                        r.setAppMi(app.getMinute());
                    }
                    list.add(r);
                }
            }
        } catch (SQLException | NamingException e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
        return list;
    }

    // ====== 単一予約取得 ======
    public Reserve getReserve(int rsvId) throws IdealException {
        Reserve r = null;
        final String sql =
            "SELECT r.rsv_id, r.app_date, r.usr_id, r.rsv_date, r.person, r.table_id, t.table_name, " +
            "       r.c_id, c.c_name AS course_name " +
            "  FROM reserve r " +
            "  LEFT JOIN table_loc t ON t.table_id = r.table_id " +
            "  LEFT JOIN course c ON c.c_id = r.c_id " +
            " WHERE r.rsv_id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, rsvId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    r = new Reserve();
                    r.setRsvId(rs.getInt("rsv_id"));
                    r.setUsrId(rs.getInt("usr_id"));
                    r.setPerson(rs.getInt("person"));
                    r.setTableId(rs.getInt("table_id"));
                    try { r.setTableName(rs.getString("table_name")); } catch (Exception ignore) {}
                    r.setCourseId(rs.getInt("c_id"));
                    try { r.setCourseName(rs.getString("course_name")); } catch (Exception ignore) {}

                    Timestamp rsvTs = rs.getTimestamp("rsv_date");
                    if (rsvTs != null) r.setRsvLocalDateTime(rsvTs.toLocalDateTime());

                    Timestamp appTs = rs.getTimestamp("app_date");
                    if (appTs != null) {
                        LocalDateTime app = appTs.toLocalDateTime();
                        r.setAppYy(app.getYear());
                        r.setAppMm(app.getMonthValue());
                        r.setAppDd(app.getDayOfMonth());
                        r.setAppHh(app.getHour());
                        r.setAppMi(app.getMinute());
                        r.setAppDate(app.toString());
                    }
                }
            }
        } catch (SQLException | NamingException e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
        return r;
    }

    // ====== コースの将来予約存在チェック（最小修正：現行スキーマに合わせる） ======
    public void reservCourseChk(int courseId) throws IdealException {
        final String sql =
            "SELECT COUNT(*) FROM reserve " +
            " WHERE c_id = ? AND rsv_date >= CURRENT_TIMESTAMP";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    // 用途不明なら例外種はお好みで
                    throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
                }
            }
        } catch (SQLException | NamingException e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }

    // ====== 空席検索（新規登録用） ======
    public TableLoc insertChk(String dateStr, int personNum) throws IdealException {
        if (personNum <= 0) return null;

        final String sql =
            "SELECT t.table_id, t.table_name, t.max_capacity " +
            "  FROM table_loc t " +
            " WHERE t.max_capacity >= ? " +
            "   AND NOT EXISTS ( " +
            "         SELECT 1 FROM reserve r " +
            "          WHERE r.table_id = t.table_id " +
            "            AND r.rsv_date = ? " +
            "   ) " +
            " ORDER BY t.max_capacity ASC, t.table_id ASC " +
            " LIMIT 1";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            Timestamp when = Timestamp.valueOf(LocalDateTime.parse(
                dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));

            ps.setInt(1, personNum);
            ps.setTimestamp(2, when);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TableLoc t = new TableLoc();
                    t.setTableId(rs.getInt("table_id"));
                    t.setTableName(rs.getString("table_name"));
                    t.setMaxCapacity(rs.getInt("max_capacity"));
                    return t;
                }
            }
        } catch (SQLException | NamingException e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
        return null;
    }

    // ====== 空席検索（更新用：自分の予約IDは除外） ======
    public TableLoc updateChk(int rsvId, String dateStr, int personNum) throws IdealException {
        if (personNum <= 0) return null;

        final String sql =
            "SELECT t.table_id, t.table_name, t.max_capacity " +
            "  FROM table_loc t " +
            " WHERE t.max_capacity >= ? " +
            "   AND NOT EXISTS ( " +
            "         SELECT 1 FROM reserve r " +
            "          WHERE r.table_id = t.table_id " +
            "            AND r.rsv_date = ? " +
            "            AND r.rsv_id <> ? " +
            "   ) " +
            " ORDER BY t.max_capacity ASC, t.table_id ASC " +
            " LIMIT 1";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            Timestamp when = Timestamp.valueOf(LocalDateTime.parse(
                dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));

            ps.setInt(1, personNum);
            ps.setTimestamp(2, when);
            ps.setInt(3, rsvId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TableLoc t = new TableLoc();
                    t.setTableId(rs.getInt("table_id"));
                    t.setTableName(rs.getString("table_name"));
                    t.setMaxCapacity(rs.getInt("max_capacity"));
                    return t;
                }
            }
        } catch (SQLException | NamingException e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
        return null;
    }

    // ====== 予約挿入 ======
 // Reserve.java
    public int insert(Reserve r) throws IdealException {
        final String sql =
            "INSERT INTO reserve (app_date, usr_id, rsv_date, person, table_id, c_id) "
            + "VALUES (CURRENT_TIMESTAMP, ?, ?, ?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, r.getUsrId());
            ps.setTimestamp(2, Timestamp.valueOf(r.getRsvLocalDateTime()));
            ps.setInt(3, r.getPerson());
            ps.setInt(4, r.getTableId());
            ps.setInt(5, r.getCourseId()); 

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int newId = keys.getInt(1);
                    r.setRsvId(newId);   // ついでにセット
                    return newId;
                }
            }
            throw new SQLException("generated key not returned");
        } catch (SQLException | NamingException e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }
    
    public ArrayList<Reserve> getAllReserveList() throws IdealException {
        ArrayList<Reserve> list = new ArrayList<>();

        final String sql =
    "SELECT " +
    "    r.rsv_id, " +
    "    r.usr_id, " +
    "    u.usr_name, " +
    "    r.rsv_date, " +
    "    r.app_date, " +
    "    r.person, " +
    "    r.table_id, " +
    "    t.table_name, " +
    "    r.c_id, " +
    "    c.c_name AS course_name " +
    "FROM " +
    "    reserve r " +
    "INNER JOIN " +
    "    user u ON u.usr_id = r.usr_id " +
    "LEFT JOIN " +
    "    course c ON c.c_id = r.c_id " +
    "LEFT JOIN " +
    "    table_loc t ON t.table_id = r.table_id " +
    "ORDER BY " +
    "    r.rsv_date DESC";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {          

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reserve r = new Reserve();
                    r.setRsvId(rs.getInt("rsv_id"));
                    r.setUsrId(rs.getInt("usr_id"));
                    r.setUsrName(rs.getString("usr_name"));

                    Timestamp ts = rs.getTimestamp("rsv_date");
                    if (ts != null) {
                        LocalDateTime dt = ts.toLocalDateTime();
                        r.setRsvLocalDateTime(dt);
                    }
                    r.setPerson(rs.getInt("person"));
                    r.setTableId(rs.getInt("table_id"));
                    try { r.setTableName(rs.getString("table_name")); } catch (Exception ignore) {}
                    r.setCourseId(rs.getInt("c_id"));
                    try { r.setCourseName(rs.getString("course_name")); } catch (Exception ignore) {}

                    Timestamp appTs = rs.getTimestamp("app_date");
                    r.setAppDate(appTs == null ? null : appTs.toString());
                    if (appTs != null) {
                        LocalDateTime app = appTs.toLocalDateTime();
                        r.setAppYy(app.getYear());
                        r.setAppMm(app.getMonthValue());
                        r.setAppDd(app.getDayOfMonth());
                        r.setAppHh(app.getHour());
                        r.setAppMi(app.getMinute());
                    }
                    list.add(r);
                }
            }
        } catch (SQLException | NamingException e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
        return list;
    }
    
    public ArrayList<Reserve> getDayReserveList(String day) throws IdealException {
        ArrayList<Reserve> list = new ArrayList<>();

        final String sql =
    "SELECT " +
    "    r.rsv_id, " +
    "    r.usr_id, " +
    "    u.usr_name, " +
    "    r.rsv_date, " +
    "    r.app_date, " +
    "    r.person, " +
    "    r.table_id, " +
    "    t.table_name, " +
    "    r.c_id, " +
    "    c.c_name AS course_name " +
    "FROM " +
    "    reserve r " +
    "INNER JOIN " +
    "    user u ON u.usr_id = r.usr_id " +
    "LEFT JOIN " +
    "    course c ON c.c_id = r.c_id " +
    "LEFT JOIN " +
    "    table_loc t ON t.table_id = r.table_id " +
    "WHERE DATE(rsv_date) = ? ORDER BY " +
    "    r.rsv_date DESC";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) { 
        	ps.setDate(1, java.sql.Date.valueOf(day));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reserve r = new Reserve();
                    r.setRsvId(rs.getInt("rsv_id"));
                    r.setUsrId(rs.getInt("usr_id"));
                    r.setUsrName(rs.getString("usr_name"));

                    Timestamp ts = rs.getTimestamp("rsv_date");
                    if (ts != null) {
                        LocalDateTime dt = ts.toLocalDateTime();
                        r.setRsvLocalDateTime(dt);
                    }
                    r.setPerson(rs.getInt("person"));
                    r.setTableId(rs.getInt("table_id"));
                    try { r.setTableName(rs.getString("table_name")); } catch (Exception ignore) {}
                    r.setCourseId(rs.getInt("c_id"));
                    try { r.setCourseName(rs.getString("course_name")); } catch (Exception ignore) {}

                    Timestamp appTs = rs.getTimestamp("app_date");
                    r.setAppDate(appTs == null ? null : appTs.toString());
                    if (appTs != null) {
                        LocalDateTime app = appTs.toLocalDateTime();
                        r.setAppYy(app.getYear());
                        r.setAppMm(app.getMonthValue());
                        r.setAppDd(app.getDayOfMonth());
                        r.setAppHh(app.getHour());
                        r.setAppMi(app.getMinute());
                    }
                    list.add(r);
                }
            }
        } catch (SQLException | NamingException e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
        return list;
    }


    // ====== 予約更新（現行スキーマに合わせて最小修正） ======
    public Reserve update(Reserve r) throws IdealException {
        final String sql =
            "UPDATE reserve SET usr_id=?, rsv_date=?, person=?, table_id=?, c_id=? " +
            " WHERE rsv_id=?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, r.getUsrId());
            ps.setTimestamp(2, Timestamp.valueOf(r.getRsvLocalDateTime()));
            ps.setInt(3, r.getPerson());
            ps.setInt(4, r.getTableId());
            ps.setInt(5, r.getCourseId()); // 必要なら 100 固定でも可
            ps.setInt(6, r.getRsvId());

            ps.executeUpdate();
        } catch (SQLException | NamingException e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
        return getReserve(r.getRsvId());
    }

    public void delete(Reserve r) throws IdealException {
        final String sql = "DELETE FROM reserve WHERE rsv_id = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getRsvId());
            ps.executeUpdate();
        } catch (SQLException | NamingException e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }

    // 文字列日時 → Timestamp（"yyyy-MM-dd HH:mm"）
    private static Timestamp toTimestamp(String dateStr) {
        LocalDateTime ldt = LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        return Timestamp.valueOf(ldt);
    }
}
