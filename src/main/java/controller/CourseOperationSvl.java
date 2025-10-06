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

@WebServlet("/CourseOperationSvl")
public class CourseOperationSvl extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doPost(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {		
		HttpSession session = request.getSession();
		String url = "";
		try {						
			// セッション情報(adminInfo)がnullの時、「ホームページ(JSP)」に遷移する。
			if (session.getAttribute("adminInfo") == null) {
				url = "home.jsp";
				RequestDispatcher rd = request.getRequestDispatcher(url);
				rd.forward(request, response);
				return;
			}			
			request.setCharacterEncoding("UTF-8");
			
			//モード(mode)の受け取り
			int mode=100;
			if(request.getParameter("mode")!=null) {
				mode = Integer.parseInt(request.getParameter("mode"));
			}			

			// モード(mode)により処理を分岐
			Course c = new Course();
			ArrayList<Course> courseCtlList = new ArrayList<>();
			int typeId = Integer.parseInt(request.getParameter("typeId"));

			switch (mode) {
				//コース登録処理
				case 21: {
					c.setCourseName(request.getParameter("courseName"));															
					c.setDetail(request.getParameter("detail"));									
					c.setOrderFlg(CourseOpUtil.parseIntSafe(request.getParameter("orderFlg"), 0));														
					int priceVal = CourseOpUtil.parsePriceSafe(request.getParameter("price"));
					if (priceVal < 0) {
						request.setAttribute("msg","価格は整数で入力してください");
						try { request.setAttribute("typeMenuList", Menu.getTypeMenuList()); } catch (IdealException ignore) {}
						request.setAttribute("typeId", typeId);
						RequestDispatcher rd = request.getRequestDispatcher("/courseInsert.jsp");
						rd.forward(request, response);
						return;
					}
					c.setPrice(priceVal);
					c.setTypeId(typeId);					
					
					int[] menuIds= {
							CourseOpUtil.parseIntSafe(request.getParameter("appetizerId"), 0),
							CourseOpUtil.parseIntSafe(request.getParameter("soupId"), 0),
							CourseOpUtil.parseIntSafe(request.getParameter("pastaId"), 0),
							CourseOpUtil.parseIntSafe(request.getParameter("meatId"), 0),
							CourseOpUtil.parseIntSafe(request.getParameter("fishId"), 0),
							CourseOpUtil.parseIntSafe(request.getParameter("dessertId"), 0)
					};
					for(int i:menuIds) {
						Course ct=new Course();
						ct.setMenuId(i);
						courseCtlList.add(ct);
					}

					//実行
					Course.updateCourse(c,mode, courseCtlList);

					request.setAttribute("typeId", typeId);
					url = "MenuMentenanceSvl"; // 遷移先URL
					break;
				}

				// コース変更処理
				case 22: {					
					ArrayList<Course> before=(ArrayList<Course>)session.getAttribute("oneCourse");
					System.out.println("before："+before);
					
					int c_id=Integer.parseInt(request.getParameter("courseId"));
					c.setCourseId(c_id);
					c.setCourseName(request.getParameter("courseName"));
					c.setDetail(request.getParameter("detail"));
					c.setOrderFlg(CourseOpUtil.parseIntSafe(request.getParameter("orderFlg"), 0));
					int priceVal2 = CourseOpUtil.parsePriceSafe(request.getParameter("price")); if (priceVal2 < 0) { request.setAttribute("msg","価格は整数で入力してください"); try { request.setAttribute("typeMenuList", Menu.getTypeMenuList()); } catch (IdealException ignore) {} try { request.setAttribute("course", Course.getCourse(c_id)); } catch (IdealException ignore) {} try { request.setAttribute("oneCourse", Course.getOneCourse(c_id)); } catch (IdealException ignore) {} request.setAttribute("typeId", typeId); RequestDispatcher rd = request.getRequestDispatcher("/courseUpdate.jsp"); rd.forward(request, response); return; } c.setPrice(priceVal2);
					c.setTypeId(typeId);
					
					int[] menuIds2 = new int[]{
							CourseOpUtil.parseIntSafe(request.getParameter("appetizerId"), 0),
							CourseOpUtil.parseIntSafe(request.getParameter("soupId"), 0),
							CourseOpUtil.parseIntSafe(request.getParameter("pastaId"), 0),
							CourseOpUtil.parseIntSafe(request.getParameter("meatId"), 0),
							CourseOpUtil.parseIntSafe(request.getParameter("fishId"), 0),
							CourseOpUtil.parseIntSafe(request.getParameter("dessertId"), 0)
					};
					for(int i: menuIds2) {
						Course ct=new Course();
						ct.setMenuId(i);
						courseCtlList.add(ct);
					}
					
					ArrayList<Course> after=Course.getOneCourse(c_id);

					//実行
					Course.onlyUpdateCourse(c,courseCtlList,before);
					System.out.println(courseCtlList);

					request.setAttribute("typeId", typeId);
					url = "MenuMentenanceSvl"; // 遷移先URL
					break;
				}

				// コース削除処理
				case 23: {					
					c.setCourseId(CourseOpUtil.parseIntSafe(request.getParameter("courseId"), 0));
					c.setTypeId(typeId);

					// 空のArrayList<CourseControl>を生成
					courseCtlList = new ArrayList<>();

					//実行
					Course.updateCourse(c,mode, courseCtlList);

					request.setAttribute("typeId", typeId);
					url = "MenuMentenanceSvl"; 
					break;
				}

				//modeがNullの場合
				case 100:
					url = "adminLogin.jsp"; 
					break;
			}
		} catch (IdealException e) {
			e.printStackTrace();			
			request.setAttribute("msg", IdealException.getMsg(IdealException.ERR_NO_DB_EXCEPTION));
		    url = "MenuMentenanceSvl";
		}
		RequestDispatcher rd = request.getRequestDispatcher(url);
		rd.forward(request, response);
	}
}

// ---- helpers ----
class CourseOpUtil {
    static int parseIntSafe(String s, int def) {
        if (s == null || s.isEmpty()) return def;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return def; }
    }
    static int parsePriceSafe(String s) {
        if (s == null) return -1;
        String half = toHalfWidthDigits(s).replace(",", "").trim();
        if (!half.matches("^[0-9]+$")) return -1;
        try { return Integer.parseInt(half); } catch (NumberFormatException e) { return -1; }
    }
    static String toHalfWidthDigits(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '０' && c <= '９') sb.append((char)(c - 0xFEE0)); else sb.append(c);
        }
        return sb.toString();
    }
}
