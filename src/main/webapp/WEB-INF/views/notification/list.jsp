<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>我的通知 · SpaceHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
</head>
<body class="space-body">
<div class="space-page">
    <header class="space-header">
        <div>
            <p class="status-pill">🔔 我的通知</p>
            <h1>共有 ${unreadCount} 条未读</h1>
        </div>
        <form method="post" action="${pageContext.request.contextPath}/notifications/read-all">
            <button class="btn btn--ghost" type="submit">全部标为已读</button>
        </form>
    </header>

    <section class="card">
        <div class="table-responsive">
            <table class="table">
                <thead>
                <tr>
                    <th>标题</th>
                    <th>内容</th>
                    <th>时间</th>
                    <th>状态</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${notifications}" var="n">
                    <tr>
                        <td>${n.title}</td>
                        <td>${n.content}</td>
                        <td>${n.createdAt}</td>
                        <td>${n.read ? '已读' : '未读'}</td>
                        <td>
                            <c:if test="${!n.read}">
                                <form method="post" action="${pageContext.request.contextPath}/notifications/${n.id}/read">
                                    <button class="btn btn--ghost" type="submit">标记已读</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty notifications}">
                    <tr><td colspan="5" style="text-align:center;padding:16px;">暂无通知</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</div>
</body>
</html>


