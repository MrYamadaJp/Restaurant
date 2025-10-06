<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>予約取消</title>
<style>
  body{font-family:sans-serif;margin:24px}
  .box{max-width:640px;margin:0 auto;border:1px solid #ddd;border-radius:8px;padding:20px}
  .row{display:flex;gap:12px;margin:6px 0}
  .row .label{width:140px;font-weight:bold}
  .actions{margin-top:16px;display:flex;gap:12px;justify-content:flex-end}
  .warn{color:#b00020;margin-bottom:12px}
  button,a{padding:8px 14px;text-decoration:none;border:1px solid #444;border-radius:6px;background:#f7f7f7}
  button:hover,a:hover{background:#eee}
</style>
</head>
<body>

  <c:if test="${empty reserve}">
    <p class="warn">予約情報が取得できませんでした。</p>
    <p><a href="<c:url value='/ReserveListSvl'/>">予約一覧に戻る</a></p>
  </c:if>

  <c:if test="${not empty reserve}">
    <div class="box">
      <h2>予約の取消</h2>
      <p class="warn">この操作は元に戻せません。内容を確認して実行してください。</p>

      <div class="row"><div class="label">予約番号</div><div>${reserve.rsvId}</div></div>
      <div class="row"><div class="label">日時</div>
        <div>
          ${reserve.rsvYy}/${reserve.rsvMm}/${reserve.rsvDd}
          &nbsp;
          <c:out value="${reserve.rsvHh < 10 ? '0' : ''}${reserve.rsvHh}"/>:
          <c:out value="${reserve.rsvMi < 10 ? '0' : ''}${reserve.rsvMi}"/>
        </div>
      </div>
      <div class="row"><div class="label">人数</div><div>${reserve.person} 名</div></div>
      <div class="row"><div class="label">コース</div>
        <div><c:out value="${empty reserve.courseName ? reserve.courseId : reserve.courseName}"/></div>
      </div>
      <div class="row"><div class="label">テーブル</div><div><c:out value="${reserve.tableName}"/></div></div>

      <form class="actions" action="<c:url value='/ReserveDeleteSvl'/>" method="post">
        <input type="hidden" name="rsvId" value="${reserve.rsvId}">
        <button type="submit" name="action" value="delete">削除する</button>
        <button type="submit" name="action" value="cancel">キャンセル</button>
      </form>
    </div>
  </c:if>

</body>
</html>

