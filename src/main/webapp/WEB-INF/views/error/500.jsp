<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>系统开小差了 · SpaceHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
</head>
<body class="space-body">
<div class="space-page">
    <section class="card" style="text-align:center;">
        <h1 style="font-size:2.4rem; margin-bottom:12px;">😢 系统暂时不可用</h1>
        <p style="color:#999;">我们已记录该问题并会尽快修复。</p>
        <p style="color:#bbb; margin-top:12px;">请求地址：${path}</p>
        <p style="color:#bbb;">时间：${timestamp}</p>
        <div style="margin-top:28px;">
            <a class="btn btn--primary" href="${pageContext.request.contextPath}/">返回首页</a>
        </div>
    </section>
</div>
</body>
</html>

