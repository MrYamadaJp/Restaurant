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
import model.Menu;
import model.MenuType;

@WebServlet("/MenuOperationSvl")
public class MenuOperationSvl extends HttpServlet {
	private static final long serialVersionUID = 1L;

	// モード定数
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

		// セッション確認
		HttpSession session = request.getSession(false);
		if (session == null || session.getAttribute("adminInfo") == null) {
			// 絶対パスでホームへ
			response.sendRedirect(request.getContextPath() + "/home.jsp");
			return;
		}

		// パラメータ取得（安全にパース）
		int mode   = parseInt(request.getParameter("mode"),   -1);
		int typeId = parseInt(request.getParameter("typeId"),  0);
		int menuId = parseInt(request.getParameter("menuId"),  0);

		// モード不正時は一覧へ
		if (mode != INSERT && mode != UPDATE && mode != DELETE) {
			response.sendRedirect(request.getContextPath() + "/MenuMentenanceSvl?typeId=" + typeId);
			return;
		}

		Menu menu = new Menu();
		try {
			// 共通: typeId は常に保持
			menu.setTypeId(typeId);

			// 更新/削除では主キーが必要
			if (mode != INSERT) {
				menu.setMenuId(menuId);
			}


			// 追加/更新時はフォーム項目を反映（価格は厳格に数値化）
			if (mode == INSERT || mode == UPDATE) {
				menu.setMenuName(nvl(request.getParameter("menuName")));
				menu.setDetail(nvl(request.getParameter("detail")));
				menu.setOrderFlg(parseInt(request.getParameter("orderFlg"), 0));
				int priceVal = parsePrice(request.getParameter("price"));
                if (priceVal < 0) {
                    request.setAttribute("msg", "価格は整数で入力してください");
                    // 画面再表示準備（直接JSPへフォワードして同画面に留まる）
                    if (mode == UPDATE) {
                        try { request.setAttribute("oneMenu", Menu.getOneMenu(menuId, typeId)); } catch (Exception ignore) {}
                        try { request.setAttribute("mType", MenuType.getAllType()); } catch (IdealException ignore) {}
                        request.setAttribute("typeId", typeId);
                        RequestDispatcher rd = request.getRequestDispatcher("/menuUpdate.jsp");
                        rd.forward(request, response);
                        return;
                    } else {
                        try { request.setAttribute("mType", MenuType.getAllType()); } catch (IdealException ignore) {}
                        request.setAttribute("typeId", typeId);
                        RequestDispatcher rd = request.getRequestDispatcher("/menuInsert.jsp");
                        rd.forward(request, response);
                        return;
                    }
                }
				menu.setPrice(priceVal);
			}

			// 実行
			Menu.UpdateMenu(menu, mode);

			// 成功時はリダイレクト（絶対パス + クエリ）
			response.sendRedirect(request.getContextPath() + "/MenuMentenanceSvl?typeId=" + typeId);
			return;

		} catch (IdealException e) {
			// 失敗時のエラーメッセージ
			request.setAttribute("msg", IdealException.getMsg(IdealException.ERR_NO_DB_EXCEPTION));

			// 変更/削除のときは再描画用に1件取得
			if (mode != INSERT) {
				try {
					Menu one = Menu.getOneMenu(menuId, typeId);
					request.setAttribute("oneMenu", one);
				} catch (Exception ignore) { /* noop */ }
			} else {
				// 新規登録画面で必要な分類一覧
				try {
					ArrayList<MenuType> menuTypes = MenuType.getAllType();
					request.setAttribute("menuTypes", menuTypes);
				} catch (IdealException ignore) { /* noop */ }
			}

			// 遷移先（絶対パスでフォワード）
			String url;
			switch (mode) {
				case INSERT: url = "/MenuInsertSvl";   break;
				case UPDATE: url = "/MenuUpdateSvl";   break;
				case DELETE: url = "/MenuDeleteSvl";   break;
				default:     url = "/MenuMentenanceSvl"; break;
			}
			RequestDispatcher rd = request.getRequestDispatcher(url);
			rd.forward(request, response);
		}
	}

	// --------- helpers ---------

	private static int parseInt(String s, int def) {
		if (s == null || s.isEmpty()) return def;
		try {
			return Integer.parseInt(s);
		} catch (NumberFormatException e) {
			return def;
		}
	}

	private static String nvl(String s) {
		return (s == null) ? "" : s;
	}

	// 全角→半角・カンマ除去後、整数に変換。失敗時は -1
	private static int parsePrice(String s) {
		if (s == null) return -1;
		String half = toHalfWidthDigits(s).replaceAll(",", "").trim();
		if (!half.matches("^[0-9]+$")) return -1;
		try { return Integer.parseInt(half); } catch (NumberFormatException e) { return -1; }
	}

	private static String toHalfWidthDigits(String s) {
		StringBuilder sb = new StringBuilder(s.length());
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (c >= '０' && c <= '９') {
				sb.append((char)(c - 0xFEE0));
			} else {
				sb.append(c);
			}
		}
		return sb.toString();
	}
}
