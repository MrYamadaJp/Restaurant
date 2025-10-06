package controller;

import java.io.IOException;
import java.util.ArrayList;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import model.IdealException;
import model.User;
import model.Reserve;

@WebServlet("/controller/UserOperationSvl")
public class UserOperationSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public static final int INSERT = 11;
    public static final int UPDATE = 12;
    public static final int DELETE = 13;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        RequestDispatcher rd;
        HttpSession session = request.getSession(false);
        User userInfo = (session != null) ? (User) session.getAttribute("userInfo") : null;

        String url;
        int mode;
        try {
            mode = Integer.parseInt(request.getParameter("mode"));
        } catch (Exception e) {
            request.setAttribute("msg", "不正な操作モードです。");
            request.getRequestDispatcher("/home.jsp").forward(request, response);
            return;
        }

        if (mode != INSERT && userInfo == null) {
            request.setAttribute("msg", "ログインが必要です。");
            request.getRequestDispatcher("/home.jsp").forward(request, response);
            return;
        }

        switch (mode) {
            case INSERT: {
                User user = new User();
                user.setUsrName(request.getParameter("usrName"));
                user.setPassword(request.getParameter("password"));
                user.setAddress(request.getParameter("address"));
                user.setPhone(request.getParameter("phone"));
                user.setMail(request.getParameter("mail"));
                user.setExp(request.getParameter("exp"));
                try {
                    User.insert(user);
                    if (session == null) session = request.getSession(true);
                    session.setAttribute("userInfo", user);
                    url = "/userInsertCompletion.jsp";
                } catch (IdealException e) {
                    request.setAttribute("msg", IdealException.getMsg(IdealException.ERR_NO_DB_EXCEPTION));
                    url = "/userInsert.jsp";
                }
                break;
            }

            case UPDATE: {
                int usrId;
                try {
                    usrId = Integer.parseInt(request.getParameter("usrId"));
                } catch (Exception e) {
                    request.setAttribute("msg", "IDが不正です。");
                    request.getRequestDispatcher("/userUpdate.jsp").forward(request, response);
                    return;
                }
                User user = new User();
                user.setUsrId(usrId);
                user.setUsrName(request.getParameter("usrName"));
                user.setPassword(request.getParameter("password"));
                user.setAddress(request.getParameter("address"));
                user.setPhone(request.getParameter("phone"));
                user.setMail(request.getParameter("mail"));
                user.setExp(request.getParameter("exp"));
                try {
                    User.update(user);
                    User refreshed = User.getUser(usrId);
                    if (session == null) session = request.getSession(true);
                    session.setAttribute("userInfo", refreshed);
                    url = "/userIndex.jsp";
                } catch (IdealException e) {
                    request.setAttribute("msg", IdealException.getMsg(IdealException.ERR_NO_DB_EXCEPTION));
                    request.setAttribute("user", user);
                    url = "/userUpdate.jsp";
                }
                break;
            }

            case DELETE: {
                int usrId;
                try {
                    usrId = Integer.parseInt(request.getParameter("usrId"));
                } catch (Exception e) {
                    request.setAttribute("msg", "IDが不正です。");
                    request.getRequestDispatcher("/userIndex.jsp").forward(request, response);
                    return;
                }
                User user = new User();
                user.setUsrId(usrId);
                try {
                    // 予約が残っている場合は先に取消を促す
                    ArrayList<Reserve> list = new Reserve().getReserveList(usrId);
                    if (list != null && !list.isEmpty()) {
                        request.setAttribute("msg", "予約が残っているため、アカウントを削除できません。先に予約の取消を行ってください。");
                        url = "/controller/UserDeleteSvl";
                        break;
                    }
                    User.delete(user);
                    if (session != null) session.invalidate();
                    url = "/home.jsp";
                } catch (IdealException e) {
                    request.setAttribute("msg", IdealException.getMsg(IdealException.ERR_NO_DB_EXCEPTION));
                    url = "/controller/UserDeleteSvl";
                }
                break;
            }

            default:
                request.setAttribute("msg", "不正な操作モードです。");
                url = "/home.jsp";
                break;
        }

        rd = request.getRequestDispatcher(url);
        rd.forward(request, response);
    }
}
