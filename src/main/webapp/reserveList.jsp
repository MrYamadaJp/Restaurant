<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"  %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <title>予約一覧</title>
  <style>
    body { font-family: sans-serif; margin: 20px; }
    h2 { margin-bottom: 16px; }
    .err { color:#b00020; margin-bottom:12px; }
    table { border-collapse: collapse; width: 100%; margin-bottom: 20px; }
    th, td { border: 1px solid #ccc; padding: 8px; text-align: center; }
    th { background-color: #f0f0f0; }
    .btn { padding: 6px 12px; margin: 4px; display: inline-block; text-decoration: none;
           border: 1px solid #333; border-radius: 4px; background: #f9f9f9; }
    .btn:hover { background: #ddd; }
  </style>
</head>
<body>
  <h2>
    <c:out value="${sessionScope.userInfo.usrName != null ? sessionScope.userInfo.usrName : sessionScope.userInfo.usrId}" /> 様 予約一覧
  </h2>

  <c:if test="${not empty listError}">
    <div class="err"><c:out value="${listError}"/></div>
  </c:if>

  <c:choose>
    <c:when test="${empty reserveList}">
      <p>現在、予約はありません。</p>
    </c:when>
    <c:otherwise>
      <table>
        <tr>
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
            <td><c:out value="${r.rsvId}"/></td>
            <td>
              <c:out value="${r.rsvYy}"/>/<c:out value="${r.rsvMm}"/>/<c:out value="${r.rsvDd}"/>
              &nbsp;<fmt:formatNumber value="${r.rsvHh}" minIntegerDigits="2"/>:<fmt:formatNumber value="${r.rsvMi}" minIntegerDigits="2"/>
            </td>
            <td><c:out value="${r.person}"/></td>
            <td>
              <c:choose>
                <c:when test="${not empty r.courseName}"><c:out value="${r.courseName}"/></c:when>
                <c:otherwise>未指定</c:otherwise>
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
  <a href="<c:url value='/userIndex.jsp'/>" class="btn">トップへ戻る</a>
</body>
</html>

