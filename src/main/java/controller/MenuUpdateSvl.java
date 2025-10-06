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
import model.MenuType;

@WebServlet("/MenuUpdateSvl")
public class MenuUpdateSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;   

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	response.setContentType("text/html; charset=UTF-8");
		request.setCharacterEncoding("UTF-8");
    	
    	HttpSession session = request.getSession(false);
        String url="";

        if (session == null || session.getAttribute("adminInfo") == null) {
            response.sendRedirect("home.jsp");
            return;
        }

        int typeId;
        int menuId;
        try {
            typeId = Integer.parseInt(request.getParameter("typeId"));
            menuId = Integer.parseInt(request.getParameter("menuId"));
        } catch (NumberFormatException e) {
            request.setAttribute("msg", "パラメータが不正です");
            // 不正なパラメータのためメニュー管理へ戻す
            url = "MenuMentenanceSvl";
            RequestDispatcher rd = request.getRequestDispatcher(url);
            rd.forward(request, response);
            return;
        }

        try {
            if (typeId == 100) {            	
            	ArrayList<ArrayList<Menu>> typeMenuList = Menu.getTypeMenuList();            	
            	request.setAttribute("typeMenuList", typeMenuList);
            	
            	int c_id=Integer.parseInt(request.getParameter("menuId"));
            	Course course=Course.getCourse(c_id);
            	request.setAttribute("course",course);
            	
            	ArrayList<Course> oneCourse= Course.getOneCourse(c_id);
            	session.setAttribute("oneCourse", oneCourse);
                request.setAttribute("oneCourse", oneCourse);

                url = "courseUpdate.jsp";            	           	             
            } else {
                // 通常メニューの更新
                request.setAttribute("mType", MenuType.getAllType());
                request.setAttribute("typeId", typeId);

                Menu oneMenu = Menu.getOneMenu(menuId, typeId);
                request.setAttribute("oneMenu", oneMenu);

                url = "menuUpdate.jsp";
            }
        } catch (IdealException e) {
            request.setAttribute("msg", IdealException.getMsg(IdealException.ERR_NO_DB_EXCEPTION));
            url = "MenuMentenanceSvl";
        }

        RequestDispatcher rd = request.getRequestDispatcher(url);
        rd.forward(request, response);
    }
}

