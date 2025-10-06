<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!doctype html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <title>ログイン</title>
  <%-- 既存のインラインCSSは使わないためコメントアウト --%>
  <%--
  <style>
    /* 旧スタイルは使用しません */
    body{font-family:sans-serif;margin:24px}
    form{max-width:420px}
    label{display:block;margin-top:12px;font-weight:bold}
    input,button{padding:8px;font-size:14px;width:100%;box-sizing:border-box}
    .actions{display:flex;gap:12px;margin-top:16px}
    .err{color:#b00020;font-size:12px;margin-top:4px}
    .link-btn{display:inline-block;text-align:center;padding:10px 12px;border:1px solid #aaa;border-radius:6px;text-decoration:none}
  </style>
  --%>
  <link rel="stylesheet" href="<c:url value='/css/login.css'/>" />
</head>
<body>
  <form id="userLoginForm" method="post" action="<c:url value='/controller/UserLoginSvl'/>" accept-charset="UTF-8" novalidate>
    <h1>ログイン</h1>

    <!-- サーバーエラー -->
    <c:if test="${not empty requestScope.error}">
      <div class="err"><c:out value="${error}" /></div>
    </c:if>

    <label for="usrName">アカウント名</label>
    <c:if test="${not empty requestScope.msg}">
      <div class="err"><c:out value="${msg}" /></div>
    </c:if>
    <input type="text" id="usrName" name="usrName" required value="<c:out value='${param.usrName}'/>" />
    <div id="userNameErr" class="err"></div>

    <label for="password">パスワード</label>
    <input type="password" id="password" name="password" required />
    <div id="passwordErr" class="err"></div>

    <div class="actions">
      <button type="submit">ログイン</button>
      <a class="link-btn" href="<c:url value='/home.jsp'/>">ホーム画面に戻る</a>
    </div>
  </form>

  <script>
    const f = document.getElementById('userLoginForm');
    const nameEl = document.getElementById('usrName');
    const pwEl = document.getElementById('password');
    const nameErr = document.getElementById('userNameErr');
    const pwErr = document.getElementById('passwordErr');

    function validate(){
      let ok = true;
      nameErr.textContent = '';
      pwErr.textContent = '';

      if (!nameEl.value.trim()) {
        nameErr.textContent = 'アカウントIDを入力してください';
        ok = false;
      }
      if (!pwEl.value) {
        pwErr.textContent = 'パスワードを入力してください';
        ok = false;
      }
      return ok;
    }

    f.addEventListener('submit', (e) => {
      if (!validate()) {
        e.preventDefault();
        if (nameErr.textContent) nameEl.focus();
        else if (pwErr.textContent) pwEl.focus();
      }
    });

    nameEl.addEventListener('input', () => { if (nameEl.value.trim()) nameErr.textContent=''; });
    pwEl.addEventListener('input', () => { if (pwEl.value) pwErr.textContent=''; });
  </script>
</body>
</html>


