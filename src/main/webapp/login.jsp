<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
  <title>聊天室登录</title>
  <style>
    .error { color: red; }
  </style>
</head>
<body>
<h1>聊天室登录</h1>
<form action="login" method="post">
  <div>
    <label>用户名：</label>
    <input type="text" name="username" required>
  </div>
  <% if (request.getAttribute("error") != null) { %>
  <div class="error"><%= request.getAttribute("error") %></div>
  <% } %>
  <div style="margin-top: 10px;">
    <input type="submit" value="登录">
  </div>
</form>
</body>
</html>