<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<title>予約完了</title>
<style>
  body{font-family:sans-serif;margin:24px;text-align:center}
  .box{display:inline-block;text-align:left;border:1px solid #ddd;padding:20px;border-radius:8px}
  .actions{margin-top:16px}
  .btn{padding:8px 14px;border:1px solid #333;border-radius:6px;text-decoration:none;display:inline-block}
  .btn:hover{background:#eee}
</style>
</head>
<body>
  <div class="box">
    <h2>
      <c:choose>
        <c:when test="${not empty sessionScope.userInfo and not empty sessionScope.userInfo.usrName}">
          <c:out value="${sessionScope.userInfo.usrName}"/>
        </c:when>
        <c:when test="${not empty reserve and not empty reserve.usrName}">
          <c:out value="${reserve.usrName}"/>
        </c:when>
        <c:otherwise>ユーザー</c:otherwise>
      </c:choose>
      様
    </h2>
    <h2>ご予約が完了しました</h2>
    <hr/>
    <p><strong>ご予約日時:</strong> <c:out value="${rsvDateTime}"/></p>
    <p><strong>人数:</strong> <c:out value="${reserve.person}"/> 名</p>
    <p><strong>テーブル:</strong> <c:out value="${tableLoc.tableName}"/> (ID: <c:out value="${tableLoc.tableId}"/>)</p>
    <p><strong>コース:</strong>
      <c:choose>
        <c:when test="${not empty reserve.courseName}"><c:out value="${reserve.courseName}"/></c:when>
        <c:otherwise><c:out value="${reserve.courseId}"/></c:otherwise>
      </c:choose>
    </p>
    <p><strong>予約番号:</strong> <c:out value="${reserve.rsvId}"/></p>
    <hr/>
    <p>内容を控えのうえ、当日のご来店をお待ちしております。</p>

    <div class="actions">
      <a class="btn" href="<c:url value='/ReserveListSvl'/>">予約一覧に戻る</a>
      <a class="btn" href="<c:url value='/userIndex.jsp'/>">ユーザーメニュー</a>
    </div>
  </div>
</body>
</html>
