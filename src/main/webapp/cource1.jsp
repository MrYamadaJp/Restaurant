<%@ page contentType="text/html;charset=UTF-8" language="java"%>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <title>Aコース「Beaf」 | Restaurant IDEALLE</title>
    
    <!-- 外部CSSファイルの読み込み -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/test.css">
    
    <!-- このページ固有のスタイル定義 -->
    <style>
        /* ナビゲーションリンクの基本スタイル */
        .global-nav a {
            color: #fff;
            text-decoration: none;
            transition: color 0.3s ease, text-decoration 0.3s ease;
            cursor: pointer;
        }

        /* ホバー時は色を少し薄くして視覚的フィードバック */
        .global-nav a:hover {
            text-decoration: underline;
            color: #ffffffcc;
        }

        /* アクティブ状態のリンクは強調しない（通常表示） */
        .global-nav .active a {
            font-weight: normal;
            text-decoration: none;
        }

        .global-nav .active a:hover {
            text-decoration: underline;
        }

        /* 現在のコース名表示部分を装飾（下線＋固定表示） */
        .global-nav .course-name {
            color: #fff;
            font-weight: bold;
            text-decoration: underline;
            cursor: default;
            padding-left: 10px;
            user-select: none;
        }

        /* コース用の共通レイアウトを無効化（リセット） */
        .course {
            background-color: transparent !important;
            padding: 0 !important;
            border: none !important;
        }

        /* --- レイアウト全体の基本構造 --- */
        .course-page {
            max-width: 1000px;
            margin: 0 auto;
            padding: 20px;
        }

        /* ヘッダー部分の整形 */
        .course-header {
            text-align: center;
            margin-bottom: 20px;
        }

        .course-header h1 {
            margin: 0;
            font-size: 2em;
        }

        .course-header .price {
            font-size: 1.2em;
            color: #666;
        }

        /* コンテンツ本体（画像と説明）のレイアウト設定 */
        .course-content {
            display: flex;
            gap: 30px;
            align-items: flex-start;
            flex-wrap: wrap;
        }

        /* 左側の画像部分：幅は固定で縮まない */
        .course-content .image-wrapper {
            flex: 0 0 300px;
        }

        .course-content .image-wrapper img {
            width: 100%;
            height: auto;
            display: block;
        }

        /* 右側のテキスト（料理説明）エリア */
        .course-content .details {
            flex: 1 1 0;
        }

        /* 各セクション（スープ、前菜など）に余白を設ける */
        .details section {
            margin-bottom: 20px;
        }

        .details section h2 {
            margin-bottom: 8px;
            border-bottom: 1px solid #ddd;
            padding-bottom: 4px;
            font-size: 1.4em;
        }

        .details section ul {
            margin: 0;
            padding-left: 20px;
        }

        /* 他のコースメニューへのリンク領域 */
        .other-courses {
            margin-top: 30px;
            border-top: 1px solid #ccc;
            padding-top: 20px;
        }

        .other-courses a {
            margin-right: 20px;
            color: #336699;
            text-decoration: none;
        }

        .other-courses a:hover {
            text-decoration: underline;
        }

        /* 注意書きのスタイル */
        .notes {
            margin-top: 20px;
            font-size: 0.9em;
            color: #888;
        }

        /* --- レスポンシブ対応：タブレット・スマホ用調整 --- */
        @media (max-width: 768px) {
            .course-content {
                flex-direction: column;
            }

            .course-content .image-wrapper,
            .course-content .details {
                width: 100%;
            }
        }
    </style>
</head>
<body>

<!-- ヘッダー・ナビゲーション -->
<header>
    <div class="logo">Restaurant IDEALLE</div>
    <nav class="global-nav">
        <ul>
            <!-- ホームへのリンク -->
            <li><a href="${pageContext.request.contextPath}/home.jsp">ホーム</a></li>

            <!-- コースメニュー（選択中） -->
            <li class="active">
                         <a class="${selectedCategory==100?'active':''}" href="${pageContext.request.contextPath}/ShowMenuSvl?categoryCode=100">コース</a><!-- 現在の親カテゴリ -->
            </li>

            <!-- 現在表示中のコース名（リンクではなく表示のみ） -->
            <li class="course-name">Aコース「Beef」</li>
        </ul>
    </nav>
</header>

<!-- メインコンテンツ -->
<main>
    <div class="course-page">

        <!-- コース名と価格 -->
        <div class="course-header">
            <h1>Aコース「Beef」</h1>
            <p class="price">12,000 円 (消費税・サービス料込)</p>
        </div>

        <!-- 画像と説明の2カラム構成 -->
        <div class="course-content">
            
            <!-- 左側：コースイメージ画像 -->
            <div class="image-wrapper">
                <img src="${pageContext.request.contextPath}/images/5.jpg" alt="コースイメージ">
            </div>

            <!-- 右側：各料理の詳細情報 -->
            <div class="details">

                <!-- 各料理セクションごとに区切り -->
                <section class="course">
                    <h2>スープ</h2>
                    <p>オニオングラタンスープ</p>
                </section>

                <section class="course">
                    <h2>前菜</h2>
                    <p>オマールエビのサラダ</p>
                </section>

                <section class="course">
                    <h2>メインディッシュ</h2>
                    <ul>
                        <li>和牛のサーロインステーキ</li>
                    </ul>
                </section>

                <section class="course">
                    <h2>デザート (選択式)</h2>
                    <ul>
                        <li>ガトーショコラ</li>
                        <li>抹茶アイスクリーム</li>
                    </ul>
                </section>

                <section class="course">
                    <h2>パン</h2>
                    <p>焼き立てパン食べ放題</p>
                </section>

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

            </div> <!-- /.details -->
        </div> <!-- /.course-content -->

        <!-- 他ページへのリンク（戻る用） -->
        <div class="info-links">
            <p>
           <a href="${pageContext.request.contextPath}/ShowMenuSvl">▶ 公式メニューを見る</a>
            </p>
        </div>

    </div> <!-- /.course-page -->
</main>

<!-- フッター -->
<footer>
    <p>© Restaurant IDEALLE</p>
</footer>

</body>
</html>