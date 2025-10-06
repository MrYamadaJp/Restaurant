<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>メニュー情報削除画面</title>
<style>
table {
    margin: auto;
    border: 1px black solid;
    border-collapse: collapse;
}
table th, table td {
    border: 1px black solid;
    border-collapse: collapse;
}
th {
    background-color: yellow;
}
td {
    width: 350px;
}
#titleText {
    background-color: yellow;
    text-align: center;
}
#noticeColor {
    color: #FF0000;
}
#centerContents {
    text-align: center;
}
</style>
</head>
<body>

<div id="titleText">
    <h1>メニューの削除</h1>
</div>

<div id="centerContents">
    <!-- メッセージ表示 -->
    <c:if test="${not empty msg}">
        <p id="noticeColor"><c:out value="${msg}" /></p>
    </c:if>
</div>

<form action="MenuOperationSvl" method="post">
<table>
    <tr>
        <th>メニュー名</th>
        <td>
            <input type="text" name="menuName" value="<c:out value='${oneMenu.menuName}' />" readonly>
        </td>
    </tr>
    <tr>
        <th>価格</th>
        <td>
            <input type="text" name="price" value="<c:out value='${oneMenu.price}' />" readonly>
        </td>
    </tr>
    <tr>
        <th>オーダー可</th>
        <td>
            <c:choose>
                <c:when test="${oneMenu.orderFlg == 1}">可</c:when>
                <c:when test="${oneMenu.orderFlg == 0}">不可</c:when>
            </c:choose>
            <input type="hidden" name="orderFlg" value="<c:out value='${oneMenu.orderFlg}' />">
        </td>
    </tr>
    <tr>
        <th>分類</th>
        <td><c:out value="${oneMenu.typeName}" /></td>
    </tr>
    <tr>
        <th>コメント</th>
        <td><c:out value="${oneMenu.detail}" /></td>
    </tr>
    <tr>
        <th colspan="2">
            <button type="submit" onclick="return confirm('本当に削除しますか？');">削除</button>
        </th>
    </tr>
</table>

<!-- hidden inputs -->
<input type="hidden" name="mode" value="13">
<input type="hidden" name="menuId" value="<c:out value='${oneMenu.menuId}' />">
<input type="hidden" name="typeId" value="<c:out value='${oneMenu.typeId}' />">

</form>

<br>

<div id="centerContents">
    <a href="MenuMentenanceSvl">一覧表示画面に戻る</a>
</div>

</body>
</html>
