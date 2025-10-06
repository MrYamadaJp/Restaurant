<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<title>会員処理選択画面</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/test.css">
<style>
  body {
    font-family: sans-serif;
  }
  h1, h2 {
    margin: 10px 0;
  }
  .menu-links {
    display: inline-block;
    text-align: left;
    margin-top: 20px;
  }
  .menu-links a {
    display: block;
    margin: 10px 0;
    font-size: 1.1em;
    text-decoration: none;
    color: #333;
  }
  .menu-links a:hover {
    color: #007BFF;
  }
  .err {
    color: #b00020;
    font-size: 0.95em;
    margin: 8px 0;
  }
  .global-nav {
    display: flex;
    align-items: center;
  }
.global-nav ul {
    color: #fff;
    text-decoration: none; 
  }
  .global-nav li {
    margin-right: 20px;
  }
  .global-nav li:last-child {
    margin-left: auto;
    margin-right: 0;
  }
  .global-nav a:hover {
    text-decoration: underline;
  }

  header {
    position: relative;
  }
  #menuBtn:hover {
  background-color: rgba(0, 0, 0, 0.7) !important;
  box-shadow: 0 0 8px 2px rgba(255, 255, 255, 0.7);
  transform: scale(1.05);
  transition: all 0.2s ease;
  

 
}
</style>
</head>

<header>
  <div class="logo">Restaurant IDEALLE</div>
  <nav class="global-nav">
    <ul>
      <%-- トップページへのリンク --%>
      <li><a href="${pageContext.request.contextPath}/ShowMenuSvl">メニュー</a></li>
      <li><a href="<c:url value='/ReserveListSvl'/>">ご予約</a></li>
    </ul>
  </nav>
<div style="position: absolute; top: 36px; right: 80px; font-size: 16px;">
  <c:choose>
    <c:when test="${not empty sessionScope.userInfo}">
      ID: ${sessionScope.userInfo.usrId}／${sessionScope.userInfo.usrName} 様、いらっしゃいませ。
    </c:when>
    <c:otherwise>
      ゲスト様、いらっしゃいませ。
    </c:otherwise>
  </c:choose>
</div>
  <!-- ✅ ハンバーガーメニュー ＆ ドロップダウン -->
  <div style="position: absolute; top: 25px; right: 25px; z-index: 10000;">
    <button style="
      width: 40px;
      height: 40px;
      border-radius: 50%;
      background-color: rgba(0,0,0,0.5);
      border: none;
      cursor: pointer;
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      padding: 0;
    " aria-label="メニュー" id="menuBtn">
      <span style="display: block; width: 20px; height: 2px; background-color: white; margin: 3px 0; border-radius: 1px;"></span>
      <span style="display: block; width: 20px; height: 2px; background-color: white; margin: 3px 0; border-radius: 1px;"></span>
      <span style="display: block; width: 20px; height: 2px; background-color: white; margin: 3px 0; border-radius: 1px;"></span>
    </button>

    <div id="dropdownMenu" style="
      display: none;
      position: absolute;
      top: 80px; 
      right: -5px;
      background-color: white;
      border: 1px solid #ccc;
      border-radius: 8px;
      box-shadow: 0 4px 6px rgba(0,0,0,0.1);
      z-index: 9999;
      padding: 10px;
      min-width: 180px;
      text-align: left;
    ">
<a href="<c:url value='/controller/UserUpdateSvl'/>" 
   style="display: block; padding: 8px 12px; color: #333; text-decoration: none; transition: color 0.2s;"
   onmouseover="this.style.color='blue';" 
   onmouseout="this.style.color='#333';"> お客様情報変更</a>

<a href="<c:url value='/controller/UserDeleteSvl'/>" 
   style="display: block; padding: 8px 12px; color: #333; text-decoration: none; transition: color 0.2s;"
   onmouseover="this.style.color='blue';" 
   onmouseout="this.style.color='#333';"> お客様退会手続き</a>

		<a href="<c:url value='/controller/UserLogoffSvl'/>" style="display: block; padding: 8px 12px; color: red; text-decoration: none;"> ログアウト</a>

    </div>
  </div>
</header>

<body style="margin: 0; padding: 0;">

<div style="text-align: center; margin: 0; padding: 0;font-size:0; line-height:0;">
  <div style="position: relative; display: inline-block; width: 100%; margin: 0; padding: 0;">
    <img src="${pageContext.request.contextPath}/images/10.jpg" style="width: 100%; height: auto; display: block;
    vertical-align: bottom;" />
  </div>
  <c:if test="${not empty requestScope.msg}">
    <div class="err"><c:out value="${msg}" /></div>
  </c:if>
</div>

<footer style="margin: 0; padding: 50; text-align: center;">© Restaurant IDEALLE</footer>



<!-- ✅ JavaScript for dropdown toggle -->
<script>
  document.addEventListener('DOMContentLoaded', function () {
    const menuButton = document.getElementById('menuBtn');
    const dropdown = document.getElementById('dropdownMenu');

    menuButton.addEventListener('click', function (e) {
      e.stopPropagation();
      dropdown.style.display = dropdown.style.display === 'block' ? 'none' : 'block';
    });

    document.addEventListener('click', function () {
      dropdown.style.display = 'none';
    });

    dropdown.addEventListener('click', function (e) {
      e.stopPropagation();
    });
  });
</script>
</body>
</html>
