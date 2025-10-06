<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>新しいコースを追加</title>
<style>
table {
	margin: auto;
	border-collapse: collapse;
}

caption {
	color: #FF8800;
	font-size: 25px;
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
	font-weight: bold;
	padding: 8px;
}
body {
	background: #FFF8E1;
}

#noticeColor {
	color: #FF4500; 
}
</style>

<script>
function dataCheck(obj) {
    var msg = "";

    // 全角数字 → 半角数字変換
    function zenkakuToHankaku(str) {
        return str.replace(/[０-９]/g, function(s) {
            return String.fromCharCode(s.charCodeAt(0) - 0xFEE0);
        });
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

    // 各料理の選択チェック（全て必須）
    var selectIds = ['appetizerId', 'soupId', 'pastaId', 'meatId', 'fishId', 'dessertId'];
    for (var i = 0; i < selectIds.length; i++) {
        var select = obj[selectIds[i]];
        if (!select) continue;

        if (select.value === "0") {
            var label = document.querySelector('label[for="' + selectIds[i] + '"]');
            var labelText = label ? label.innerText : '選択項目';
            msg += labelText + "を選択してください。\n";
        }
    }

    if (msg.length > 0) {
        alert(msg);
        return false;
    }
    return true;
}
</script>

</head>
<body>
    <h1 style="text-align: center;">新しいコースを追加</h1>

    <c:if test="${not empty msg}">
        <div style="color:red; font-weight:bold; margin-bottom: 10px;">
            <c:out value="${msg}" />
        </div>
    </c:if>

    <form id="frm1" name="frm1" method="post" action="CourseOperationSvl" onsubmit="return dataCheck(this);">
        <table border="1">
            <tr>
                <th><label for="courseName">コース名<span id="noticeColor">※</span></label></th>
                <td><input type="text" id="courseName" name="courseName" size="30" maxlength="30" style="ime-mode: active;"></td>
            </tr>
            <tr>
                <th><label for="price">価格<span id="noticeColor">※</span></label></th>
                <td><input type="text" id="price" name="price" size="6" maxlength="6" style="ime-mode: inactive;"></td>
            </tr>
            <tr>
                <th>オーダー可<span id="noticeColor">※</span></th>
                <td>
                    <label><input type="radio" name="orderFlg" value="1"> 可</label>
                    <label><input type="radio" name="orderFlg" value="0"> 不可</label>
                </td>
            </tr>
            <tr>
                <th><label for="detail">コメント</label></th>
                <td><textarea id="detail" name="detail" cols="30" rows="4" style="ime-mode: active;"></textarea></td>
            </tr>

            <!-- typeMenuList を動的にループしてセレクト生成 -->
            <c:forEach var="list" items="${typeMenuList}">
                <c:if test="${not empty list}">
                    <c:set var="firstItem" value="${list[0]}" />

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

                    <!-- unknownの場合の警告 -->
                    <c:if test="${idName == 'unknown'}">
                        <script>
                            alert('不明なメニュータイプIDが検出されました。管理者に連絡してください。');
                        </script>
                    </c:if>

                    <tr>
                        <th><label for="${idName}">${firstItem.typeName}<span id="noticeColor">※</span></label></th>
                        <td>
                            <select id="${idName}" name="${idName}">
                                <option value="0">-- 選択してください --</option>
                                <c:forEach var="menu" items="${list}">
                                    <option value="${menu.menuId}">${menu.menuName}</option>
                                </c:forEach>
                            </select>
                        </td>
                    </tr>
                </c:if>
            </c:forEach>

            <input type="hidden" name="mode" value="21" />
            <input type="hidden" name="typeId" value="100" />

            <tr>
                <td colspan="2" style="text-align: right;">
                    <span id="noticeColor">※は必須入力です。</span>
                    <input type="submit" value="登録" style="font-size: 18px; padding: 10px 20px;" />
                    <input type="reset" value="消去" />
                </td>
            </tr>
        </table>
    </form>

    <p style="text-align: center;">
        <a href="MenuMentenanceSvl">一覧表示画面へ戻る</a>
    </p>
</body>
</html>
