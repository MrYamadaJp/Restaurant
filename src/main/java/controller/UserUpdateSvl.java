package controller;

import java.io.IOException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import model.IdealException;
import model.User;

@WebServlet("/controller/UserUpdateSvl")
public class UserUpdateSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public UserUpdateSvl() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        this.doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 既存セッションのみ取得（未ログインは弾く）
        HttpSession session = request.getSession(false);
        if (session == null) {
            // コンテキストルート付きでホームへ
            response.sendRedirect(request.getContextPath() + "/home.jsp");
            return;
        }

        User userInfo = (User) session.getAttribute("userInfo");
        if (userInfo == null) {
            response.sendRedirect(request.getContextPath() + "/home.jsp");
            return;
        }

        String url;
        try {
            // 最新のユーザー情報を取得（DBに合わせて実装済み想定）
            User refreshed = User.getUser(userInfo.getUsrId());

            // セッションのキーネームを "userInfo" に統一
            session.setAttribute("userInfo", refreshed);

            // 画面で使いやすいよう request にも載せる
            request.setAttribute("user", refreshed);

            url = "/userUpdate.jsp";
        } catch (IdealException e) {
            // エラーコードに応じた文言（共通ユーティリティ想定）
            request.setAttribute("msg", IdealException.getMsg(e.errCd));
            url = "/userIndex.jsp";
        }

        RequestDispatcher rd = request.getRequestDispatcher(url);
        rd.forward(request, response);
    }
}
