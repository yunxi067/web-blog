<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>注册 SpaceHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
</head>
<body class="auth-body">
<div class="auth-shell">
    <section class="auth-intro">
        <a class="logo" href="${pageContext.request.contextPath}/">SpaceHub</a>
        <p class="status-pill">🌱 第一次来？欢迎加入！</p>
        <h1 class="auth-intro__title">创建你的创作身份</h1>
        <p>注册账号即可拥有属于自己的多人空间，支持博客、团队协作与订阅。</p>
        <ul class="auth-intro__list">
            <li>🎯 灵活的创作模版</li>
            <li>🤝 邀请伙伴共建空间</li>
            <li>📬 个性化通知和订阅</li>
        </ul>
    </section>

    <section class="auth-card">
        <div class="auth-card__header">
            <h2>注册新账号</h2>
            <p class="section-description">填写基础信息即可完成注册</p>
        </div>
        <c:if test="${not empty error}">
            <div class="alert alert--error">${error}</div>
        </c:if>
        <form class="form" method="post" action="${pageContext.request.contextPath}/user/register">
            <div class="form-group">
                <label for="stuNo">学号</label>
                <input class="input" id="stuNo" name="stuNo" type="text" value="${user.stuNo}" placeholder="请输入学号" required>
            </div>
            <div class="form-group">
                <label for="uname">姓名</label>
                <input class="input" id="uname" name="uname" type="text" value="${user.uname}" placeholder="请输入真实姓名" required>
            </div>
            <div class="form-group">
                <label for="email">邮箱</label>
                <input class="input" id="email" name="email" type="email" value="${user.email}" placeholder="用于接收通知（可选）">
            </div>
            <div class="form-group">
                <label for="password">密码</label>
                <input class="input" id="password" name="password" type="password" placeholder="至少 6 位" required>
            </div>
            <button class="btn btn--primary" type="submit">完成注册</button>
        </form>
        <div class="form-footer">
            <span>已经有账号？</span>
            <a class="link-inline" href="${pageContext.request.contextPath}/user/login">立即登录</a>
        </div>
    </section>
</div>
</body>
</html>


