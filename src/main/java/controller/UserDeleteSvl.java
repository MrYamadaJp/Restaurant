package controller;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import model.IdealException;
import model.User;

@WebServlet("/controller/UserDeleteSvl")
public class UserDeleteSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public UserDeleteSvl() { super(); }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        this.doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User userInfo = (session != null) ? (User) session.getAttribute("userInfo") : null;

        if (userInfo == null) {
            // 未ログインはHOMEへ
            response.sendRedirect(request.getContextPath() + "/home.jsp");
            return;
        }

        // 必要なら最新情報を取得してから画面へ
        try {
            // User fresh = User.getUser(userInfo.getUsrId()); // DB最新にしたい場合は有効化
            // request.setAttribute("user", fresh);
            request.setAttribute("user", userInfo);
        } catch (Exception e) {
            request.setAttribute("msg", IdealException.getMsg(IdealException.ERR_NO_DB_EXCEPTION));
        }

        RequestDispatcher rd = request.getRequestDispatcher("/userDelete.jsp");
        rd.forward(request, response);
    }
}
