<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
    <%@ page import="controller.*" %>
<%@ page import="model.*" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>管理者処理選択画面</title>
<style>
  body {
    font-family: sans-serif;
    text-align: center; 
    margin: 0;
    padding: 20px;
  }

  h1, h2 {
    margin: 10px 0;
  }

  a {
    color: #0066cc;
    font-weight: bold;
  }

  a:hover {
    color: #003366;
  }
</style>

</head>
<body>
<%
  Admin admin = (Admin) session.getAttribute("adminInfo");
  if (admin == null) {
    response.sendRedirect("adminLogin.jsp");
    return;
  }
%>

<div style="text-align: center;">
  <h1>管理者処理選択</h1>
  <h3>${sessionScope.adminInfo.admName}様、いらっしゃいませ。</h3>
  

<!-- エラーがあったらここに表示 -->
<c:if test="${not empty requestScope.msg}">
  <p style="color: red;">${msg}</p>
</c:if>

  <br>
  <h3><a href="MenuMentenanceSvl">●メニューメンテナンス</a></h3>
  <h3><a href="<c:url value='/ReserveAdminSvl'/>">●予約確認画面</a></h3>
  <h3><a href="AdminLogoffSvl">●ログオフ</a></h3>  
</div>
</body>
</html>
