package controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import model.Course;
import model.IdealException;
import model.Reserve;
import model.TableLoc;

@WebServlet("/ReserveUpdateSvl")
public class ReserveUpdateSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ログインチェック
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userInfo") == null) {
            response.sendRedirect(request.getContextPath() + "/userLogin.jsp");
            return;
        }

        // rsvId（reserveId も互換でOK）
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
            request.setAttribute("courseList", Course.findOrderable());
            request.getRequestDispatcher("/reserveUpdate.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("errors", java.util.Arrays.asList("予約情報の取得に失敗しました。"));
            request.getRequestDispatcher("/reserveUpdate.jsp").forward(request, response);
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
        int usrId = ((model.User) session.getAttribute("userInfo")).getUsrId();

        ArrayList<String> errors = new ArrayList<String>();

        // 入力
        String rsvIdStr    = request.getParameter("rsvId");
        if (isBlank(rsvIdStr)) rsvIdStr = request.getParameter("reserveId"); // 互換
        String courseIdStr = request.getParameter("courseId");
        String yStr = request.getParameter("rsvYy");
        String mStr = request.getParameter("rsvMm");
        String dStr = request.getParameter("rsvDd");
        String hStr = request.getParameter("rsvHh");
        String iStr = request.getParameter("rsvMi");
        String personStr = request.getParameter("person");

        if (isBlank(rsvIdStr))  errors.add("予約番号が取得できません。");
        if (isBlank(courseIdStr)) errors.add("コースを選択してください。");
        if (isBlank(yStr) || isBlank(mStr) || isBlank(dStr) || isBlank(hStr) || isBlank(iStr)) {
            errors.add("予約日時を正しく選択してください。");
        }
        if (isBlank(personStr)) errors.add("人数を選択してください。");

        int rsvId=0, courseId=0, yy=0, mm=0, dd=0, hh=0, mi=0, person=0;
        try {
            if (errors.isEmpty()) {
                rsvId   = Integer.parseInt(rsvIdStr.trim());
                courseId= Integer.parseInt(courseIdStr.trim());
                yy = Integer.parseInt(yStr.trim());
                mm = Integer.parseInt(mStr.trim());
                dd = Integer.parseInt(dStr.trim());
                hh = Integer.parseInt(hStr.trim());
                mi = Integer.parseInt(iStr.trim());
                person = Integer.parseInt(personStr.trim());
            }
        } catch (NumberFormatException e) {
            errors.add("入力値の形式が不正です。");
        }

        String dateStr = String.format("%04d-%02d-%02d %02d:%02d", yy, mm, dd, hh, mi);

        // エラーあれば戻す
        if (!errors.isEmpty()) {
            try { request.setAttribute("courseList", Course.findOrderable()); } catch (Exception ignore) {}
            Reserve r = new Reserve();
            r.setRsvId(rsvId); r.setUsrId(usrId);
            r.setCourseId(courseId); r.setPerson(person);
            r.setRsvLocalDateTime(LocalDateTime.of(yy, mm, dd, hh, mi));
            request.setAttribute("reserve", r);
            request.setAttribute("errors", errors);
            request.getRequestDispatcher("/reserveUpdate.jsp").forward(request, response);
            return;
        }

        try {
            Reserve dao = new Reserve();

            // 空席確認
            LocalDateTime rsvDateTime = LocalDateTime.of(yy, mm, dd, hh, mi);
            TableLoc available = TableLoc.findAvailable(rsvDateTime, person);
            if (available == null) {
                errors.add("指定日時に空席がありません。日時または人数を変更してください。");
                try { request.setAttribute("courseList", Course.findOrderable()); } catch (Exception ignore) {}
                Reserve r = new Reserve();
                r.setRsvId(rsvId); r.setUsrId(usrId);
                r.setCourseId(courseId); r.setPerson(person);
                r.setRsvLocalDateTime(rsvDateTime);
                request.setAttribute("reserve", r);
                request.setAttribute("errors", errors);
                request.getRequestDispatcher("/reserveUpdate.jsp").forward(request, response);
                return;
            }

            // 更新
            dao.setRsvId(rsvId);
            dao.setUsrId(usrId);
            dao.setCourseId(courseId);
            dao.setPerson(person);
            dao.setTableId(available.getTableId());
            dao.setRsvLocalDateTime(rsvDateTime);
            dao.update(dao);

            // 完了 → 一覧へ（PRG）
            response.sendRedirect(request.getContextPath() + "/ReserveListSvl");

        } catch (IdealException e) {
            errors.add("更新に失敗しました。時間をおいて再度お試しください。");
            try { request.setAttribute("courseList", Course.findOrderable()); } catch (Exception ignore) {}
            request.setAttribute("errors", errors);
            request.getRequestDispatcher("/reserveUpdate.jsp").forward(request, response);
        }
    }
}
