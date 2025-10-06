<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
  <meta charset="UTF-8" />
  <title>Italian Restaurant IDEALLE</title>

  <!-- Google Fonts -->
  <link href="https://fonts.googleapis.com/css2?family=Baloo+2&display=swap" rel="stylesheet" />
  <link href="https://fonts.googleapis.com/css2?family=Open+Sans&display=swap" rel="stylesheet" />

  <!-- slick CSS -->
  <link rel="stylesheet" type="text/css" href="https://cdn.jsdelivr.net/npm/slick-carousel@1.8.1/slick/slick.css" />
  <link rel="stylesheet" type="text/css" href="https://cdn.jsdelivr.net/npm/slick-carousel@1.8.1/slick/slick-theme.css" />

  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    html, body { height: 100%; font-family: 'Helvetica Neue', Arial, sans-serif; color: #f0f0e8; position: relative; overflow-x: hidden; }
    .background-slick { position: fixed; top: 0; left: 0; width: 100%; height: 100%; z-index: -1; }
    .background-slick img { width: 100%; height: 100vh; object-fit: cover; }
    #center-logo { position: fixed; top: 50%; left: 50%; transform: translate(-50%, -50%); font-size: 3.5em; font-family: 'Georgia', serif; color: #ffffff; text-shadow: 2px 2px 8px rgba(0,0,0,0.7); opacity: 0; transition: opacity 2s ease-in-out; z-index: 10; pointer-events: none; }
    #center-logo.show { opacity: 1; }
    #button-container { position: fixed; top: 25px; right: 30px; display: flex; gap: 22px; z-index: 20; }
    #button-container a { font-family: 'Open Sans', sans-serif; font-weight: 600; font-size: 1rem; color: #f3f1e7; text-decoration: none; padding: 12px 36px; border: 2px solid #f3f1e7; border-radius: 6px; background: rgba(20, 20, 20, 0.6); box-shadow: inset 0 0 5px rgba(255, 255, 255, 0.1); transition: background-color 0.4s ease, color 0.4s ease, box-shadow 0.4s ease, transform 0.25s ease; user-select: none; letter-spacing: 0.05em; }
    #button-container a:hover, #button-container a:focus { background: linear-gradient(135deg, #a2b89c, #718763); color: #1b2b14; box-shadow: 0 4px 15px rgba(113, 135, 99, 0.9), inset 0 0 10px rgba(255, 255, 255, 0.25); transform: translateY(-4px); outline: none; }
    #button-container a:active, #button-container a:focus { background: #ffffff !important; color: #1b2b14 !important; border-color: #ffffff !important; box-shadow: 0 0 15px #ffffff !important; outline: none; transform: none !important; }
    #menu-button { position: fixed; top: calc(50% + 70px); left: 50%; transform: translateX(-50%); padding: 14px 44px; font-family: 'Georgia', serif; font-weight: 600; font-size: 1.3rem; color: #3c2f10; background: #d7c9a7; border: 2.5px solid #d7c9a7; border-radius: 30px; box-shadow: 0 0 20px #d7c9a7, inset 0 0 15px #fff; cursor: pointer; transition: background-color 0.4s ease, color 0.4s ease, box-shadow 0.4s ease, transform 0.25s ease; z-index: 20; user-select: none; letter-spacing: 0.06em; text-decoration: none; opacity: 1 !important; }
    #menu-button:hover, #menu-button:focus { background: #d7c9a7; color: #3c2f10; box-shadow: 0 0 20px #d7c9a7, inset 0 0 15px #fff; outline: none; }
    #menu-button:active { background: linear-gradient(135deg, #FFD700, #B8860B); color: #4B2E00; border-color: #FFD700; box-shadow: 0 0 15px #FFD700; outline: none; transform: translateX(-50%); }
    #course-button { position: fixed; top: calc(50% + 130px); left: 50%; transform: translateX(-50%); padding: 14px 44px; font-family: 'Georgia', serif; font-weight: 600; font-size: 1.3rem; color: #3c2f10; background: #d7c9a7; border: 2.5px solid #d7c9a7; border-radius: 30px; box-shadow: 0 0 20px #d7c9a7, inset 0 0 15px #fff; cursor: pointer; transition: background-color 0.4s ease, color 0.4s ease, box-shadow 0.4s ease, transform 0.25s ease; z-index: 20; user-select: none; letter-spacing: 0.06em; text-decoration: none; opacity: 1 !important; }
    #course-button:hover, #course-button:focus { background: #d7c9a7; color: #3c2f10; box-shadow: 0 0 20px #d7c9a7, inset 0 0 15px #fff; outline: none; }
    #course-button:active { background: linear-gradient(135deg, #FFD700, #B8860B); color: #4B2E00; border-color: #FFD700; box-shadow: 0 0 15px #FFD700; outline: none; transform: translateX(-50%); }
    #admin-login-float { position: fixed; bottom: 10px; left: 10px; width: 60px; height: 60px; z-index: 30; display: flex; align-items: center; justify-content: center; background-color: rgba(20, 20, 20, 0.6); border-radius: 50%; border: 2px solid #f3f1e7; color: #f3f1e7; font-size: 1.6em; cursor: pointer; opacity: 0.2; pointer-events: auto; transition: opacity 0.4s ease; }
    body.show-admin #admin-login-float { opacity: 1; }
    @media (max-width: 480px) {
      #button-container { flex-direction: column; top: 15px; right: 15px; gap: 15px; }
      #button-container a { padding: 10px 24px; font-size: 0.95rem; text-align: center; }
      #menu-button { top: calc(50% + 80px); font-size: 1.1rem; padding: 12px 30px; }
    }
  </style>
</head>
<body>

  <!-- 背景スライダー -->
  <div class="background-slick">
    <div><img src="<c:url value='/images/1.jpg'/>" alt="背景画像" /></div>
    <div><img src="<c:url value='/images/2.jpg'/>" alt="背景画像" /></div>
    <div><img src="<c:url value='/images/3.jpg'/>" alt="背景画像" /></div>
  </div>

  <!-- ロゴ -->
  <div id="center-logo">Restaurante IDEALLE</div>

  <!-- 右上ボタン -->
  <div id="button-container">
    <a href="<c:url value='/userInsert.jsp'/>" aria-label="新規登録">新規登録</a>
    <a href="<c:url value='/userLogin.jsp'/>" aria-label="ログイン">ログイン</a>
  </div>

  <!-- メニューを見る（サーブレット経由） -->
  <a href="<c:url value='/ShowMenuSvl'/>" id="menu-button" aria-label="メニューを見る">メニューを見る</a>

  <!-- 管理者ログイン -->
  <a href="<c:url value='/adminLogin.jsp'/>" id="admin-login-float" title="管理者ログイン">🔒</a>

  <!-- jQuery / slick -->
  <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
  <script type="text/javascript" src="https://cdn.jsdelivr.net/npm/slick-carousel@1.8.1/slick/slick.min.js"></script>
  <script>
    $(function() {
      $('.background-slick').slick({
        dots: false, infinite: true, speed: 1000,
        slidesToShow: 1, slidesToScroll: 1,
        autoplay: true, autoplaySpeed: 4000,
        arrows: false, fade: true, pauseOnHover: false
      });
      setTimeout(function(){ $('#center-logo').addClass('show'); }, 100);
      $(document).mousemove(function(e) {
        const buffer = 60, h = $(window).height();
        if (e.pageX < buffer && e.pageY > h - buffer) $('body').addClass('show-admin');
        else $('body').removeClass('show-admin');
      });
    });
  </script>

</body>
</html>
