<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <title>お客様情報の変更</title>
  <style>
    body{font-family:sans-serif;margin:24px}
    form{max-width:560px}
    label{display:block;margin-top:12px;font-weight:bold}
    input, textarea, button{padding:8px;font-size:14px;box-sizing:border-box;width:100%}
    .row{display:grid;grid-template-columns:140px 1fr;gap:8px;align-items:center}
    .actions{display:flex;gap:12px;margin-top:16px}
    .hint{color:#666;font-size:12px}
    .err{color:#b00020;margin:8px 0}
  </style>
</head>
<body>
  <h1>お客様情報の変更</h1>

  <!-- リクエストに user があれば優先。なければセッション userInfo を使用 -->
  <c:set var="u" value="${not empty requestScope.user ? requestScope.user : sessionScope.userInfo}" />

  <c:if test="${empty u}">
    <div class="err">ユーザー情報が取得できません。ログインし直してください。</div>
    <p><a href="<c:url value='/userLogin.jsp'/>">ログイン画面へ</a></p>
  </c:if>

  <c:if test="${not empty requestScope.msg}">
    <div class="err"><c:out value="${msg}"/></div>
  </c:if>

  <c:if test="${not empty u}">
    <!-- UserOperationSvl に POST（mode=12: UPDATE） -->
    <form method="post" action="<c:url value='/controller/UserOperationSvl'/>" novalidate>
      <input type="hidden" name="mode" value="12" />

      <div class="row">
        <label for="usrId">ユーザーID</label>
        <input id="usrId" name="usrId" type="text" readonly
               value="<c:out value='${u.usrId}'/>" />
      </div>

      <div class="row">
        <label for="usrName">ユーザー名</label>
        <input id="usrName" name="usrName" type="text" required
               value="<c:out value='${u.usrName}'/>" />
      </div>

      <div class="row">
        <label for="password">パスワード</label>
        <input id="password" name="password" type="text" required
               value="<c:out value='${u.password}'/>" />
      </div>

      <div class="row">
        <label for="address">住所</label>
        <input id="address" name="address" type="text"
               value="<c:out value='${u.address}'/>" />
      </div>

      <div class="row">
        <label for="phone">電話番号</label>
        <input id="phone" name="phone" type="text"
               value="<c:out value='${u.phone}'/>" />
      </div>

      <div class="row">
        <label for="mail">メール</label>
        <input id="mail" name="mail" type="email"
               value="<c:out value='${u.mail}'/>" />
      </div>

      <div class="row">
        <label for="exp">自己紹介</label>
        <textarea id="exp" name="exp" rows="3"><c:out value='${u.exp}'/></textarea>
      </div>

      <div class="actions">
        <button type="submit">変更を保存</button>
        <a class="hint" href="<c:url value='/userIndex.jsp'/>">ユーザーメニューへ戻る</a>
      </div>
    </form>
  </c:if>
</body>
</html>

