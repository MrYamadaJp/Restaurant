package controller;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import model.Reserve;
import model.Course;

@WebServlet("/ReserveInsertSvl")
public class ReserveInsertSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        doPost(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");

        // ログインチェック
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userInfo") == null) {
            response.sendRedirect(request.getContextPath() + "/userLogin.jsp");
            return;
        }
        int usrId = ((model.User) session.getAttribute("userInfo")).getUsrId();

        try {
            // 入力保持（初期表示では0/空が入る）
            int rsvYy = getIntParameter(request, "rsvYy");
            int rsvMm = getIntParameter(request, "rsvMm");
            int rsvDd = getIntParameter(request, "rsvDd");
            int rsvHh = getIntParameter(request, "rsvHh");
            int rsvMi = getIntParameter(request, "rsvMi");
            int person = getIntParameter(request, "person");
            int courseId = getIntParameter(request, "courseId");

            Reserve reserve = new Reserve();
            // Reserve.java に合わせ、日時は LocalDateTime を使用
            if (rsvYy > 0 && rsvMm > 0 && rsvDd > 0) {
                int hh = (rsvHh > 0 ? rsvHh : 0);
                int mi = (rsvMi > 0 ? rsvMi : 0);
                reserve.setRsvLocalDateTime(java.time.LocalDateTime.of(rsvYy, rsvMm, rsvDd, hh, mi));
            }
            reserve.setPerson(person);
            reserve.setCourseId(courseId);
            reserve.setUsrId(usrId);
            request.setAttribute("reserve", reserve);

            // コース一覧（注文可能なもの）をそのまま表示
            List<Course> courseList = Course.findOrderable();
            request.setAttribute("courseList", courseList);

            request.getRequestDispatcher("/reserveInsert.jsp").forward(request, response);
            return;
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("msg", "システムエラーが発生しました。");
            request.getRequestDispatcher("/home.jsp").forward(request, response);
            return;
        }
    }

    private int getIntParameter(HttpServletRequest request, String name) {
        String v = request.getParameter(name);
        if (v == null || v.isEmpty()) return 0;
        try { return Integer.parseInt(v); } catch (NumberFormatException e) { return 0; }
    }
}

