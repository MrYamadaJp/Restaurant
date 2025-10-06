<%@ page contentType="text/html; charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ page import="controller.*"%>
<%@ page import="model.*"%>
<%@ page import="java.util.*,java.text.*"%>
<%! 
  static String fmtNull(String s){
    if(s == null || s.equals("")){
      s = "&nbsp;";
    }
    return s;
  }
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>！！！メニューメンテナンス！！！</title>
<style>
table {
	border: 1px black solid;
	text-align: center;
	margin: auto;
}

caption {
	font-size: 18pt;
	color: #009967;
}

tr.data0 {
	background: #E3FFE3;
}

tr.data1 {
	background: #A4FFDB;
}

th {
	background: #007B66;
	color: #ECFFF3;
}

td {
	border: 1px black solid;
	text-align: left;
	vertical-align: top;
	white-space: nowrap;
}

td.outer {
	padding: 10px;
	background: #FAFFE3;
}

.code {
	width: 40px;
	text-align: center;
}

.menu {
	width: 250px;
}

.price {
	width: 60px;
	text-align: right;
	padding-right: 5px;
}

.comm {
	width: 400px;
}

.ord {
	width: 100px;
	text-align: center;
}

.btn {
	width: 100px;
}

h1 {
	text-align: center;
	background: #007B66;
	color: #ECFFF3;
}

div.type1 {
	width: 130px;
	border: solid gray 1px;
	background: #E3FFE3;
	color: #007B53;
	padding: 2px;
	cursor: pointer;
	margin-top: 5px;
}

div.type2 {
	width: 130px;
	border: solid gray 1px;
	background: #007B53;
	color: #E3FFE3;
	padding: 2px;
	cursor: pointer;
	margin-top: 5px;
}

div.type1:hover {
	background-color: #C8F7C5; 
	color: #004D40; 
	transition: background-color 0.3s ease, color 0.3s ease;
}

div.type2:hover {
	background-color: #009966; 
	color: #FFFFFF;
	transition: background-color 0.3s ease, color 0.3s ease;
}
</style>


</head>
<body>	
<%
  Admin admin = (Admin) session.getAttribute("adminInfo");
  if (admin == null) {
    response.sendRedirect("adminLogin.jsp");
    return;
  }
%>

	<%
	String[] order = { "不可", "可" };
	NumberFormat cf = NumberFormat.getCurrencyInstance(new Locale("ja", "JP"));
	int typeId;
	String style = "class='type1'";

	try {
		typeId = Integer.parseInt(request.getParameter("typeId"));
	} catch (NumberFormatException e) {
		typeId = 100;

	}
	%>

	<jsp:useBean id="mType" class="java.util.ArrayList" scope="request" />
	<jsp:useBean id="menu" class="java.util.ArrayList" scope="request" />

	<h1>===メニューメンテナンス===</h1>
<!-- エラーがあったらここに表示 -->
<c:if test="${not empty requestScope.msg}">
  <p style="color: red;">${msg}</p>
</c:if>
	<table>
		<tr>
			<td class="outer">
				<%
				for (int i = 0; i < mType.size(); i++) {
					MenuType mt = (MenuType) mType.get(i);
					if (typeId == mt.getTypeId()) {
						style = "class='type2'";
					} else {
						style = "class='type1'";
					}
				%>
				<form name="frm<%=i%>" action="<c:url value='/MenuMentenanceSvl'/>" method="post">
					<input type="hidden" name="typeId" value="<%=mt.getTypeId()%>" />
					<div <%=style%> onclick="document.frm<%=i%>.submit();">
						<%=mt.getTypeName()%>
					</div>
				</form> <%
 }
 %>
			</td>
			<td class="outer">
				<table>
					<caption>
						&lt;&lt;&lt;
						<%
						try {
						%>
						<%=((Menu) menu.get(0)).getTypeName()%>
						<%
						} catch (Exception e) {
						%>
						メニューがありません！
						<%
						}
						%>
						&gt;&gt;&gt;
					</caption>
					<tr>
						<th class="code">ID</th>
						<th class="menu">メニュー</th>
						<th class="price">価格</th>
						<th class="comm">コメント</th>
						<th class="ord">オーダー可</th>
						<th colspan="2" class="btn"></th>
						<%
						for (int i = 0; i < menu.size(); i++) {
							Menu m = (Menu) menu.get(i);
						%>
					
					<tr class="data<%=i % 2%>">
						<td class="code"><%=m.getMenuId()%></td>
						<td class="menu"><%=m.getMenuName()%></td>
						<td class="price"><%=cf.format(m.getPrice())%></td>
						<td class="comm"><%=fmtNull(m.getDetail())%></td>
						<td class="ord"><%=order[m.getOrderFlg()]%></td>


						<form method="post">
							<input type="hidden" name="mode" /> 
							<input type="hidden" name="menuId" value="<%=m.getMenuId()%>" /> 
							<input type="hidden" name="typeId" value="<%=typeId%>" />

							<td>
							<input type="submit" value="更新"
								onclick="this.form.action='MenuUpdateSvl'" /></td>
							<td>
							<input type="submit" value="削除"
								onclick="this.form.action='MenuDeleteSvl'" /></td>
						</form>
					</tr>
					<%
					}
					%>
					<tr>

						<th colspan="7">
							<form action="MenuInsertSvl" method="post">
								<input type="hidden" name="typeId" value="<%=typeId%>" />
								<input type="submit" value="新しいメニューの追加">
						</th>
						</form>
					</tr>
				</table>
			</td>
			
		</tr>
	</table>
<div style="text-align: center; margin-top: 25px;">
  <a href="adminIndex.jsp" style="
    display: inline-block;
    padding: 12px 24px;
    font-size: 15px;
    color: #ffffff;
    background-color: #0077cc;
    text-decoration: none;
  ">
    処理選択に戻る
  </a>
</div>
</body>
</html>
