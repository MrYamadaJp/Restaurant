package controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import model.IdealException;
import model.Reserve;

@WebServlet("/ReserveAdminSvl")
public class ReserveAdminSvl extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public ReserveAdminSvl() {
        super();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminInfo") == null) {
            response.sendRedirect(request.getContextPath() + "/adminIndex.jsp");
            return;
        }

        String rsvDate = request.getParameter("rsvDate");
        String period = request.getParameter("period");

        ArrayList<Reserve> reserveList = new ArrayList<>();
        ArrayList<String> dateList = new ArrayList<>(); 
        Reserve reserve=new Reserve();

        try {        	
        	LocalDate today = LocalDate.now();
            if (period == null || period.isEmpty()) {
                period = "week"; // デフォルトは今日から7日間
                for (int i = 0; i < 7; i++) {
                    dateList.add(today.plusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE));
                }
            }else {            	
                // 期間に対応した日付リストの作成
                switch (period) {                  
                    case "nextWeek":
                        LocalDate nextWeekStart = today.plusWeeks(1).with(java.time.DayOfWeek.MONDAY);
                        for (int i = 0; i < 7; i++) {
                            dateList.add(nextWeekStart.plusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE));
                        }
                        break;

                    case "month":
                        LocalDate nextMonth = today.plusMonths(1).withDayOfMonth(1);
                        int length = nextMonth.lengthOfMonth();
                        for (int i = 0; i < length; i++) {
                            dateList.add(nextMonth.plusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE));
                        }
                        break;

                    case "year":
                        LocalDate nextYear = today.plusYears(1).withDayOfYear(1);
                        int lengthOfYear = nextYear.lengthOfYear();
                        for (int i = 0; i < lengthOfYear; i++) {
                            dateList.add(nextYear.plusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE));
                        }
                        break;

                    default:
                        for (int i = 0; i < 7; i++) {
                            dateList.add(today.plusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE));
                        }
                        break;
                }
            }           

            if (rsvDate == null || rsvDate.isEmpty()) {
                // 全て取得
                reserveList = reserve.getAllReserveList();
                request.setAttribute("today", null); // todayはセットしない
            } 
            else {
                reserveList = reserve.getDayReserveList(rsvDate);

                // rsvDate文字列をjava.util.Dateに変換してセット
                try {                	
                    LocalDate localDateToday = LocalDate.parse(rsvDate, DateTimeFormatter.ISO_LOCAL_DATE);
                    Date todayDate = Date.from(localDateToday.atStartOfDay(ZoneId.systemDefault()).toInstant());
                    request.setAttribute("today", todayDate);
                } catch (DateTimeParseException e) {
                    request.setAttribute("today", null); // パース失敗時はnull
                }
            }

        } catch (IdealException e) {
            request.setAttribute("msg", "予約一覧の取得に失敗しました。");
            reserveList = new ArrayList<>();
            request.setAttribute("today", null);
        }

        request.setAttribute("period", period);
        request.setAttribute("rsvDate", rsvDate);
        request.setAttribute("dateList", dateList);
        request.setAttribute("reserveList", reserveList);

        request.getRequestDispatcher("/reserveAdmin.jsp").forward(request, response);
    }
}
