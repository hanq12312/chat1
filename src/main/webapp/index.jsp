<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
  <title>聊天室欢迎页</title>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <style>
    * {
      margin: 0;
      padding: 0;
      box-sizing: border-box;
    }

    body {
      font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      height: 100vh;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: white;
      text-align: center;
      padding: 20px;
    }

    h1 {
      font-size: 3.5em;
      margin-bottom: 20px;
      text-shadow: 2px 2px 4px rgba(0,0,0,0.3);
      animation: fadeInDown 1s ease-out;
    }

    .subtitle {
      font-size: 1.5em;
      margin-bottom: 40px;
      opacity: 0.9;
      max-width: 800px;
      line-height: 1.6;
      animation: fadeInUp 1s ease-out 0.3s both;
    }

    .enter-btn {
      display: inline-block;
      padding: 18px 40px;
      background: white;
      color: #764ba2;
      text-decoration: none;
      border-radius: 50px;
      font-size: 1.3em;
      font-weight: 600;
      transition: all 0.3s;
      box-shadow: 0 10px 30px rgba(0,0,0,0.3);
      animation: fadeIn 1s ease-out 0.6s both;
    }

    .enter-btn:hover {
      transform: translateY(-5px) scale(1.05);
      box-shadow: 0 15px 40px rgba(0,0,0,0.4);
    }

    .features {
      display: flex;
      justify-content: center;
      gap: 30px;
      margin: 50px 0;
      flex-wrap: wrap;
      animation: fadeIn 1s ease-out 0.9s both;
    }

    .feature {
      background: rgba(255,255,255,0.1);
      backdrop-filter: blur(10px);
      padding: 25px;
      border-radius: 15px;
      width: 250px;
      transition: all 0.3s;
    }

    .feature:hover {
      transform: translateY(-10px);
      background: rgba(255,255,255,0.2);
    }

    .feature-icon {
      font-size: 2.5em;
      margin-bottom: 15px;
    }

    .feature h3 {
      margin-bottom: 10px;
      font-size: 1.3em;
    }

    .feature p {
      opacity: 0.8;
      font-size: 0.95em;
      line-height: 1.5;
    }

    @keyframes fadeInDown {
      from {
        opacity: 0;
        transform: translateY(-30px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }

    @keyframes fadeInUp {
      from {
        opacity: 0;
        transform: translateY(30px);
      }
      to {
        opacity: 1;
        transform: translateY(0);
      }
    }

    @keyframes fadeIn {
      from {
        opacity: 0;
      }
      to {
        opacity: 1;
      }
    }

    @media (max-width: 768px) {
      h1 {
        font-size: 2.5em;
      }

      .subtitle {
        font-size: 1.2em;
      }

      .enter-btn {
        padding: 15px 30px;
        font-size: 1.1em;
      }

      .features {
        gap: 20px;
      }

      .feature {
        width: 100%;
        max-width: 300px;
      }
    }
  </style>
</head>
<body>
<h1>欢迎来到多人聊天室</h1>
<p class="subtitle">
  一个现代化的实时聊天系统，支持多人同时在线、私聊功能、实时消息推送
</p>

<a href="login" class="enter-btn">进入聊天室</a>

<div class="features">
  <div class="feature">
    <div class="feature-icon">💬</div>
    <h3>实时聊天</h3>
    <p>支持多人同时在线，消息实时推送，无刷新体验</p>
  </div>
  <div class="feature">
    <div class="feature-icon">🔒</div>
    <h3>私聊功能</h3>
    <p>可以与指定用户进行私密对话，保护隐私</p>
  </div>
  <div class="feature">
    <div class="feature-icon">👥</div>
    <h3>在线列表</h3>
    <p>实时显示在线用户，方便选择聊天对象</p>
  </div>
  <div class="feature">
    <div class="feature-icon">⚡</div>
    <h3>快速响应</h3>
    <p>采用现代Web技术，响应迅速，体验流畅</p>
  </div>
</div>

<script>
  // 添加一些交互动画
  document.querySelectorAll('.feature').forEach((feature, index) => {
    feature.style.animationDelay = `${0.9 + index * 0.1}s`;
  });
</script>
</body>
</html>