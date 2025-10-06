<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>    
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>コースの更新</title>
<style>
/* 全体背景とフォント設定 */
body {
    background-color: #F5F0FF; /* 薄いラベンダー色 */
    font-family: "Hiragino Kaku Gothic ProN", Meiryo, sans-serif;
    margin: 20px;
    color: #333;
}

/* 見出し */
h1 {
    text-align: center;
    color: #7D5BA6; /* 深めの紫 */
    margin-bottom: 30px;
}

/* テーブルスタイル */
table {
    margin: auto;
    border-collapse: collapse;
    width: 90%;
    max-width: 800px;
    box-shadow: 0 0 10px rgba(125, 91, 166, 0.2); /* 紫の影 */
}

/* 表のセル */
th, td {
    padding: 12px;
    border: 1px solid #D3C2E0;
    font-size: 16px;
}

th {
    background-color: #E9D8FD; /* 少し濃いラベンダー */
    text-align: left;
    width: 30%;
    vertical-align: top;
    color: #4B3B71;
}

td {
    background-color: #FFFFFF;
}

/* 入力項目 */
input[type="text"],
textarea,
select {
    width: 90%;
    padding: 8px;
    font-size: 14px;
    box-sizing: border-box;
    border: 1px solid #C4B0E2;
    border-radius: 4px;
}

/* テキストエリア */
textarea {
    resize: vertical;
}

/* ラジオボタンのラベル間隔 */
td label {
    margin-right: 20px;
}

/* ボタンのエリア */
#button {
    text-align: center;
    padding-top: 20px;
}

input[type="submit"],
input[type="reset"] {
    font-size: 16px;
    padding: 8px 20px;
    margin: 0 10px;
    cursor: pointer;
    border: none;
    border-radius: 5px;
    background-color: #BFA2DB; /* 優しい薄紫 */
    color: #fff;
    transition: background-color 0.3s ease;
}

input[type="submit"]:hover,
input[type="reset"]:hover {
    background-color: #9F79C3; /* ホバー時は少し濃い紫に */
}

/* エラーメッセージのスタイル */
div[style*="color:red"] {
    text-align: center;
    font-size: 16px;
    color: #D8000C;
}

/* 必須入力マークの色 */
#noticeColor {
    color: #A020F0; /* 紫系 */
    font-weight: bold;
}

/* スマホ対応（レスポンシブ） */
@media screen and (max-width: 600px) {
    table, th, td {
        font-size: 14px;
    }

    input[type="text"],
    textarea,
    select {
        width: 100%;
    }

    input[type="submit"],
    input[type="reset"] {
        width: 100%;
        margin-top: 10px;
    }
}
</style>

<script>
function dataCheck(obj) {
    var msg = "";

    // 全角数字 → 半角数字変換
    function zenkakuToHankaku(str) {
        return str.replace(/[０-９]/g, function(s)
                 {return String.fromCharCode(s.charCodeAt(0) - 0xFEE0);});
    }

    // コース名チェック
    if (obj.courseName.value.trim().length === 0) {
        msg += "コース名を入力してください。\n";
    }

    // 価格チェック
    var priceValue = zenkakuToHankaku(obj.price.value.trim());
    if (!priceValue.match(/^[0-9]+$/)) {
        msg += "価格を数値で入力してください。\n";
    } else {
        obj.price.value = priceValue;
    }

    // オーダー可否チェック
    var flagChecked = false;
    if (obj.orderFlg) {
        if (obj.orderFlg.length === undefined) {
            // ラジオボタンが1つしかない場合（可能性低いですが念のため）
            flagChecked = obj.orderFlg.checked;
        } else {
            for (var i = 0; i < obj.orderFlg.length; i++) {
                if (obj.orderFlg[i].checked) {
                    flagChecked = true;
                    break;
                }
            }
        }
    }
    if (!flagChecked) {
        msg += "オーダー可否を選択してください。\n";
    }

    if (msg.length > 0) {
        alert(msg);
        return false; // 送信中止
    }

    return true; // 送信OK
} 
</script>
  
</head>
<body>
    <h1>コース情報を更新</h1>    
    <c:if test="${not empty msg}">
        <div style="color:red; font-weight:bold; margin-bottom: 10px;">
            <c:out value="${msg}" />
        </div>
    </c:if>
    <form id="frm1" name="frm1" method="post" action="CourseOperationSvl" onsubmit="return dataCheck(this);">
        <table>            
            <tr>
                <th>コース名</th>
                <td>
                    <input type="text" name="courseName" size="30" maxlength="30" style="ime-mode: active;"
                     value="${empty course.courseName ? '' : course.courseName}">
                </td>                
            </tr>  
                              
            <tr>
                <th>価格</th>
                <td>
                    <input type="text" name="price" size="6" maxlength="6" style="ime-mode: inactive;"
                     value="${empty course.price ? '' : course.price}">
                </td>                
            </tr>
            
            <tr>
                <th>オーダー可</th>
                <td>
                    <input type="radio" id="orderYes" name="orderFlg" value="1"
                        <c:if test="${course.orderFlg != null && course.orderFlg == 1}">checked</c:if>>
                    <label for="orderYes">可</label>

                    <input type="radio" id="orderNo" name="orderFlg" value="0"
                        <c:if test="${course.orderFlg != null && course.orderFlg == 0}">checked</c:if>>
                    <label for="orderNo">不可</label>
                </td>
            </tr>
            
            <tr>
                <th>コメント</th>
                <td>
                    <textarea name="detail" cols="30" rows="4" style="ime-mode: active;">${empty course.detail ? '' : course.detail}</textarea>
                </td>                
            </tr>
            
            <!-- セレクトボックス群 -->
            <c:forEach var="list" items="${typeMenuList}">	 
			    <c:if test="${not empty list}">
			        <c:set var="firstItem" value="${list[0]}" /><!-- 分類の名前用 -->
			        
			        <c:choose>
			            <c:when test="${firstItem.typeId == 200}">
			                <c:set var="idName" value="appetizerId" />
			            </c:when>
			            <c:when test="${firstItem.typeId == 210}">
			                <c:set var="idName" value="soupId" />
			            </c:when>
			            <c:when test="${firstItem.typeId == 220}">
			                <c:set var="idName" value="pastaId" />
			            </c:when>
			            <c:when test="${firstItem.typeId == 300}">
			                <c:set var="idName" value="meatId" />
			            </c:when>
			            <c:when test="${firstItem.typeId == 310}">
			                <c:set var="idName" value="fishId" />
			            </c:when>
			            <c:when test="${firstItem.typeId == 400}">
			                <c:set var="idName" value="dessertId" />
			            </c:when>
			            <c:otherwise>
			                <c:set var="idName" value="unknown" />
			            </c:otherwise>
			        </c:choose>
			        
			        <!-- unknownの場合にアラート表示 -->
			        <c:if test="${idName == 'unknown'}">
			            <script>
			                alert('不明なメニュータイプIDが検出されました。管理者に連絡してください。');
			            </script>
			        </c:if>
			
			        <tr>
			            <!-- 「for」≒ th -->			        	
			            <th><label for="${idName}">${firstItem.typeName}</label></th>
			            <td>
			                <select id="${idName}" name="${idName}">
			                    <option value="0">-- 選択してください --</option>
			                    
			                    <c:forEach var="menu" items="${list}">
			                        <option value="${menu.menuId}"
			                            <c:forEach var="course" items="${oneCourse}">
			                                <c:if test="${menu.menuId == course.menuId}">selected</c:if>
			                            </c:forEach>>
			                            <c:out value="${menu.menuName}" />
			                        </option>
			                    </c:forEach>
			                </select>
			            </td>
			        </tr>
			    </c:if>
			</c:forEach>
          

            <tr>
                <td colspan="2" id="button">
                    <input type="submit" value="更新"/>
                    <input type="reset" value="リセット"/>
                </td>
            </tr>          
        </table>
        <p style="text-align: center;">
        <a href="MenuMentenanceSvl">一覧表示画面へ戻る</a>
    </p>

        <!-- 更新処理用 hidden -->
        <input type="hidden" name="mode" value="22">
        <input type="hidden" name="typeId" value="100">         
        <input type="hidden" name="courseId" value="${empty course.courseId ? '' : course.courseId}">      
    </form>    

    <script>
    document.getElementById('frm1').addEventListener('submit', function(event) {
        var selectIds = ['appetizerId', 'soupId', 'pastaId', 'meatId', 'fishId', 'dessertId'];

        for (var i = 0; i < selectIds.length; i++) {
            var select = document.getElementById(selectIds[i]);
            if (!select) continue;

            var val = select.value;
            if (val === "0") {
                var labelText = select.closest('tr').querySelector('th').innerText;
                alert(labelText + 'を選択してください。');
                select.focus();
                event.preventDefault();
                return false;
            }
        }
    });
    </script>

</body>
</html>
