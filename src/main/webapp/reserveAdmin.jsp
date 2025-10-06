<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"  %>
<%@ page import="java.time.LocalDate, java.time.format.DateTimeFormatter, java.util.ArrayList" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <title>管理者予約一覧</title>
  <style>
    body { font-family: sans-serif; margin: 20px; background: #f8f9fa; }
    h2 { margin-bottom: 16px; }
    .err { color:#b00020; margin-bottom:12px; font-weight: bold; }
    table { border-collapse: collapse; width: 100%; margin-bottom: 20px; background: white; }
    th, td { border: 1px solid #ccc; padding: 8px; text-align: center; }
    th { background-color: #e9ecef; }
    .btn {
      padding: 6px 12px; margin: 4px;
      display: inline-block; text-decoration: none;
      border: 1px solid #333; border-radius: 4px;
      background: #fff;
      color: #333;
      font-weight: 600;
      cursor: pointer;
      transition: background-color 0.3s ease;
    }
    .btn:hover {
      background: #dee2e6;
    }
    form#periodForm {
      margin-bottom: 12px;
    }
    label[for="periodSelect"] {
      font-weight: 600;
      margin-right: 8px;
    }
    select#periodSelect {
      padding: 6px 10px;
      border: 1px solid #ccc;
      border-radius: 4px;
      font-size: 1rem;
      cursor: pointer;
      background-color: white;
    }
    .date-buttons a.btn {
      background: #f1f3f5;
      border-color: #adb5bd;
      color: #495057;
      font-weight: 500;
    }
    .date-buttons a.btn:hover {
      background: #ced4da;
      color: #212529;
    }
    p.displaying {
      font-size: 1.1rem;
      margin-bottom: 16px;
      font-weight: 600;
      color: #212529;
    }
    /* 来年プルダウン用スタイル */
    select.rsvDateSelect {
      padding: 6px 12px;
      border-radius: 6px;
      border: 1px solid #ccc;
      font-size: 1rem;
      cursor: pointer;
      background: #fff;
      box-shadow: 0 2px 6px rgba(0,0,0,0.1);
      transition: border-color 0.3s ease;
    }
    select.rsvDateSelect:hover, select.rsvDateSelect:focus {
      border-color: #007bff;
      outline: none;
      box-shadow: 0 0 8px rgba(0,123,255,0.5);
    }
  </style>
</head>
<body>

<c:if test="${not empty msg}">
  <div class="err"><c:out value="${msg}"/></div>
</c:if>

<!-- 期間選択プルダウン -->
<form method="get" action="<c:url value='/ReserveAdminSvl'/>" id="periodForm">
  <label for="periodSelect">期間選択:</label>
  <select id="periodSelect" name="period" onchange="document.getElementById('periodForm').submit();">
    <option value="week" <c:if test="${period == null || period == 'week'}">selected</c:if>>今日から7日間</option>
    <option value="nextWeek" <c:if test="${period == 'nextWeek'}">selected</c:if>>来週</option>
    <option value="month" <c:if test="${period == 'month'}">selected</c:if>>来月</option>
    <option value="year" <c:if test="${period == 'year'}">selected</c:if>>来年</option>
  </select>
</form>

<div class="date-buttons" style="margin-bottom: 16px;">
  <!-- 全てボタン -->
  <form action="<c:url value='/ReserveAdminSvl'/>" method="get" style="display:inline;">
    <input type="hidden" name="rsvDate" value="" />
    <input type="hidden" name="period" value="${period}" />
    <button type="submit" class="btn">全て</button>
  </form>

  <!-- 来年・来月はプルダウン、それ以外はボタン -->
  <c:choose>
    <c:when test="${period == 'year' || period == 'month'}">
      <form action="<c:url value='/ReserveAdminSvl'/>" method="get" style="display:inline;">
        <input type="hidden" name="period" value="${period}" />
        <select name="rsvDate" onchange="this.form.submit()" class="rsvDateSelect" >
          <option value="">-- 日付を選択 --</option>
          
          <c:forEach var="dateStr" items="${dateList}">
            <fmt:parseDate value="${dateStr}" pattern="yyyy-MM-dd" var="parsedDate" />
            <option value="${dateStr}" <c:if test="${dateStr == today}">selected</c:if>>
              <fmt:formatDate value="${parsedDate}" pattern="yyyy/MM/dd (E)" />
            </option>
          </c:forEach>
        </select>
      </form>
    </c:when>
    
    <c:otherwise>
      <c:forEach var="dateStr" items="${dateList}">
        <fmt:parseDate value="${dateStr}" pattern="yyyy-MM-dd" var="parsedDate" />
        <a href="<c:url value='/ReserveAdminSvl'/>?rsvDate=${dateStr}&period=${period}" class="btn">
          <fmt:formatDate value="${parsedDate}" pattern="M/d" />
        </a>
      </c:forEach>
    </c:otherwise>
  </c:choose>
</div>

<c:if test="${not empty today}">
  <p class="displaying">表示中の予約日: <strong><fmt:formatDate value="${today}" pattern="yyyy年MM月dd日 (E)" /></strong></p>
</c:if>

<c:choose>
  <c:when test="${empty reserveList}">
    <p>現在、予約はありません。</p>
  </c:when>
  <c:otherwise>
    <table>
      <tr>
        <th>ユーザー名</th>
        <th>ユーザーID</th>
        <th>予約番号</th>
        <th>予約日時</th>
        <th>人数</th>
        <th>コース</th>
        <th>席</th>
        <th>登録日時</th>
        <th>変更</th>
        <th>削除</th>
      </tr>
      <c:forEach var="r" items="${reserveList}">
        <tr>
          <td><c:out value="${r.usrName}"/></td>
          <td><c:out value="${r.usrId}"/></td>
          <td><c:out value="${r.rsvId}"/></td>
          <td>
            <c:out value="${r.rsvYy}"/>/<c:out value="${r.rsvMm}"/>/<c:out value="${r.rsvDd}"/>
            &nbsp;<fmt:formatNumber value="${r.rsvHh}" minIntegerDigits="2"/>:<fmt:formatNumber value="${r.rsvMi}" minIntegerDigits="2"/>
          </td>
          <td><c:out value="${r.person}"/></td>
          <td>
            <c:choose>
              <c:when test="${not empty r.courseName}"><c:out value="${r.courseName}"/></c:when>
              <c:otherwise>ID: <c:out value="${r.courseId}"/></c:otherwise>
            </c:choose>
          </td>
          <td><c:out value="${r.tableName}"/></td>
          <td><c:out value="${r.appDate}"/></td>
          <td>
            <form action="<c:url value='/ReserveUpdateSvl'/>" method="get">
              <input type="hidden" name="rsvId" value="${r.rsvId}">
              <button type="submit" class="btn">変更</button>
            </form>
          </td>
          <td>
            <form action="<c:url value='/ReserveDeleteSvl'/>" method="post"
                  onsubmit="return confirm('予約番号 ' + '${r.rsvId}' + ' を削除します。よろしいですか？');">
              <input type="hidden" name="rsvId" value="${r.rsvId}">
              <button type="submit" class="btn">削除</button>
            </form>
          </td>
        </tr>
      </c:forEach>
    </table>
  </c:otherwise>
</c:choose>

<a href="<c:url value='/ReserveInsertSvl'/>" class="btn">新規ご予約</a>
<a href="<c:url value='/adminIndex.jsp'/>" class="btn">トップへ戻る</a>

</body>
</html>
