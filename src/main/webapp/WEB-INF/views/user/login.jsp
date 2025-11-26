<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>登录 SpaceHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
</head>
<body class="auth-body">
<div class="auth-shell">
    <section class="auth-intro">
        <a class="logo" href="${pageContext.request.contextPath}/">SpaceHub</a>
        <p class="status-pill">🚀 准备好回到你的创作空间了吗？</p>
        <h1 class="auth-intro__title">登录并继续创作</h1>
        <p>统一账号可同步你的博文、关注与空间个性化配置。</p>
        <ul class="auth-intro__list">
            <li>✅ Markdown / 富文本双模式写作</li>
            <li>✅ 协同编辑与评论提醒</li>
            <li>✅ 专属空间模板与主题</li>
        </ul>
    </section>

    <section class="auth-card">
        <div class="auth-card__header">
            <h2>登录账号</h2>
            <p class="section-description">使用学号与密码即可登录</p>
        </div>
        <c:if test="${not empty error}">
            <div class="alert alert--error">${error}</div>
        </c:if>
        <form class="form" method="post" action="${pageContext.request.contextPath}/user/login">
            <div class="form-group">
                <label for="stuNo">学号</label>
                <input class="input" id="stuNo" name="stuNo" type="text"
                       value="${stuNo != null ? stuNo : ''}" placeholder="请输入学号" required>
            </div>
            <div class="form-group">
                <label for="password">密码</label>
                <input class="input" id="password" name="password" type="password" placeholder="请输入密码" required>
            </div>
            <button class="btn btn--primary" type="submit">登录</button>
        </form>
        <div class="form-footer">
            <span>还没有账号？</span>
            <a class="link-inline" href="${pageContext.request.contextPath}/user/register">立即注册</a>
        </div>
    </section>
</div>
</body>
</html>


