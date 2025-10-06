<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8">
  <title>メニュー｜Italian Restaurant IDEALLE</title>

  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/test.css">

  <style>
    /* htmlとbodyを画面いっぱいに高さautoに */
		html, body {
  		height: auto;
  		margin: 0;
  		padding: 0;
		}

   /* bodyをflexコンテナにして縦方向に配置 */
        body {
        display: flex;
        flex-direction: column;
        min-height: 100vh; /* 画面の高さに合わせる */
        }
        
    /* ヘッダーのグローバルナビ */
    .global-nav a {
      color: #fff;
      text-decoration: none;
      transition: .3s;
    }

    .global-nav a:hover {
      text-decoration: underline;
      color: #ffffffcc;
    }

    .global-nav .active a {
      font-weight: bold;
      text-decoration: underline;
      color: #fff;
      cursor: default;
    }

    /* main */ 
    main {
      max-width: 1000px;
      margin: 0 auto;
      padding: 20px;
      flex: 1; /* 余ったスペースを伸ばす */
    }

    /* カテゴリナビ */
    .category-nav {
      display: flex;
      flex-wrap: wrap;
      gap: 8px 12px;
      margin: 0 0 20px;
      padding: 0;
      list-style: none;
    }
    .category-nav a {
      display: inline-block;
      padding: 6px 10px;
      border-radius: 16px;
      background: #f3f4f6;
      color: #333;
      text-decoration: none;
      font-size: .95em;
    }
    .category-nav a.active,
    .category-nav a:hover {
      background: #333;
      color: #fff;
    }

    /* 一品メニュー */
    .type-header {
      margin: 24px 0 8px;
      font-size: 1.2em;
      border-left: 4px solid #333;
      padding-left: 8px;
    }
    .menu-grid {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 14px;
    }
    .menu-card {
      border: 1px solid #e5e7eb;
      border-radius: 8px;
      padding: 12px;
      background: #fff;
    }
    .menu-name {
      font-weight: bold;
    }
    .menu-name a {
      color: inherit;
      text-decoration: none; /* メニュー名リンクの下線を消す */
    }
    .menu-name a:hover {
      text-decoration: none;
    }
    .menu-detail {
      color: #555;
      font-size: .92em;
      margin-top: 6px;
      min-height: 2.2em;
    }
    .menu-price {
      margin-top: 8px;
      font-weight: bold;
      color: #111;
    }

    /* コース表示 */
    .season-header {
      text-align: center;
      margin-bottom: 30px;
    }
    .course-list {
      display: flex;
      flex-wrap: wrap;
      gap: 20px;
      justify-content: space-between;
    }
    .course {
      position: relative;
      width: 100%;
      max-width: 320px;
      min-height: 200px;
      padding: 20px;
      box-sizing: border-box;
      color: #fff;
      background-size: cover;
      background-position: center;
      border-radius: 10px;
      box-shadow: 0 4px 12px rgba(0, 0, 0, .3);
      overflow: hidden;
    }
    .course::before {
      content: "";
      position: absolute;
      inset: 0;
      background: rgba(0, 0, 0, .5);
      z-index: 0;
    }
    .course h2,
    .course .price,
    .course .items,
    .course .more {
      position: relative;
      z-index: 1;
    }
    .course h2 a {
      color: inherit;
      text-decoration: underline; /* コースのリンクは下線表示 */
    }
    .course h2 a:hover {
      text-decoration: underline;
    }
    .course:nth-child(1) {
      background-image: url('${pageContext.request.contextPath}/images/5.jpg');
    }
    .course:nth-child(2) {
      background-image: url('${pageContext.request.contextPath}/images/8.jpg');
    }
    .course:nth-child(3) {
      background-image: url('${pageContext.request.contextPath}/images/6.jpg');
    }
    .course .more {
      display: inline-block;
      margin-top: 10px;
      padding: 6px 12px;
      background: rgba(255, 255, 255, .85);
      color: #333;
      border-radius: 4px;
      text-decoration: none;
      font-size: .9em;
    }
    .course .more:hover {
      background: #fff;
    }

    .notes {
      margin-top: 40px;
      font-size: .9em;
      color: #666;
    }

    @media (max-width: 768px) {
      .menu-grid {
        grid-template-columns: 1fr;
      }
      .course-list {
        flex-direction: column;
        align-items: center;
      }
      .course {
        max-width: 100%;
      }
    }
  </style>
</head>
<body>

<header>
  <div class="logo">Restaurant IDEALLE</div>
  <nav class="global-nav">
    <ul>
      <li><a href="${pageContext.request.contextPath}/home.jsp">ホーム</a></li>
      <li class="active"><a href="${pageContext.request.contextPath}/ShowMenuSvl">メニュー</a></li>
    </ul>
  </nav>
</header>

<main>
  <!-- メッセージ表示 -->
  <c:if test="${not empty msg}">
    <p style="color:#b91c1c; font-weight:bold;">${fn:escapeXml(msg)}</p>
  </c:if>

  <!-- 一品メニュー（ShowMenuSvl からの表示） -->
  <c:if test="${not empty menuList}">
    <section>
      <h1>一品メニュー<c:if test="${selectedCategory gt 0}">（${fn:escapeXml(selectedCategoryName)}）</c:if></h1>

      <!-- カテゴリ切替 -->
      <ul class="category-nav">
        <li><a class="${selectedCategory==0?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl">すべて</a></li>
        <li><a class="${selectedCategory==100?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=100">コース</a></li>
        <li><a class="${selectedCategory==200?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=200">前菜</a></li>
        <li><a class="${selectedCategory==210?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=210">スープ</a></li>
        <li><a class="${selectedCategory==220?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=220">パスタ</a></li>
        <li><a class="${selectedCategory==300?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=300">肉料理</a></li>
        <li><a class="${selectedCategory==310?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=310">魚料理</a></li>
        <li><a class="${selectedCategory==400?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=400">デザート</a></li>      
        <li><a class="${selectedCategory==700?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=700">ワイン</a></li>
        <li><a class="${selectedCategory==710?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=710">アルコール類</a></li>
        <li><a class="${selectedCategory==720?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=720">ソフトドリンク類</a></li>
        <li><a class="${selectedCategory==900?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=900">その他</a></li>
      </ul>

      <!-- 型名ごとにまとめて表示 -->
      <c:set var="currentType" value="" />
      <c:forEach var="m" items="${menuList}">
        <c:if test="${currentType ne m.typeName}">
          <c:if test="${not empty currentType}">
            </div>
          </c:if>
          <h2 class="type-header">${fn:escapeXml(m.typeName)}</h2>
          <div class="menu-grid">
          <c:set var="currentType" value="${m.typeName}" />
        </c:if>

        <div class="menu-card">
          <div class="menu-name">
            <c:choose>
              <c:when test="${selectedCategory == 100}">
                <c:set var="courseHref" value="" />                
                <c:choose>
                  <c:when test="${fn:startsWith(m.menuName, 'A')}"><c:set var="courseHref" value='${pageContext.request.contextPath}/cource1.jsp' /></c:when>
                  <c:when test="${fn:startsWith(m.menuName, 'B')}"><c:set var="courseHref" value='${pageContext.request.contextPath}/cource2.jsp' /></c:when>
                  <c:when test="${fn:startsWith(m.menuName, 'C')}"><c:set var="courseHref" value='${pageContext.request.contextPath}/cource3.jsp' /></c:when>
                </c:choose>
                <c:choose>
                  <c:when test="${not empty courseHref}">
                    <a href="${courseHref}">${fn:escapeXml(m.menuName)}</a>
                  </c:when>
                  <c:otherwise>
                    ${fn:escapeXml(m.menuName)}
                  </c:otherwise>
                </c:choose>
              </c:when>
              <c:otherwise>${fn:escapeXml(m.menuName)}</c:otherwise>
            </c:choose>
          </div>
          <div class="menu-detail">
            <c:out value="${m.detail}" default=""/>
          </div>
          <div class="menu-price">
            ¥<fmt:formatNumber value="${m.price}" type="number" />
          </div>
        </div>
      </c:forEach>
      <c:if test="${not empty currentType}">
        </div>
      </c:if>
    </section>
  </c:if>

  <!-- 既存のコース表示（menuList が無い・空のとき表示） -->
  <c:if test="${empty menuList}">
  	<section>
    <h1>一品メニュー<c:if test="${selectedCategory gt 0}">（${fn:escapeXml(selectedCategoryName)}）</c:if></h1>
     <!-- カテゴリ切替 -->
      <ul class="category-nav">
        <li><a class="${selectedCategory==0?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl">すべて</a></li>
        <li><a class="${selectedCategory==100?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=100">コース</a></li>
        <li><a class="${selectedCategory==200?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=200">前菜</a></li>
        <li><a class="${selectedCategory==210?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=210">スープ</a></li>
        <li><a class="${selectedCategory==220?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=220">パスタ</a></li>
        <li><a class="${selectedCategory==300?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=300">肉料理</a></li>
        <li><a class="${selectedCategory==310?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=310">魚料理</a></li>
        <li><a class="${selectedCategory==400?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=400">デザート</a></li>      
        <li><a class="${selectedCategory==700?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=700">ワイン</a></li>
        <li><a class="${selectedCategory==710?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=710">アルコール類</a></li>
        <li><a class="${selectedCategory==720?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=720">ソフトドリンク類</a></li>
        <li><a class="${selectedCategory==900?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=900">その他</a></li>
      </ul>
    
    <p style="margin-top:20px; font-size:1.1em; color:#666;">
      現在、取り扱い商品がございません。
    </p>
    <br>
    <br>
  </section>

    <p class="notes">
      ※当店では食材の安全性にこだわり、新鮮な食材を使用しております。<br>
      ※季節や仕入れの状況によりメニューが変わる場合がございます。あらかじめご了承ください。
    </p>
  </c:if>
</main>

<footer>
  <p>© Restaurant IDEALLE</p>
</footer>

</body>
</html>
