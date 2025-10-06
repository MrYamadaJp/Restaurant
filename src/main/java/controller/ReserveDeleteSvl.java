package controller;

import java.io.IOException;
import java.util.Arrays;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import model.IdealException;
import model.Reserve;

@WebServlet("/ReserveDeleteSvl")
public class ReserveDeleteSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ログイン必須
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userInfo") == null) {
            response.sendRedirect(request.getContextPath() + "/userLogin.jsp");
            return;
        }

        // rsvId（reserveId 互換）
        String idStr = request.getParameter("rsvId");
        if (isBlank(idStr)) idStr = request.getParameter("reserveId");
        if (isBlank(idStr)) {
            response.sendRedirect(request.getContextPath() + "/ReserveListSvl");
            return;
        }

        try {
            int rsvId = Integer.parseInt(idStr);
            Reserve r = new Reserve().getReserve(rsvId);
            if (r == null) {
                response.sendRedirect(request.getContextPath() + "/ReserveListSvl");
                return;
            }
            request.setAttribute("reserve", r);
            request.getRequestDispatcher("/reserveDelete.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/ReserveListSvl");
        } catch (Exception e) {
            request.setAttribute("listError", "予約情報の取得に失敗しました。");
            request.getRequestDispatcher("/ReserveListSvl").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userInfo") == null) {
            response.sendRedirect(request.getContextPath() + "/userLogin.jsp");
            return;
        }

        String action = request.getParameter("action");
        // キャンセルなら一覧へ
        if ("cancel".equals(action)) {
            response.sendRedirect(request.getContextPath() + "/ReserveListSvl");
            return;
        }

        String idStr = request.getParameter("rsvId");
        if (isBlank(idStr)) idStr = request.getParameter("reserveId");
        if (isBlank(idStr)) {
            request.setAttribute("listError", "予約番号が取得できません。");
            request.getRequestDispatcher("/ReserveListSvl").forward(request, response);
            return;
        }

        try {
            int rsvId = Integer.parseInt(idStr);
            Reserve r = new Reserve();
            r.setRsvId(rsvId);
            r.delete(r);
            response.sendRedirect(request.getContextPath() + "/ReserveListSvl");
        } catch (NumberFormatException e) {
            request.setAttribute("listError", "予約番号の形式が不正です。");
            request.getRequestDispatcher("/ReserveListSvl").forward(request, response);
        } catch (IdealException e) {
            request.setAttribute("listError", "予約の取り消しに失敗しました。");
            request.getRequestDispatcher("/ReserveListSvl").forward(request, response);
        }
    }
}
