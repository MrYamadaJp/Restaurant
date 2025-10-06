<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
    import="model.MenuType,model.Menu" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
<meta charset="UTF-8">
<title>メニューの更新</title>
<style>
body { background-color:#C8EDFF; }
table { margin:auto; border-collapse: collapse; }
caption { color:#006799; font-size:25px; }
th { text-align:left; background:#007bb8; color:#ffffff; font-size:16px; font-weight:bold; padding:8px; }
td { background:#C8EDFF; font-size:16px; font-weight:bold; padding:8px; }
#noticeColor { color:#FF6666; }
table, th, td { border: 1px solid #000; }
</style>
<%! 
  static String fmtNull(String s){ return (s==null||s.isEmpty())?"&nbsp;":s; }
%>
<script>
function dataCheck(obj) {
  var msg = "";
  function zenkakuToHankaku(str){ return str.replace(/[０-９]/g, s => String.fromCharCode(s.charCodeAt(0)-0xFEE0)); }
  if (obj.menuName.value.length < 1) { msg += "メニュー名を入力してください\n"; }
  var priceValue = zenkakuToHankaku(obj.price.value);
  if (!/^[0-9]+$/.test(priceValue)) { msg += "価格は整数で入力してください\n"; } else { obj.price.value = priceValue; }
  var checked = false; for (var i=0;i<obj.orderFlg.length;i++){ if(obj.orderFlg[i].checked){ checked=true; break; } }
  if (!checked) { msg += "注文可否を選択してください\n"; }
  if (msg.length>0){ alert(msg); return false; } return true;
}
</script>
</head>
<body>
<jsp:useBean id="mType" class="java.util.ArrayList" scope="request"/>
<jsp:useBean id="oneMenu" class="model.Menu" scope="request"/>

<table>
  <caption>メニューの更新</caption>
  <c:if test="${not empty requestScope.msg}">
    <p style="color:red; text-align:center;">${msg}</p>
    <script>
      alert('<c:out value="${msg}"/>');
    </script>
  </c:if>
  <form action="<c:url value='/MenuOperationSvl'/>" method="post" onsubmit="return dataCheck(this);">
    <tr>
      <th>メニュー名 <span id="noticeColor">※</span></th>
      <td>
        <input type="text" name="menuName" size="30" maxlength="30" style="ime-mode: active;"
               value="<jsp:getProperty name='oneMenu' property='menuName'/>" />
      </td>
    </tr>
    <tr>
      <th>価格 <span id="noticeColor">※</span></th>
      <td>
        <input type="text" name="price" size="10" maxlength="6"
               value="<jsp:getProperty name='oneMenu' property='price'/>" />
      </td>
    </tr>
    <tr>
      <th>注文可否 <span id="noticeColor">※</span></th>
      <td>
        <%
          String[] order = {"不可","可"};
          for(int i=0;i<order.length;i++){
            String checked = (oneMenu.getOrderFlg()==i)?"checked":"";
        %>
          <label><input type="radio" name="orderFlg" value="<%=i%>" <%=checked%> /><%=order[i]%></label>&nbsp;&nbsp;
        <%
          }
        %>
      </td>
    </tr>
    <tr>
      <th>カテゴリ</th>
      <td>
        <select name="typeId">
          <%
            int typeIdParam = 0;
            try { typeIdParam = Integer.parseInt(request.getParameter("typeId")); } catch(Exception ignore) { typeIdParam = oneMenu.getTypeId(); }
            for(Object o : mType){
              MenuType mt = (MenuType)o;
              String selected = (typeIdParam==mt.getTypeId())?"selected":"";
          %>
            <option value="<%=mt.getTypeId()%>" <%=selected%>><%=mt.getTypeName()%></option>
          <%
            }
          %>
        </select>
      </td>
    </tr>
    <tr>
      <th>コメント</th>
      <td>
        <textarea name="detail" cols="30" rows="4" style="ime-mode: active;"><%= fmtNull(oneMenu.getDetail()) %></textarea>
      </td>
    </tr>
    <tr style="display:none;">
      <td colspan="2">
        <input type="hidden" name="mode" value="12" />
        <input type="hidden" name="menuId" value="<jsp:getProperty name='oneMenu' property='menuId'/>" />
      </td>
    </tr>
    <tr>
      <th colspan="2" style="text-align:right;">
        <span id="noticeColor">※は必須入力です</span>
        <input type="submit" value="更新する">
      </th>
    </tr>
  </form>
</table>

<p style="text-align:center;">
  <a href="<c:url value='/MenuMentenanceSvl'/>">一覧画面に戻る</a>
  </p>
</body>
</html>
