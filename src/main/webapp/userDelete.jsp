<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<title>ユーザー削除確認</title>
<style>
  table{ margin:auto; border:1px solid #000; border-collapse:collapse; }
  th, td{ border:1px solid #000; padding:8px; }
  td{ width:350px; }
  #formNotice{ color:#f00; text-align:right; }
  #centerContents{ text-align:center; margin: 16px 0; }
  .err{ color:#b00020; margin: 8px 0; text-align:center; }
  .actions{ text-align:center; margin-top:12px; }
  button{ padding:8px 16px; font-size:14px; }
</style>
</head>
<body>

<div id="centerContents">
  <h1>ユーザー削除</h1>

  <c:if test="${not empty requestScope.msg}">
    <div class="err"><c:out value="${msg}"/></div>
  </c:if>

  <p>注意: この操作は取り消せません。内容を確認のうえ、削除を実行してください。</p>
</div>

<!-- 笘・騾∽ｿ｡蜈医・ UserOperationSvl縲［ode=13(DELETE) 縺ｨ usrId 繧呈ｸ｡縺・-->
<form id="userDeleteForm" method="post" action="<c:url value='/controller/UserOperationSvl'/>" novalidate>
  <input type="hidden" name="mode" value="13" />
  <input type="hidden" name="usrId" value="${sessionScope.userInfo.usrId}" />

  <table>
    <tr>
      <th>ユーザーID</th>
      <td>${sessionScope.userInfo.usrId}</td>
    </tr>
    <tr>
      <th>ユーザー名</th>
      <td>${sessionScope.userInfo.usrName}</td>
    </tr>
    <tr>
      <th>住所</th>
      <td>${sessionScope.userInfo.address}</td>
    </tr>
    <tr>
      <th>電話番号</th>
      <td>${sessionScope.userInfo.phone}</td>
    </tr>
    <tr>
      <th>e-mail</th>
      <td>${sessionScope.userInfo.mail}</td>
    </tr>
    <tr>
      <th colspan="2">
        <div id="formNotice">※ 削除ボタンを押すと元に戻せません</div>
        <div class="actions">
          <button type="submit" onclick="return confirm('削除してよろしいですか？');">削除</button>
        </div>
      </th>
    </tr>
  </table>

  <div id="centerContents" style="margin-top:12px;">
    <a href="<c:url value='/userIndex.jsp'/>">ユーザーメニューに戻る</a>
  </div>
</form>
</body>
</html>


