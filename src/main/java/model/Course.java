package model;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import javax.naming.InitialContext;
import javax.sql.DataSource;

public class Course implements Serializable {

    private int courseId;
    private String courseName;
    private String detail;
    private int orderFlg;
    private int price;
    private int typeId;
    private String typeName;
    private int menuId;
    private String menuName;
    public static final int[] COURSE_MENU_TYPE_ID = {200, 210, 220, 200, 310, 400};

    // Getter
    public int getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public String getDetail() { return detail; }
    public int getOrderFlg() { return orderFlg; }
    public int getPrice() { return price; }
    public int getTypeId() { return typeId; }
    public String getTypeName() { return typeName; }
    public int getMenuId() { return menuId; }
    public String getMenuName() { return menuName; }
    public static int[] getCourseMenuTypeId() { return COURSE_MENU_TYPE_ID; }

    // Setter
    public void setCourseId(int courseId) { this.courseId = courseId; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public void setDetail(String detail) { this.detail = detail; }
    public void setOrderFlg(int orderFlg) { this.orderFlg = orderFlg; }
    public void setPrice(int price) { this.price = price; }
    public void setTypeId(int typeId) { this.typeId = typeId; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    public void setMenuId(int menuId) { this.menuId = menuId; }
    public void setMenuName(String menuName) { this.menuName = menuName; }

    // コース取得（1件）
    public static Course getCourse(int c_Id) throws IdealException {
        try {
            InitialContext ic = new InitialContext();
            DataSource ds = (DataSource) ic.lookup("java:comp/env/mariadb");
            try (Connection conn = ds.getConnection()) {
                String sql = "SELECT * FROM course WHERE c_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, c_Id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            Course course = new Course();
                            course.setCourseId(rs.getInt("c_id"));
                            course.setCourseName(rs.getString("c_name"));
                            course.setDetail(rs.getString("detail"));
                            course.setOrderFlg(rs.getInt("orderFlg"));
                            course.setPrice(rs.getInt("price"));
                            course.setTypeId(rs.getInt("t_id"));
                            return course;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
        return new Course();
    }

    // コース構成取得（指定コースIDの構成メニュー一覧）
    public static ArrayList<Course> getOneCourse(int c_Id) throws IdealException {
        ArrayList<Course> courseList = new ArrayList<>();
        try {
            InitialContext ic = new InitialContext();
            DataSource ds = (DataSource) ic.lookup("java:comp/env/mariadb");
            try (Connection conn = ds.getConnection()) {
                String sql = "SELECT c_id,c_name,menu.t_id,m_id,m_name "
                           + "FROM course JOIN coursectl USING(c_id) JOIN menu USING(m_id) WHERE c_id=?;";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, c_Id);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        Course course = new Course();
                        course.setCourseId(rs.getInt("c_id"));
                        course.setCourseName(rs.getString("c_name"));
                        course.setTypeId(rs.getInt("t_id"));
                        course.setMenuId(rs.getInt("m_id"));
                        course.setMenuName(rs.getString("m_name"));
                        courseList.add(course);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
        return courseList;
    }

    // 注文可能なコース一覧を取得（orderFlg=1）
    public static ArrayList<Course> findOrderable() throws IdealException {
        ArrayList<Course> list = new ArrayList<>();
        try {
            InitialContext ic = new InitialContext();
            DataSource ds = (DataSource) ic.lookup("java:comp/env/mariadb");
            try (Connection con = ds.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                    "SELECT c_id, c_name, detail, orderFlg, price, t_id FROM course WHERE orderFlg=1 ORDER BY t_id, c_id"
                 )) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Course c = new Course();
                        c.setCourseId(rs.getInt("c_id"));
                        c.setCourseName(rs.getString("c_name"));
                        c.setDetail(rs.getString("detail"));
                        c.setOrderFlg(rs.getInt("orderFlg"));
                        c.setPrice(rs.getInt("price"));
                        c.setTypeId(rs.getInt("t_id"));
                        list.add(c);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
        return list;
    }

    // コース登録・削除
    public static void updateCourse(Course c, int mode, ArrayList<Course> coursectl) throws IdealException {
        try {
            InitialContext ic = new InitialContext();
            DataSource ds = (DataSource) ic.lookup("java:comp/env/mariadb");
            try (Connection con = ds.getConnection()) {
                con.setAutoCommit(false);
                try {
                    String sql;
                    int cnt;
                    switch (mode) {
                        case 21: // 追加
                            int c_id = 0;
                            sql = "INSERT INTO course(c_name,detail,orderFlg,price,t_id) VALUES(?,?,?,?,?);";
                            try (PreparedStatement pst = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                                pst.setString(1, c.getCourseName());
                                pst.setString(2, c.getDetail());
                                pst.setInt(3, c.getOrderFlg());
                                pst.setInt(4, c.getPrice());
                                pst.setInt(5, c.getTypeId());
                                cnt = pst.executeUpdate();
                                if (cnt == 0) throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
                                try (ResultSet rs = pst.getGeneratedKeys()) {
                                    if (rs.next()) c_id = rs.getInt(1);
                                }
                            }
                            sql = "INSERT INTO coursectl(c_id,m_id) VALUES(?,?);";
                            try (PreparedStatement pst = con.prepareStatement(sql)) {
                                for (Course ct : coursectl) {
                                    pst.setInt(1, c_id);
                                    pst.setInt(2, ct.getMenuId());
                                    cnt = pst.executeUpdate();
                                    if (cnt == 0) throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
                                }
                            }
                            con.commit();
                            break;
                        case 23: // 削除
                            sql = "DELETE FROM coursectl WHERE c_id = ?;";
                            try (PreparedStatement pst = con.prepareStatement(sql)) {
                                pst.setInt(1, c.getCourseId());
                                cnt = pst.executeUpdate();
                                if (cnt == 0) throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
                            }
                            sql = "DELETE FROM course WHERE c_id = ?;";
                            try (PreparedStatement pst = con.prepareStatement(sql)) {
                                pst.setInt(1, c.getCourseId());
                                cnt = pst.executeUpdate();
                                if (cnt == 0) throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
                            }
                            con.commit();
                            break;
                    }
                } catch (Exception e) {
                    con.rollback();
                    e.printStackTrace();
                    throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }

    // コース更新（構成更新含む）
    public static void onlyUpdateCourse(Course c, ArrayList<Course> after, ArrayList<Course> before) throws IdealException {
        try {
            InitialContext ic = new InitialContext();
            DataSource ds = (DataSource) ic.lookup("java:comp/env/mariadb");
            try (Connection con = ds.getConnection()) {
                con.setAutoCommit(false);
                int cnt;
                String sql = "UPDATE course SET c_name=?, detail=?, orderFlg=?, price=?, t_id=? WHERE c_id=?;";
                try (PreparedStatement pst = con.prepareStatement(sql)) {
                    pst.setString(1, c.getCourseName());
                    pst.setString(2, c.getDetail());
                    pst.setInt(3, c.getOrderFlg());
                    pst.setInt(4, c.getPrice());
                    pst.setInt(5, c.getTypeId());
                    pst.setInt(6, c.getCourseId());
                    cnt = pst.executeUpdate();
                    if (cnt == 0) throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
                }
                sql = "UPDATE coursectl SET m_id=? WHERE m_id=?;";
                try (PreparedStatement pst = con.prepareStatement(sql)) {
                    for (int i = 0; i < after.size(); i++) {
                        Course afterCourse = after.get(i);
                        Course beforeCourse = before.get(i);
                        pst.setInt(1, afterCourse.getMenuId());
                        pst.setInt(2, beforeCourse.getMenuId());
                        cnt = pst.executeUpdate();
                        if (cnt == 0) throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
                    }
                }
                con.commit();
            } catch (Exception e) {
                e.printStackTrace();
                throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
            }
        } catch (Exception e) {
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }
}
