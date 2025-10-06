package controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/controller/UserLogoffSvl")
public class UserLogoffSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 既存セッションのみ取得し、あれば破棄
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // POST再送・リロード誤動作を避けるためリダイレクト
        response.sendRedirect(request.getContextPath() + "/home.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // POSTでも同じ処理
        doGet(request, response);
    }
}
