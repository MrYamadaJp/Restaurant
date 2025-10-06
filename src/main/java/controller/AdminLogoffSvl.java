package controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.RequestDispatcher;

/**
 * Servlet implementation class AdminLogoffSvl
 */
@WebServlet("/AdminLogoffSvl")
public class AdminLogoffSvl extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    public AdminLogoffSvl() {
        super();
    }

    /**
     * doGet() → doPost() を呼び出す
     */
    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // doPost() に処理を委譲（パラメータそのまま）
       this.doPost(request, response);
    }

    /**
     * セッションを破棄し、管理者ログイン画面にフォワード
     */
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // セッション取得（存在しない場合はnullを返す）
        HttpSession session = request.getSession(false);
        
        // セッションが存在する場合は破棄
        if (session != null) {
            session.invalidate();
        }

        // ホーム画面へフォワード
        String forwardPath = "home.jsp";  
        RequestDispatcher dispatcher = request.getRequestDispatcher(forwardPath);
        dispatcher.forward(request, response);
    }
}