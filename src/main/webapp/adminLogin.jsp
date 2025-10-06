<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <title>管理者ログイン</title>
  <style>
  body {
    font-family: sans-serif;
    margin: 0;
    height: 100vh;
    display: flex;
    justify-content: center; /* 横方向中央 */
    align-items: center;     /* 縦方向中央 */
    background-color: #f9f9f9;
  }

  .container {
    max-width: 420px;
    width: 100%;
    padding: 24px;
    background: white;
    box-shadow: 0 4px 10px rgba(0,0,0,0.1);
    border-radius: 8px;
  }

  label { display:block; margin-top:12px; font-weight:bold; }
  input,button { padding: 8px; font-size: 14px; width: 100%; box-sizing: border-box; }
  .actions { display:flex; gap:12px; margin-top:16px; }
  .err { color: #b00020; font-size: 14px; margin-top: 8px; }
  .link-btn { display:inline-block; text-align:center; padding:10px 12px; border:1px solid #aaa; border-radius:6px; text-decoration:none }
  </style>
</head>
<body>
  <div class="container">
    <h1>管理者ログイン</h1>
    <c:if test="${not empty requestScope.error}">
      <div class="err">IDもしくはパスワードが違います</div>
    </c:if>
    <form method="post" action="<c:url value='/AdminLoginSvl'/>">
      <label for="admName">管理者ID</label>
      <input type="text" id="admName" name="admName" required />

      <label for="password">パスワード</label>
      <input type="password" id="password" name="password" required />

      <div class="actions">
        <button type="submit">ログイン</button>
        <a class="link-btn" href="<c:url value='/home.jsp'/>">ホームへ戻る</a>
      </div>
    </form>
  </div>
</body>
</html>
