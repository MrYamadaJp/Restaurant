<%@ page contentType="text/html;charset=UTF-8" language="java" %> <%-- ページのコンテンツタイプをUTF-8のHTMLに設定 --%>
<!DOCTYPE html> <%-- HTML5の宣言 --%>
<html lang="ja"> <%-- ページの言語を日本語に指定 --%>
<head>
    <meta charset="UTF-8"> <%-- 文字エンコーディングをUTF-8に設定（日本語文字化け防止） --%>
    <title>Cコース「Fish」 | Restaurant IDEALLE</title> <%-- ブラウザのタブに表示されるタイトル --%>

    <%-- 外部CSSの読み込み（パスはJSPのコンテキストルートを基準） --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/test.css">

    <style>
        /* ----------------------------
           ナビゲーションの共通スタイル
        ---------------------------- */
        .global-nav a {
            color: #fff; /* 白文字 */
            text-decoration: none;
            transition: color 0.3s ease, text-decoration 0.3s ease; /* ホバー時の滑らかな変化 */
            cursor: pointer;
        }

        .global-nav a:hover {
            text-decoration: underline;
            color: #ffffffcc; /* 少し透明度のある白に変化 */
        }

        .global-nav .active a {
            font-weight: normal;
            text-decoration: none;
        }

        .global-nav .active a:hover {
            text-decoration: underline;
        }

        .global-nav .course-name {
            color: #fff;
            font-weight: bold;
            text-decoration: underline;
            cursor: default;
            padding-left: 10px;
            user-select: none; /* テキスト選択不可 */
        }

        /* ----------------------------
           メイン全体レイアウト
        ---------------------------- */
        .course-page {
            max-width: 1000px;   /* 横幅制限 */
            margin: 0 auto;      /* 中央揃え */
            padding: 20px;       /* コンテンツの内側余白 */
        }

        .course-header {
            text-align: center;
            margin-bottom: 20px;
        }

        .course-header h1 {
            margin: 0;
            font-size: 2em; /* 見出しサイズ */
        }

        .course-header .price {
            font-size: 1.2em;
            color: #666; /* やや薄めのグレー */
        }

        /* ----------------------------
           画像とコース内容の横並び表示
        ---------------------------- */
        .course-content {
            display: flex;         /* 横並びにするためのFlexbox */
            gap: 30px;             /* 要素間の隙間 */
            align-items: flex-start;
            flex-wrap: wrap;       /* 狭い画面では折り返し */
        }

        /* 左側：画像エリア */
        .image-wrapper {
            flex: 0 0 300px;       /* 幅を固定（縮まない） */
        }

        .image-wrapper img {
            width: 100%;           /* 画像を枠いっぱいに表示 */
            height: auto;
            display: block;
        }

        /* 右側：コースの詳細内容 */
        .details {
            flex: 1 1 0;           /* 残りのスペースを使用 */
        }

        /* 各料理項目のスタイル */
        .course {
            background-color: transparent !important;
            padding: 0 !important;
            border: none !important;
            margin-bottom: 20px;
        }

        .course h2 {
            margin-bottom: 8px;
            border-bottom: 1px solid #ddd;
            padding-bottom: 4px;
            font-size: 1.4em;
        }

        .course ul {
            margin: 0;
            padding-left: 20px; /* リストの左余白 */
        }

        /* 補足情報（注意書き） */
        .notes {
            margin-top: 20px;
            font-size: 0.9em;
            color: #888; /* 補足情報らしく薄めの色 */
        }

        /* メニューへのリンク */
        .info-links {
            margin-top: 20px;
        }

        .info-links a {
            color: #336699; /* リンクカラー */
            text-decoration: none;
        }

        .info-links a:hover {
            text-decoration: underline;
        }

        /* ----------------------------
           レスポンシブ対応（スマホ等）
        ---------------------------- */
        @media (max-width: 768px) {
            .course-content {
                flex-direction: column; /* 横並び→縦並びに変更 */
            }

            .image-wrapper, .details {
                width: 100%; /* フル幅で表示 */
            }
        }
    </style>
</head>

<body>

<!-- ===== ヘッダーとナビゲーション ===== -->
<header>
    <div class="logo">Restaurant IDEALLE</div>
    <nav class="global-nav">
        <ul>
            <li><a href="${pageContext.request.contextPath}/home.jsp">ホーム</a></li> <%-- トップページへのリンク --%>
             <li><a class="${selectedCategory==100?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=100">コース</a></li> <%-- コース一覧ページ --%>
            <li class="course-name">Cコース「Fish」</li> <%-- 現在表示中のコース名（非リンク） --%>
        </ul>
    </nav>
</header>

<!-- ===== メインコンテンツ開始 ===== -->
<main>
    <div class="course-page">

        <!-- コース名と価格表示 -->
        <div class="course-header">
            <h1>Cコース「Fish」</h1>
            <p class="price">9,000 円 (消費税・サービス料込)</p>
        </div>

        <!-- コースの内容表示 -->
        <div class="course-content">

            <!-- 左側：料理写真 -->
            <div class="image-wrapper">
                <img src="${pageContext.request.contextPath}/images/6.jpg" alt="スペシャルコース秋の画像">
            </div>

            <!-- 右側：料理説明 -->
            <div class="details">

                <!-- スープ -->
                <section class="course">
                    <h2>スープ</h2>
                    <p>カリブ海風クラムチャウダー</p>
                </section>

                <!-- 前菜 -->
                <section class="course">
                    <h2>前菜</h2>
                    <p>オマールエビのサラダ</p>
                </section>

                <!-- メイン（選択式） -->
                <section class="course">
                    <h2>メインディッシュ(選択式)</h2>
                    <ul>
                        <li>鯛のソワレ</li>
                        <li>伊勢海老のロースト</li>
                    </ul>
                </section>

                <!-- デザート -->
                <section class="course">
                    <h2>デザート (選択式)</h2>
                    <ul>
                        <li>ガトーショコラ</li>
                        <li>抹茶アイスクリーム</li>
                    </ul>
                </section>

                <!-- パン -->
                <section class="course">
                    <h2>パン</h2>
                    <p>焼き立てパン食べ放題</p>
                </section>

                <!-- 食後の飲み物 -->
                <section class="course">
                    <h2>食後の飲み物</h2>
                    <p>コーヒー または 紅茶</p>
                </section>

                <!-- 注意書き -->
                <div class="notes">
                    <ul>
                        <li>※ 表示価格は税込みです。</li>
                        <li>※ 料理の内容・提供時間は店舗によって異なる場合があります。</li>
                    </ul>
                </div>
                </div> <!-- /.course-content -->
    			</div> <!-- /.course-page -->

                <!-- メニュー一覧へ戻るリンク -->
                <div class="info-links">
                    <p><a href="${pageContext.request.contextPath}/ShowMenuSvl">▶ 公式メニューを見る</a></p>
                </div>
            </div> <!-- /.details -->

        
</main>

<!-- ===== フッター ===== -->
<footer>
    <p>© Restaurant IDEALLE</p>
</footer>

</body>
</html>
