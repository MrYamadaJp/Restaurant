package controller;

import java.io.IOException;
import java.util.ArrayList;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import model.IdealException;
import model.Menu;
// import model.User; // 閲覧は誰でもOKのため未使用

@WebServlet("/ShowMenuSvl")
public class ShowMenuSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String forwardURL;
        String msg = null;

        try {
            // ★ログイン不要：誰でも閲覧可能
            // HttpSession session = request.getSession(false);
            // User user = (session != null) ? (User) session.getAttribute("userInfo") : null;

            // カテゴリ受け取り（GET/POST両対応）
            String catStr = request.getParameter("categoryCode");
            int selectedCategory = 0;
            if (catStr != null && !catStr.trim().isEmpty()) {
                try {
                    selectedCategory = Integer.parseInt(catStr.trim());
                } catch (NumberFormatException ignore) {
                    selectedCategory = 0;
                }
            }

            // データ取得
            ArrayList<Menu> menuList;
            if (selectedCategory > 0) {
                // 指定カテゴリのみ
                menuList = Menu.getMenu(selectedCategory);
            } else {
                // 未選択時は「注文可能な全メニュー」
                menuList = Menu.getMenuList();
            }

            // 表示用に詰める
            request.setAttribute("selectedCategory", selectedCategory);
            request.setAttribute("selectedCategoryName", getCategoryName(selectedCategory));
            request.setAttribute("menuList", menuList);

            forwardURL = "/showmenu.jsp";

        } catch (IdealException e) {
            msg = IdealException.getMsg(e.errCd);
            request.setAttribute("msg", msg);
            forwardURL = "/home.jsp";
        } catch (Exception e) {
            // 予期しない例外でもホームへ戻す
            request.setAttribute("msg", "メニューの取得に失敗しました。時間をおいて再度お試しください。");
            forwardURL = "/home.jsp";
        }

        request.getRequestDispatcher(forwardURL).forward(request, response);
    }

    /** 画面右側の見出し用：カテゴリ名を返す */
    private String getCategoryName(int code) {
        switch (code) {
            case 100: return "コース";
            case 200: return "前菜";
            case 210: return "スープ";
            case 220: return "パスタ";
            case 300: return "肉料理";
            case 310: return "魚料理";
            case 400: return "デザート";
            case 700: return "ワイン";
            case 710: return "アルコール類";
            case 720: return "ソフトドリンク類";
            case 900: return "その他";
            default:  return "未選択";
        }
    }
}
