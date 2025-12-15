<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.example.chat32.User" %>
<%@ page import="com.example.chat32.Message" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Set" %>
<html>
<head>
    <title>聊天室</title>
    <style>
        .container { display: flex; gap: 20px; }
        .chat-area { width: 70%; }
        .online-users { width: 25%; }
        .messages {
            height: 400px;
            border: 1px solid #ccc;
            padding: 10px;
            overflow-y: auto;
            margin-bottom: 10px;
        }
        .system { color: #666; font-style: italic; }
        .private { color: #0066cc; }
        .public { color: #333; }
        .user-list { list-style: none; padding: 0; }
        .user-list li { padding: 5px; border-bottom: 1px solid #eee; }
    </style>
    <script>
        // 用AJAX轮询获取新消息（替代页面重载，提升体验）
        function refreshMessages() {
            const xhr = new XMLHttpRequest();
            xhr.open("GET", "getMessages", true);
            xhr.onreadystatechange = function() {
                if (xhr.readyState === 4 && xhr.status === 200) {
                    document.querySelector(".messages").innerHTML = xhr.responseText;
                }
            };
            xhr.send();
        }

        // 用AJAX刷新在线用户列表
        function refreshOnlineUsers() {
            const xhr = new XMLHttpRequest();
            xhr.open("GET", "getOnlineUsers", true);
            xhr.onreadystatechange = function() {
                if (xhr.readyState === 4 && xhr.status === 200) {
                    document.querySelector(".user-list").innerHTML = xhr.responseText;
                }
            };
            xhr.send();
        }

        // 定时刷新（2秒1次）
        setInterval(function() {
            refreshMessages();
            refreshOnlineUsers();
        }, 2000);

        // 页面加载时初始化
        window.onload = function() {
            refreshMessages();
            refreshOnlineUsers();
        };
    </script>
</head>
<body>
<%
    // 1. 验证登录状态（未登录则跳转到登录页）
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    String username = currentUser.getUsername();

    // 2. 从应用域获取消息和在线用户（需确保Servlet已维护这些数据）
    List<Message> messages = (List<Message>) application.getAttribute("chatMessages");
    Set<String> onlineUsers = (Set<String>) application.getAttribute("onlineUserNames");
%>

<h1>欢迎 <%= username %> 进入聊天室</h1>
<a href="logout">退出登录</a>

<div class="container">
    <!-- 聊天消息区域 -->
    <div class="chat-area">
        <div class="messages">
            <!-- 由AJAX动态填充 -->
        </div>

        <!-- 发送消息表单（提交到Servlet处理） -->
        <form action="sendMessage" method="post" onsubmit="return false;">
            <div>
                <label>发送给：</label>
                <select name="receiver" id="receiver">
                    <option value="ALL">所有人</option>
                    <% if (onlineUsers != null) {
                        for (String user : onlineUsers) {
                            if (!user.equals(username)) { // 排除当前用户自己
                    %>
                    <option value="<%= user %>"><%= user %></option>
                    <%
                                }
                            }
                        } %>
                </select>
            </div>
            <div style="margin-top: 10px;">
                <input type="text" id="content" placeholder="输入消息..." style="width: 80%;">
                <button onclick="sendMessage()">发送</button>
            </div>
        </form>
    </div>

    <!-- 在线用户列表 -->
    <div class="online-users">
        <h3>在线用户 (<%= onlineUsers == null ? 0 : onlineUsers.size() %>)</h3>
        <ul class="user-list">
            <!-- 由AJAX动态填充 -->
        </ul>
    </div>
</div>

<script>
    // 发送消息的AJAX逻辑
    function sendMessage() {
        const content = document.getElementById("content").value.trim();
        const receiver = document.getElementById("receiver").value;
        if (content === "") return;

        const xhr = new XMLHttpRequest();
        xhr.open("POST", "sendMessage", true);
        xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
        xhr.onreadystatechange = function() {
            if (xhr.readyState === 4 && xhr.status === 200) {
                document.getElementById("content").value = ""; // 清空输入框
                refreshMessages(); // 发送后立即刷新消息
            }
        };
        xhr.send(`content=${encodeURIComponent(content)}&receiver=${encodeURIComponent(receiver)}`);
    }
</script>
</body>
</html>