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

import model.*;

/**
 * Servlet implementation class MenuMentenanceSvl
 */
@WebServlet("/MenuMentenanceSvl")
public class MenuMentenanceSvl extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * @see HttpServlet#HttpServlet()
	 */
	public MenuMentenanceSvl() {
		super();
		// TODO Auto-generated constructor stub
	}

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		this.doPost(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub

		response.setContentType("text/html; charset=UTF-8");
		request.setCharacterEncoding("UTF-8");

		RequestDispatcher rd;
		HttpSession session = request.getSession(false); // false: セッション新規作成なし
		String nextPage = "home.jsp"; // 次画面の初期値
		int typeId;

		if(session==null) {
			// セッションが無い場合は home.jsp へ
			rd = request.getRequestDispatcher(nextPage);
			rd.forward(request, response);
			return;
		}
		if (session != null) {
			Admin adminInfo = (Admin) session.getAttribute("adminInfo");

			if (adminInfo != null) {
				try {
					typeId = Integer.parseInt(request.getParameter("typeId"));
				} catch (NumberFormatException e) {
					typeId= 100;
				}
				
				try {
				    ArrayList<MenuType> typeList = MenuType.getAllType();
				    request.setAttribute("mType", typeList);
				} catch (IdealException e) {
				    request.setAttribute("msg", IdealException.getMsg(1));
				    nextPage = "adminIndex.jsp";
				    rd = request.getRequestDispatcher(nextPage);
				    rd.forward(request, response);
				    return;
				}
				
			
				try {
					// データ取得: Menu の一覧を取得してリクエストに格納
					Menu menuModel = new Menu();
					request.setAttribute("menu", menuModel.getMenu(typeId));
					nextPage = "menumaintenance.jsp";
				} catch (IdealException e) {
					// エラーメッセージを設定
					request.setAttribute("msg", IdealException.getMsg(1));
					nextPage = "adminIndex.jsp";
					rd = request.getRequestDispatcher(nextPage);
					rd.forward(request, response);
					return; 
				}


			}
		}
		rd=request.getRequestDispatcher(nextPage);
		rd.forward(request, response);

	}

}


