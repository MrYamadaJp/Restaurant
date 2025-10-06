<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!doctype html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <title>ユーザー登録</title>

  <link rel="stylesheet" href="<c:url value='/css/Insert.css'/>" />
</head>
<body>

  <form id="userForm" method="post" action="<c:url value='/controller/UserOperationSvl'/>" accept-charset="UTF-8" novalidate>
    <h1>ユーザー登録</h1>

    <c:if test="${not empty sessionScope.globalError}">
      <div class="err">${globalError}</div>
    </c:if>

    <input type="hidden" name="mode" value="11" />

    <label for="usrName">ユーザー名 <span class="required">必須</span></label>
    <input type="text" id="usrName" name="usrName" required value="${fn:escapeXml(param.usrName)}" />
    <div id="userNameErr" class="err"></div>

    <label for="address">住所（任意）</label>
    <input type="text" id="address" name="address" value="${fn:escapeXml(param.address)}" />
    <div class="hint">例：札幌市中央区北〇条東〇丁目</div>

    <label for="phone">電話番号 <span class="required">必須</span></label>
    <input type="tel" id="phone" name="phone" required placeholder="例: 090-1234-5678 / 0111234567" value="${fn:escapeXml(param.phone)}" />
    <div class="hint">半角数字とハイフン可。例: 090-1234-5678</div>
    <div id="phoneMsg" class="err"></div>

    <label for="mail">メールアドレス <span class="required">必須</span></label>
    <input type="email" id="mail" name="mail" required placeholder="example@example.com" value="${fn:escapeXml(param.mail)}" />
    <div id="mailMsg" class="err"></div>

    <label for="password">パスワード <span class="required">必須</span></label>
    <input type="password" id="password" name="password" required minlength="6" />
    <div class="hint">🔒 6文字以上を推奨</div>
    <div id="passwordMsg" class="err"></div>

    <div class="actions">
      <button type="submit">アカウントを作成する</button>
      <a class="link-btn" href="<c:url value='/home.jsp'/>">ホーム画面に戻る</a>
    </div>
  </form>

  <script>
    const phoneRegex = /^0\d{1,4}-?\d{1,4}-?\d{3,4}$/;

    const form = document.getElementById('userForm');
    const userName = document.getElementById('usrName');
    const userNameErr = document.getElementById('userNameErr');

    const phone = document.getElementById('phone');
    const phoneMsg = document.getElementById('phoneMsg');

    const mail = document.getElementById('mail');
    const mailMsg = document.getElementById('mailMsg');

    const password = document.getElementById('password');
    const passwordMsg = document.getElementById('passwordMsg');

    phone.addEventListener('input', () => {
      const v = phone.value.trim();
      if (!v) {
        phoneMsg.textContent = '⚠ 電話番号を入力してください';
        phoneMsg.style.display = 'flex';
        return;
      }
      if (!phoneRegex.test(v)) {
        phoneMsg.textContent = '⚠ 電話番号の形式が正しくありません';
        phoneMsg.style.display = 'flex';
      } else {
        phoneMsg.textContent = '';
        phoneMsg.style.display = 'none';
      }
    });

    form.addEventListener('submit', (e) => {
      let ok = true;

      if (!userName.value.trim()) {
        userNameErr.textContent = '⚠ お名前を入力してください';
        userNameErr.style.display = 'flex';
        ok = false;
      } else {
        userNameErr.textContent = '';
        userNameErr.style.display = 'none';
      }

      const pv = phone.value.trim();
      if (!pv) {
        phoneMsg.textContent = '⚠ 電話番号を入力してください';
        phoneMsg.style.display = 'flex';
        ok = false;
      } else if (!phoneRegex.test(pv)) {
        phoneMsg.textContent = '⚠ 電話番号の形式が正しくありません';
        phoneMsg.style.display = 'flex';
        ok = false;
      } else {
        phoneMsg.textContent = '';
        phoneMsg.style.display = 'none';
      }

      if (!mail.value.trim()) {
        mailMsg.textContent = '⚠ メールアドレスを入力してください';
        mailMsg.style.display = 'flex';
        ok = false;
      } else if (!mail.checkValidity()) {
        mailMsg.textContent = '⚠ メールアドレスの形式が正しくありません';
        mailMsg.style.display = 'flex';
        ok = false;
      } else {
        mailMsg.textContent = '';
        mailMsg.style.display = 'none';
      }

      if (!password.value) {
        passwordMsg.textContent = '⚠ パスワードを入力してください';
        passwordMsg.style.display = 'flex';
        ok = false;
      } else if (password.value.length < 6) {
        passwordMsg.textContent = '⚠ パスワードは6文字以上にしてください';
        passwordMsg.style.display = 'flex';
        ok = false;
      } else {
        passwordMsg.textContent = '';
        passwordMsg.style.display = 'none';
      }

      if (!ok) e.preventDefault();
    });
  </script>

</body>
</html>


