<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="model.MenuType" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<title>メニューの新規追加</title>
<style>
table { margin: auto; }
caption { color: #009967; font-size: 25px; }
th { text-align: left; background: #A4FFDB; color: #007B66; font-size: 16px; font-weight: bold; padding: 8px; }
td { background: #E3FFE3; font-size: 16px; font-weight: bold; padding: 8px; }
#noticeColor { color:#FF0000; }
</style>
<script>
function dataCheck(obj) {
  var msg = "";
  function zenkakuToHankaku(str) {
    return str.replace(/[０-９]/g, function(s) { return String.fromCharCode(s.charCodeAt(0) - 0xFEE0); });
  }
  if (obj.menuName.value.length < 1) { msg += "メニュー名を入力してください\n"; }
  var priceValue = zenkakuToHankaku(obj.price.value);
  if (!priceValue.match(/^[0-9]+$/)) { msg += "価格は整数で入力してください\n"; }
  else { obj.price.value = priceValue; }
  var i; for (i = 0; i < obj.orderFlg.length; i++) { if (obj.orderFlg[i].checked) break; }
  if (i >= obj.orderFlg.length) { msg += "注文可否を選択してください\n"; }
  if (msg.length > 0) { alert(msg); return false; } else { return true; }
}
</script>
</head>
<body>
<%
  int typeId = 0;
  try { typeId = Integer.parseInt(request.getParameter("typeId")); } catch(Exception ignore) { typeId = 0; }
%>

<jsp:useBean id="mType" class="java.util.ArrayList" scope="request" />

<table border="1">
  <caption>メニューの新規追加</caption>
  <c:if test="${not empty requestScope.msg}">
    <p style="color: red; text-align:center;">${msg}</p>
  </c:if>
  <form action="<c:url value='/MenuOperationSvl'/>" method="post" onsubmit="return dataCheck(this);">
    <tr>
      <th>メニュー名 <span id="noticeColor">※</span></th>
      <td><input type="text" name="menuName" size="30" maxlength="30" style="ime-mode: active;"></td>
    </tr>
    <tr>
      <th>価格 <span id="noticeColor">※</span></th>
      <td><input type="text" name="price" size="6" maxlength="6"></td>
    </tr>
    <tr>
      <th>注文可否 <span id="noticeColor">※</span></th>
      <td>
        <label><input type="radio" name="orderFlg" value="1">可</label>
        <label><input type="radio" name="orderFlg" value="0">不可</label>
      </td>
    </tr>
    <tr>
      <th>カテゴリ</th>
      <td>
        <select name="typeId">
          <%
            for (Object o : mType) {
              MenuType mt = (MenuType) o;
              String selected = (typeId == mt.getTypeId()) ? "selected" : "";
          %>
            <option value="<%=mt.getTypeId()%>" <%=selected%>><%= mt.getTypeName() %></option>
          <%
            }
          %>
        </select>
      </td>
    </tr>
    <tr>
      <th>コメント</th>
      <td><textarea name="detail" cols="30" rows="4"></textarea></td>
    </tr>
    <input type="hidden" name="mode" value="11">
    <tr>
      <th colspan="2" style="text-align: right;">
        <span id="noticeColor">※は必須入力です</span>
        <input type="submit" value="登録">
      </th>
    </tr>
  </form>
</table>

<p style="text-align: center;">
  <a href="<c:url value='/MenuMentenanceSvl'/>">一覧画面に戻る</a>
</p>
</body>
</html>

