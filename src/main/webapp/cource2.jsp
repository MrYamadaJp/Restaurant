<%@ page contentType="text/html;charset=UTF-8" language="java" %> <%-- JSPファイルとして、文字エンコーディングをUTF-8に設定 --%>
<!DOCTYPE html>
<html lang="ja"> <%-- HTML5宣言 + 日本語設定 --%>
<head>
    <meta charset="UTF-8"> <%-- HTMLの文字エンコーディング --%>
    <title>Bコース「Chicken」 | Restaurant IDEALLE</title> <%-- ページタイトル --%>

    <%-- 共通CSSファイルの読み込み（パスはJSPコンテキストに合わせて動的に） --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/test.css">

    <style>
        /* ========== ナビゲーション共通スタイル ========== */
        .global-nav a {
            color: #fff;
            text-decoration: none;
            transition: color 0.3s ease, text-decoration 0.3s ease;
            cursor: pointer;
        }

        .global-nav a:hover {
            text-decoration: underline;
            color: #ffffffcc;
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
            user-select: none;
        }

        /* ========== メインレイアウト全体 ========== */
        .course-page {
            max-width: 1000px;         /* コンテンツ幅を中央寄せで制限 */
            margin: 0 auto;            /* 左右中央寄せ */
            padding: 20px;             /* 内側余白 */
        }

        .course-header {
            text-align: center;        /* 中央揃え */
            margin-bottom: 20px;
        }

        .course-header h1 {
            margin: 0;
            font-size: 2em;
        }

        .course-header .price {
            font-size: 1.2em;
            color: #666;               /* 少し薄めの色で補足表示 */
        }

        /* ========== 画像と説明の横並びエリア ========== */
        .course-content {
            display: flex;             /* 横並び */
            gap: 30px;                 /* 要素間の余白 */
            align-items: flex-start;
            flex-wrap: wrap;           /* 画面が狭い場合は折り返し */
        }

        /* 左側：料理の写真エリア */
        .image-wrapper {
            flex: 0 0 300px;           /* 幅固定（300px） */
        }

        .image-wrapper img {
            width: 100%;               /* コンテナいっぱいに広げる */
            height: auto;
            display: block;
        }

        /* 右側：料理内容説明エリア */
        .details {
            flex: 1 1 0;               /* 残りのスペースを占有 */
        }

        /* 各コース項目の共通スタイル */
        .course {
            background-color: transparent !important;
            padding: 0 !important;
            border: none !important;
            margin-bottom: 20px;       /* 下の要素との間隔 */
        }

        .course h2 {
            margin-bottom: 8px;
            border-bottom: 1px solid #ddd;
            padding-bottom: 4px;
            font-size: 1.4em;
        }

        .course ul {
            margin: 0;
            padding-left: 20px;
        }

        /* 注意書きのエリア */
        .notes {
            margin-top: 20px;
            font-size: 0.9em;
            color: #888;               /* 補足情報なので薄めの色 */
        }

        /* メニュー一覧へ戻るリンク */
        .info-links {
            margin-top: 20px;
        }

        .info-links a {
            color: #336699;
            text-decoration: none;
        }

        .info-links a:hover {
            text-decoration: underline;
        }

        /* ========== レスポンシブ対応（スマホ等） ========== */
        @media (max-width: 768px) {
            .course-content {
                flex-direction: column; /* 縦並びに変更 */
            }

            .image-wrapper, .details {
                width: 100%;            /* 両方フル幅に */
            }
        }
    </style>
</head>

<body>
<!-- ===== ヘッダー・ナビゲーション ===== -->
<header>
    <div class="logo">Restaurant IDEALLE</div>
    <nav class="global-nav">
        <ul>
            <li><a href="${pageContext.request.contextPath}/home.jsp">ホーム</a></li> <!-- トップページへ戻る -->
               <li><a class="${selectedCategory==100?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=100">コース</a></li> <!-- 現在の親カテゴリ -->
            <li class="course-name">Bコース「Chicken」</li> <!-- 現在表示中のコース名（リンクではない） -->
        </ul>
    </nav>
</header>

<!-- ===== メインコンテンツ ===== -->
<main>
    <div class="course-page">
        
        <!-- コース名と価格 -->
        <div class="course-header">
            <h1>Bコース「Chicken」</h1>
            <p class="price">10,000 円 (消費税・サービス料込)</p>
        </div>

        <!-- 画像と内容エリア -->
        <div class="course-content">
            <!-- 左側：料理イメージ -->
            <div class="image-wrapper">
                <img src="${pageContext.request.contextPath}/images/8.jpg" alt="チキンの画像">
            </div>

            <!-- 右側：コース内容 -->
            <div class="details">

                <!-- スープ -->
                <section class="course">
                    <h2>スープ</h2>
                    <p>オニオンスープ</p>
                </section>

                <!-- 前菜 -->
                <section class="course">
                    <h2>前菜</h2>
                    <p>オマールエビのサラダ</p>
                </section>

                <!-- メインディッシュ -->
                <section class="course">
                    <h2>メインディッシュ (選択式)</h2>
                    <ul>
                        <li>鴨肉のソテー</li>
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

                <!-- ドリンク -->
                <section class="course">
                    <h2>食後の飲み物</h2>
                    <p>コーヒー または 紅茶</p>
                </section>

                <!-- 注意事項 -->
                <div class="notes">
                    <ul>
                        <li>※ 表示価格は税込みです。</li>
                        <li>※ 料理の内容・提供時間は店舗によって異なる場合があります。</li>
                    </ul>
                </div>
        </div> <!-- /.details -->
        </div> <!-- /.course-content -->

                <!-- メニュー一覧に戻るリンク -->
                <div class="info-links">
                 <p><a href="${pageContext.request.contextPath}/ShowMenuSvl">▶ 公式メニューを見る</a></p>
                </div>

            

    </div> <!-- /.course-page -->
</main>

<!-- ===== フッター部分 ===== -->
<footer>
    <p>© Restaurant IDEALLE</p>
</footer>

</body>
</html>
