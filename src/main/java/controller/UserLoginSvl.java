package controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import model.User;

@WebServlet("/controller/UserLoginSvl")
public class UserLoginSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // 接続設定（環境に合わせて調整してください）
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/restaurant?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Tokyo";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");

        String forwardURL = "/userLogin.jsp";

        String usrNameParam = request.getParameter("usrName");
        String password = request.getParameter("password");

        // 入力チェック（空欄）
        if (usrNameParam == null || usrNameParam.trim().isEmpty() ||
            password == null || password.isEmpty()) {
            request.setAttribute("error", "ユーザー名とパスワードを入力してください。");
            request.getRequestDispatcher(forwardURL).forward(request, response);
            return;
        }

        try {
            // 先にドライバを明示ロード
            Class.forName("com.mysql.cj.jdbc.Driver");

            // その後に接続を取得
            try (Connection con = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASSWORD);
                 PreparedStatement ps = con.prepareStatement(
                         "SELECT usr_id, usr_name, password, address, phone, mail, exp " +
                         "  FROM user " +
                         " WHERE usr_name = ? AND password = ?")) {

                ps.setString(1, usrNameParam);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int usrId      = rs.getInt("usr_id");
                        String usrName = rs.getString("usr_name");
                        String address = rs.getString("address");
                        String phone   = rs.getString("phone");
                        String mail    = rs.getString("mail");
                        String exp     = rs.getString("exp");

                        User userInfo = new User();
                        userInfo.setUsrId(usrId);
                        userInfo.setUsrName(usrName);
                        userInfo.setPassword(password);
                        userInfo.setAddress(address);
                        userInfo.setPhone(phone);
                        userInfo.setMail(mail);
                        userInfo.setExp(exp);

                        HttpSession session = request.getSession(true);
                        session.setAttribute("userInfo", userInfo);

                        forwardURL = "/userIndex.jsp";  // 成功時
                    } else {
                        // 認証失敗
                        request.setAttribute("error", "IDまたはパスワードが違います。");
                    }
                }
            }
        } catch (ClassNotFoundException e) {
            request.setAttribute("error", "JDBCドライバのロードに失敗しました。");
        } catch (SQLException e) {
            request.setAttribute("error", "データベースエラーが発生しました。");
        } catch (Exception e) {
            request.setAttribute("error", "システムエラーが発生しました。");
        }

        request.getRequestDispatcher(forwardURL).forward(request, response);
    }
}

