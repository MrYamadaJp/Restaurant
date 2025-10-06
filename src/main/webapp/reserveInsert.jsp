<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <title>予約登録</title>
  <style>
    body{font-family:sans-serif;margin:24px}
    form{max-width:640px}
    .grid{display:grid;grid-template-columns:150px 1fr;gap:10px 12px;align-items:center}
    select,input,button{padding:8px;font-size:14px}
    .row-span{grid-column:1 / -1}
    .actions{margin-top:16px;display:flex;gap:12px}
    .err{color:#b00020;font-size:12px}
  </style>
</head>
<body>
  <!-- 未ログインならログイン画面へ -->
  <c:if test="${empty sessionScope.userInfo}">
    <c:redirect url="/userLogin.jsp"/>
  </c:if>

  <h1>予約登録</h1>予約可能時刻は17:00~22:00までです。(レストラン利用可能時間は予約時刻から２時間)

  <!-- バリデーションエラー表示 -->
  <c:if test="${not empty requestScope.errors}">
    <div class="err row-span">
      <ul>
        <c:forEach var="e" items="${errors}">
          <li><c:out value="${e}"/></li>
        </c:forEach>
      </ul>
    </div>
  </c:if>

  <!-- サーブレットの @WebServlet("/ReserveOperetionSvl") に合わせる -->
  <form id="rsvForm" method="post" action="<c:url value='/ReserveOperetionSvl'/>" accept-charset="UTF-8">
    <input type="hidden" name="op" value="insert">

    <!-- usrId をセッションから渡す -->
    <input type="hidden" name="usrId" value="${sessionScope.userInfo.usrId}" />

    <div class="grid">
      <label for="rsvYy">年</label>
      <div><select id="rsvYy" name="rsvYy"></select></div>

      <label for="rsvMm">月</label>
      <div><select id="rsvMm" name="rsvMm"></select></div>

      <label for="rsvDd">日</label>
      <div><select id="rsvDd" name="rsvDd"></select></div>

      <label for="rsvHh">時間</label>
      <div><select id="rsvHh" name="rsvHh"></select></div>

      <label for="rsvMi">分</label>
      <div><select id="rsvMi" name="rsvMi"></select></div>

      <label for="person">人数</label>
      <div><select id="person" name="person"></select></div>

      <label for="courseId">コース</label>
      <div>
        <select id="courseId" name="courseId" required>
          <option value="">-- コースを選択 --</option>
          <c:forEach var="cObj" items="${courseList}">
            <option value="${cObj.courseId}"
              <c:if test="${param.courseId == cObj.courseId}">selected</c:if>
            ><c:out value="${cObj.courseName}"/></option>
          </c:forEach>
        </select>
      </div>
    </div>

    <div class="actions">
      <button type="submit">予約を送信</button>
      <a href="<c:url value='/home.jsp'/>">ホーム画面に戻る</a>
    </div>

    <!-- 戻り用（任意） -->
    <input type="hidden" id="prevY" value="${param.rsvYy}">
    <input type="hidden" id="prevM" value="${param.rsvMm}">
    <input type="hidden" id="prevD" value="${param.rsvDd}">
    <input type="hidden" id="prevH" value="${param.rsvHh}">
    <input type="hidden" id="prevI" value="${param.rsvMi}">
    <input type="hidden" id="prevP" value="${param.person}">
  </form>

  <script>
    const pad2 = (n) => String(n).padStart(2, '0');
    const daysInMonth = (y, m) => new Date(y, m, 0).getDate();

    const yy = document.getElementById('rsvYy');
    const mm = document.getElementById('rsvMm');
    const dd = document.getElementById('rsvDd');
    const hh = document.getElementById('rsvHh');
    const mi = document.getElementById('rsvMi');
    const ps = document.getElementById('person');

    const prev = {
      y: document.getElementById('prevY').value,
      m: document.getElementById('prevM').value,
      d: document.getElementById('prevD').value,
      h: document.getElementById('prevH').value,
      i: document.getElementById('prevI').value,
      p: document.getElementById('prevP').value
    };

    const now = new Date();
    const thisYear = now.getFullYear();
    [thisYear, thisYear + 1].forEach(y => yy.add(new Option(String(y), y)));
    for (let m = 1; m <= 12; m++) mm.add(new Option(String(m), m));
    [17,18,19,20,21,22].forEach(h => hh.add(new Option(String(h), h))); // 22時を追加
    for (let n = 1; n <= 6; n++) ps.add(new Option(String(n), n));

    function refillDays() {
      const y = parseInt(yy.value, 10);
      const m = parseInt(mm.value, 10);
      dd.options.length = 0;
      for (let d = 1; d <= daysInMonth(y, m); d++) dd.add(new Option(String(d), d));
    }

    function refillMinutes() {
      mi.options.length = 0;
      if (hh.value === "22") {
        mi.add(new Option("00", "00")); // 22時は0分のみ
      } else {
        [0,15,30,45].forEach(i => mi.add(new Option(pad2(i), pad2(i))));
      }
    }

    yy.addEventListener('change', refillDays);
    mm.addEventListener('change', refillDays);
    hh.addEventListener('change', refillMinutes);

    // 初期値の設定
    yy.value = prev.y || thisYear;
    mm.value = prev.m || now.getMonth() + 1;
    refillDays();
    dd.value = prev.d || now.getDate();
    hh.value = prev.h || 18;
    refillMinutes(); // 時間に応じて分をセット
    mi.value = prev.i || '00';
    ps.value = prev.p || 2;
  </script>
</body>
</html>
