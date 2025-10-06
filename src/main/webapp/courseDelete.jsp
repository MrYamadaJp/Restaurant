<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>    
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>コースの削除確認</title>
<style>
table {
    margin: auto;
    border-collapse: collapse;
}
caption {
    color: #FF0000;
    font-size: 24px;
    margin-bottom: 10px;
}
th {
    text-align: left;
    background: #FFE5B4; 
    color: #4A4A4A;
    font-size: 16px;
    font-weight: bold;
    padding: 8px;
}
td {
    background: #FFF8E1; 
    color: #4A4A4A;
    font-size: 16px;
    padding: 8px;
}
body {
    background: #FFF8E1;
}
#warningMsg {
    color: red;
    font-weight: bold;
    margin-bottom: 10px;
    text-align: center;
}
</style>
</head>
<body>

<h1 style="text-align: center;">コース削除の確認</h1>

<p style="text-align: center;">以下のコースを本当に削除してもよろしいですか？</p>

<c:if test="${not empty msg}">
    <div id="warningMsg">
        <c:out value="${msg}" />
    </div>
</c:if>

<form id="deleteForm" method="post" action="CourseOperationSvl">
    <table border="1">
        <caption>コース詳細</caption>

        <tr><th>コース名</th><td><c:out value="${course.courseName}" /></td></tr>
        <tr><th>価格</th><td><c:out value="${course.price}" /> 円</td></tr>

        <tr>
            <th>オーダー可</th>
            <td>
                <c:choose>
                    <c:when test="${course.orderFlg == 1}">可</c:when>
                    <c:when test="${course.orderFlg == 0}">不可</c:when>
                    <c:otherwise>不明</c:otherwise>
                </c:choose>
            </td>
        </tr>

        <tr><th>コメント</th><td><c:out value="${course.detail}" /></td></tr>

        <tr><th>前菜</th><td><c:out value="${oneCourse[0].menuName}" /></td></tr>
        <tr><th>スープ</th><td><c:out value="${oneCourse[1].menuName}" /></td></tr>
        <tr><th>パスタ</th><td><c:out value="${oneCourse[2].menuName}" /></td></tr>
        <tr><th>肉料理</th><td><c:out value="${oneCourse[3].menuName}" /></td></tr>
        <tr><th>魚料理</th><td><c:out value="${oneCourse[4].menuName}" /></td></tr>
        <tr><th>デザート</th><td><c:out value="${oneCourse[5].menuName}" /></td></tr>

        <tr>
            <td colspan="2" style="text-align: center;">
                <input type="submit" value="削除する" style="color: red; font-weight: bold; padding: 8px 16px;" />
                <input type="button" value="キャンセル" onclick="history.back();" />
            </td>
        </tr>
    </table>

    <!-- 削除処理用 hidden -->
    <input type="hidden" name="mode" value="23">
    <input type="hidden" name="typeId" value="${course.typeId}">
    <input type="hidden" name="courseId" value="${course.courseId}">
</form>

<p style="text-align: center; margin-top: 20px;">
    <a href="MenuMentenanceSvl">一覧表示画面へ戻る</a>
</p>

</body>
</html>
