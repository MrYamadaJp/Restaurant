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

import model.Course;
import model.IdealException;
import model.Menu;

@WebServlet("/MenuDeleteSvl")
public class MenuDeleteSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;   

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminInfo") == null) {
            response.sendRedirect("home.jsp");
            return;
        }

        request.setCharacterEncoding("UTF-8");

        String mode = request.getParameter("mode"); // 追加: 削除モード判定用

        int typeId;
        int menuId;

        try {
            typeId = Integer.parseInt(request.getParameter("typeId"));
            menuId = Integer.parseInt(request.getParameter("menuId"));
        } catch (NumberFormatException e) {
            request.setAttribute("msg", "不正なパラメータが渡されました。");
            forwardToMenuMentenance(request, response);
            return;
        }

        try {            
            // 削除以外の処理（例：メニュー情報表示用）
            String url = "";
            if (typeId == 100) {
            	ArrayList<ArrayList<Menu>> typeMenuList = Menu.getTypeMenuList();            	
            	request.setAttribute("typeMenuList", typeMenuList);
            	
            	int c_id=Integer.parseInt(request.getParameter("menuId"));
            	Course course=Course.getCourse(c_id);
            	request.setAttribute("course",course);
            	
            	ArrayList<Course> oneCourse= Course.getOneCourse(c_id);            	
                request.setAttribute("oneCourse", oneCourse);

                url = "courseDelete.jsp";
            } else {
                // メニュー1件取得して画面表示
                Menu oneMenu = Menu.getOneMenu(menuId, typeId);
                request.setAttribute("oneMenu", oneMenu);
                url = "menuDelete.jsp";
            }

            RequestDispatcher rd = request.getRequestDispatcher(url);
            rd.forward(request, response);

        } catch (IdealException e) {
            request.setAttribute("msg", IdealException.getMsg(1));
            forwardToMenuMentenance(request, response);
        }
    }

    private void forwardToMenuMentenance(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher rd = request.getRequestDispatcher("MenuMentenanceSvl");
        rd.forward(request, response);
    }
}
