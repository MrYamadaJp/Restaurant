package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * コース構成（coursectl）用の補助モデル。
 */
public class CourseCtl {

    // フィールド
    private int cId; // コースID
    private int mId; // メニューID

    // DataSource（JNDI）
    private static DataSource ds;
    private static DataSource getDataSource() throws NamingException {
        if (ds == null) {
            InitialContext ic = new InitialContext();
            ds = (DataSource) ic.lookup("java:comp/env/mariadb");
        }
        return ds;
    }

    // Getter / Setter
    public int getCId() { return cId; }
    public void setCId(int cId) { this.cId = cId; }
    public int getMId() { return mId; }
    public void setMId(int mId) { this.mId = mId; }

    /**
     * 指定メニューIDがコース構成（coursectl）に含まれているかをチェックする。
     * 含まれている場合、メニュー削除不可の業務例外を投げる。
     *
     * @param mId メニューID
     * @throws IdealException 業務エラー／DBエラー
     */
    public void courseMenuChk(int mId) throws IdealException {
        final String sql = "SELECT COUNT(*) FROM coursectl WHERE m_id = ?";
        try (Connection con = getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, mId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    // コースに登録されているメニューなので削除できません
                    throw new IdealException(IdealException.ERR_NO_NOT_MENU_DELETE);
                }
            }
        } catch (SQLException | NamingException e) {
            e.printStackTrace();
            throw new IdealException(IdealException.ERR_NO_DB_EXCEPTION);
        }
    }
}

