package controller;

import java.io.IOException;
import java.util.ArrayList;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import model.IdealException;
import model.Reserve;
import model.User;

@WebServlet("/ReserveListSvl")
public class ReserveListSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ログインチェック
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userInfo") == null) {
            response.sendRedirect(request.getContextPath() + "/userLogin.jsp");
            return;
        }

        User userInfo = (User) session.getAttribute("userInfo");

        // 予約一覧を取得
        try {
            ArrayList<Reserve> reserveList = new Reserve().getReserveList(userInfo.getUsrId());
            request.setAttribute("reserveList", reserveList);
        } catch (IdealException e) {
            request.setAttribute("listError", "予約一覧の取得に失敗しました。時間をおいて再度お試しください。");
            // JSP 側での判定を安定させるため、空リストを渡す
            request.setAttribute("reserveList", new ArrayList<Reserve>());
        }

        // 一覧JSPへ（コンテキスト相対）
        request.getRequestDispatcher("/reserveList.jsp").forward(request, response);
    }
}
