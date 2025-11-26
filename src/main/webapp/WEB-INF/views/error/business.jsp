<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>操作提示 · SpaceHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
</head>
<body class="space-body">
<div class="space-page">
    <section class="card" style="text-align:center;">
        <h1 style="font-size:2rem; margin-bottom:16px;">⚠️ 操作未成功</h1>
        <p style="color:#ff6b6b; font-size:1.1rem;">${message}</p>
        <p style="color:#888;">请求地址：${path}</p>
        <p style="color:#888;">时间：${timestamp}</p>
        <div style="margin-top:24px;">
            <a class="btn btn--primary" href="javascript:history.back();">返回上一页</a>
            <a class="btn btn--ghost" href="${pageContext.request.contextPath}/">回到首页</a>
        </div>
    </section>
</div>
</body>
</html>

