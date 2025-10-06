<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
<title>登録完了</title>
  <style>
    body{font-family:sans-serif;margin:24px}
    .box{padding:16px;border:1px solid #ddd;border-radius:8px;background:#fafafa;max-width:520px}
    .lead{font-size:18px;margin-bottom:16px}  /* 見出しの強調 */
    a{display:inline-block;margin-top:12px}
  </style>
</head>
<body>
  <h1>アカウントの登録が完了しました</h1>

  <div class="box">
    <p class="lead">
      <c:out value="${sessionScope.userInfo.usrName}"/> 様のユーザーIDは
      <strong><c:out value="${sessionScope.userInfo.usrId}"/></strong> です。
    </p>

    <a href="<c:url value='/userIndex.jsp'/>">ユーザーメニューへ</a>
  </div>
</body>
</html>

