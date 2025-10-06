package controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import model.Course;
import model.IdealException;
import model.Reserve;
import model.TableLoc;

@WebServlet("/ReserveOperetionSvl")
public class ReserveOperetionSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("courseList", Course.findOrderable());
        } catch (Exception e) {
            req.setAttribute("errors", java.util.Arrays.asList("コース一覧の取得に失敗しました。"));
        }
        req.getRequestDispatcher("/reserveInsert.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String op = request.getParameter("op");
        if (!"insert".equals(op)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unsupported operation");
            return;
        }

        ArrayList<String> errors = new ArrayList<>();

        // パラメータ
        String usrIdStr    = request.getParameter("usrId");
        String courseIdStr = request.getParameter("courseId");
        String yStr = request.getParameter("rsvYy");
        String mStr = request.getParameter("rsvMm");
        String dStr = request.getParameter("rsvDd");
        String hStr = request.getParameter("rsvHh");
        String iStr = request.getParameter("rsvMi");
        String personStr = request.getParameter("person");

        // 入力チェック
        if (isBlank(usrIdStr))    errors.add("ユーザーIDが取得できません。");
        if (isBlank(courseIdStr)) errors.add("コースを選択してください。");
        if (isBlank(yStr) || isBlank(mStr) || isBlank(dStr) || isBlank(hStr) || isBlank(iStr)) {
            errors.add("予約日時を正しく選択してください。");
        }
        if (isBlank(personStr))   errors.add("人数を選択してください。");

        int usrId = 0, courseId = 0, yy = 0, mm = 0, dd = 0, hh = 0, mi = 0, person = 0;
        try {
            if (errors.isEmpty()) {
                usrId    = Integer.parseInt(usrIdStr.trim());
                courseId = Integer.parseInt(courseIdStr.trim());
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

        if (!errors.isEmpty()) {
            try {
                request.setAttribute("courseList", Course.findOrderable());
            }
            catch (Exception e) { errors.add("コース一覧の取得に失敗しました。"); }
            request.setAttribute("errors", errors);
            request.getRequestDispatcher("/reserveInsert.jsp").forward(request, response);
            return;
        }

        try {
            Reserve reserve = new Reserve();

            // 空席確認（Reserve.java に合わせ TableLoc.findAvailable を使用）
            LocalDateTime ldt = LocalDateTime.of(yy, mm, dd, hh, mi);
            TableLoc available = TableLoc.findAvailable(ldt, person);
            if (available == null) {
                errors.add("指定の日時に空席がありません。日時または人数を変更してください。");
                try {
                    request.setAttribute("courseList", Course.findOrderable());
                }
                catch (Exception e) { errors.add("コース一覧の取得に失敗しました。"); }
                request.setAttribute("errors", errors);
                request.getRequestDispatcher("/reserveInsert.jsp").forward(request, response);
                return;
            }

            // 予約エンティティ
            reserve.setUsrId(usrId);
            reserve.setCourseId(courseId);
            reserve.setPerson(person);
            reserve.setTableId(available.getTableId());
            reserve.setTableName(available.getTableName());
            // ★ 予約日時は LocalDateTime で設定
            reserve.setRsvLocalDateTime(ldt);

            // 登録（Reserve.insert は「新規 rsv_id を返す int 版」を想定）
            int newId = reserve.insert(reserve);

            // 確認用に取り直す（JOINが必要なら getReserve 内で対応）
            Reserve saved = new Reserve().getReserve(newId);
            try {
                HttpSession sess = request.getSession(false);
                if (sess != null) {
                    Object ui = sess.getAttribute("userInfo");
                    if (ui instanceof model.User) {
                        saved.setUsrName(((model.User) ui).getUsrName());
                    }
                }
            } catch (Exception ignore) {}

            // 画面へ
            request.setAttribute("reserve", saved);
            request.setAttribute("tableLoc", available);
            request.setAttribute(
                "rsvDateTime",
                LocalDateTime.of(yy, mm, dd, hh, mi).format(DateTimeFormatter.ofPattern("yyyy年M月d日 HH時mm分"))
            );

            request.getRequestDispatcher("/reserveCompletion.jsp").forward(request, response);

        } catch (IdealException ex) {
            errors.add("システムエラーが発生しました。時間をおいて再度お試しください。");
            try {
                request.setAttribute("courseList", Course.findOrderable());
            }
            catch (Exception e) { errors.add("コース一覧の取得に失敗しました。"); }
            request.setAttribute("errors", errors);
            request.getRequestDispatcher("/reserveInsert.jsp").forward(request, response);
        }
    }
}
