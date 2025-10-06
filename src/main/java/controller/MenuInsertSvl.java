package controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import model.IdealException;
import model.Menu;
import model.MenuType;

@WebServlet("/MenuInsertSvl")
public class MenuInsertSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;   

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	response.setContentType("text/html; charset=UTF-8");
		request.setCharacterEncoding("UTF-8");
    	
    	HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminInfo") == null) {
            response.sendRedirect("home.jsp");
            return;
        }

        int typeId = parseTypeId(request.getParameter("typeId"));

        try {            
            if (typeId == 100) {
                // コース用: typeId が 100 の場合はコースのメニュー一覧を取得
                ArrayList<ArrayList<Menu>> typeMenuList = Menu.getTypeMenuList();
                request.setAttribute("typeMenuList", typeMenuList);
                forward(request, response, "courseInsert.jsp");
            } else {
                // 通常メニュー: 種別一覧を取得して挿入画面へ
			List<MenuType> mType = MenuType.getAllType();
                request.setAttribute("mType", mType);
                request.setAttribute("typeId", typeId);
                forward(request, response, "menuInsert.jsp");
            }

        } catch (IdealException e) {
            request.setAttribute("msg", IdealException.getMsg(IdealException.ERR_NO_DB_EXCEPTION));
            forward(request, response, "MenuMentenanceSvl");
        }
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    private int parseTypeId(String param) {
        try {
            return Integer.parseInt(param);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void forward(HttpServletRequest request, HttpServletResponse response, String path) throws ServletException, IOException {
        RequestDispatcher rd = request.getRequestDispatcher(path);
        rd.forward(request, response);
    }
}

