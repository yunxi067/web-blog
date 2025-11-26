<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${user.uname} 的空间 · SpaceHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
    <script>
        window.CONTEXT_PATH = '${pageContext.request.contextPath}';
    </script>
</head>
<body class="space-body">
<div class="space-page">
    <header class="space-header">
        <div>
            <p class="status-pill">👋 欢迎回来，${user.uname}</p>
            <h1 class="hero__headline" style="font-size:2.2rem;margin-bottom:0;">我的空间总览</h1>
            <p class="section-description" style="margin:8px 0 0;">查看容量、状态与操作快捷入口。</p>
        </div>
        <a class="btn btn--ghost" href="${pageContext.request.contextPath}/">回到首页</a>
    </header>

    <c:if test="${not empty message}">
        <div class="alert alert--success">${message}</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert--error">${error}</div>
    </c:if>

    <c:if test="${space != null}">
        <c:set var="usagePercent"
               value="${space.sizeTotal > 0 ? (space.sizeUsed * 100 / space.sizeTotal) : 0}"/>
        <section class="space-hero">
            <div class="space-hero__meta">
                <span>空间名称：<strong>${space.sname}</strong></span>
                <span>状态：<span class="badge">${space.status}</span></span>
                <span>物理路径：${space.path}</span>
            </div>
            <div class="space-stats" style="margin-top:24px;">
                <article class="stat-card">
                    <p class="stat-card__label">空间容量</p>
                    <p class="stat-card__value">
                        <fmt:formatNumber value="${space.sizeTotal/1024/1024}" maxFractionDigits="1"/> MB
                    </p>
                    <p class="stat-card__label">总容量</p>
                </article>
                <article class="stat-card">
                    <p class="stat-card__label">已使用</p>
                    <p class="stat-card__value">
                        <fmt:formatNumber value="${space.sizeUsed/1024/1024}" maxFractionDigits="1"/> MB
                    </p>
                    <div class="progress">
                        <div class="progress__bar" style="width:${usagePercent > 100 ? 100 : usagePercent}%;"></div>
                    </div>
                    <p class="stat-card__label">≈ ${usagePercent} % 已用</p>
                </article>
                <article class="stat-card">
                    <p class="stat-card__label">剩余容量</p>
                    <p class="stat-card__value">
                        <fmt:formatNumber value="${(space.sizeTotal - space.sizeUsed)/1024/1024}" maxFractionDigits="1"/> MB
                    </p>
                    <p class="stat-card__label">保持定期清理更高效</p>
                </article>
            </div>
            <div class="action-group">
                <a class="btn btn--ghost" href="${pageContext.request.contextPath}/files">管理文件</a>
                <a class="btn btn--ghost" href="${pageContext.request.contextPath}/space/apply">申请扩容</a>
                <a class="btn btn--ghost" href="${pageContext.request.contextPath}/follow/my">我的关注</a>
                <a class="btn btn--ghost" href="${pageContext.request.contextPath}/notifications">我的通知</a>
                <a class="btn btn--primary" href="${pageContext.request.contextPath}/space/info">刷新数据</a>
                <a class="btn btn--ghost" href="${pageContext.request.contextPath}/user/logout">退出登录</a>
            </div>
        </section>

        <c:if test="${user.role == 'ADMIN'}">
            <section class="space-stats">
                <article class="stat-card">
                    <h3 class="section-title" style="font-size:1.2rem;margin-bottom:10px;">管理员操作</h3>
                    <form class="action-group" method="post" action="${pageContext.request.contextPath}/space/freeze">
                        <input type="hidden" name="sid" value="${space.sid}">
                        <button class="btn btn--ghost" type="submit">冻结我的空间</button>
                    </form>
                    <form class="action-group" method="post" action="${pageContext.request.contextPath}/space/unfreeze">
                        <input type="hidden" name="sid" value="${space.sid}">
                        <button class="btn btn--primary" type="submit">解除我的空间冻结</button>
                    </form>
                    <div style="margin-top: 16px;">
                        <a class="btn btn--primary" href="${pageContext.request.contextPath}/admin">进入管理后台</a>
                    </div>
                </article>
            </section>
        </c:if>
    </c:if>

    <c:if test="${user.role == 'ADMIN' && not empty allSpaces}">
        <section style="margin-top: 32px;">
            <h2 class="section-title" style="font-size:1.5rem;margin-bottom:16px;">所有用户空间管理</h2>
            <div class="table-responsive" style="background: white; border-radius: 8px; padding: 16px; box-shadow: 0 2px 4px rgba(0,0,0,0.1);">
                <table class="table" style="width: 100%; border-collapse: collapse;">
                    <thead>
                        <tr style="border-bottom: 2px solid #e0e0e0;">
                            <th style="padding: 12px; text-align: left; font-weight: 600;">空间ID</th>
                            <th style="padding: 12px; text-align: left; font-weight: 600;">用户ID</th>
                            <th style="padding: 12px; text-align: left; font-weight: 600;">用户名</th>
                            <th style="padding: 12px; text-align: left; font-weight: 600;">空间名称</th>
                            <th style="padding: 12px; text-align: right; font-weight: 600;">总容量 (MB)</th>
                            <th style="padding: 12px; text-align: right; font-weight: 600;">已用 (MB)</th>
                            <th style="padding: 12px; text-align: center; font-weight: 600;">使用率</th>
                            <th style="padding: 12px; text-align: center; font-weight: 600;">状态</th>
                            <th style="padding: 12px; text-align: center; font-weight: 600;">操作</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${allSpaces}" var="s">
                            <c:set var="spaceUser" value="${userMap[s.uid]}"/>
                            <c:set var="usagePercent" value="${s.sizeTotal > 0 ? (s.sizeUsed * 100.0 / s.sizeTotal) : 0}"/>
                            <tr style="border-bottom: 1px solid #f0f0f0;">
                                <td style="padding: 12px;">${s.sid}</td>
                                <td style="padding: 12px;">${s.uid}</td>
                                <td style="padding: 12px;">
                                    <c:choose>
                                        <c:when test="${not empty spaceUser}">
                                            <strong>${spaceUser.uname}</strong><br>
                                            <small style="color: #666;">${spaceUser.stuNo}</small>
                                        </c:when>
                                        <c:otherwise>未知用户</c:otherwise>
                                    </c:choose>
                                </td>
                                <td style="padding: 12px;">${s.sname}</td>
                                <td style="padding: 12px; text-align: right;">
                                    <fmt:formatNumber value="${s.sizeTotal / 1024 / 1024}" maxFractionDigits="1"/>
                                </td>
                                <td style="padding: 12px; text-align: right;">
                                    <fmt:formatNumber value="${s.sizeUsed / 1024 / 1024}" maxFractionDigits="1"/>
                                </td>
                                <td style="padding: 12px;">
                                    <div style="display: flex; align-items: center; gap: 8px;">
                                        <div style="flex: 1; height: 8px; background: #e0e0e0; border-radius: 4px; overflow: hidden;">
                                            <div style="height: 100%; background: ${usagePercent > 80 ? '#f44336' : (usagePercent > 50 ? '#ff9800' : '#4caf50')}; width: ${usagePercent > 100 ? 100 : usagePercent}%;"></div>
                                        </div>
                                        <span style="font-size: 0.9em; color: #666; white-space: nowrap;">
                                            <fmt:formatNumber value="${usagePercent}" maxFractionDigits="1"/>%
                                        </span>
                                    </div>
                                </td>
                                <td style="padding: 12px; text-align: center;">
                                    <span class="badge" style="padding: 4px 12px; border-radius: 12px; font-size: 0.85em;
                                        background: ${s.status == 'ACTIVE' ? '#e3f2fd' : '#ffebee'};
                                        color: ${s.status == 'ACTIVE' ? '#1976d2' : '#d32f2f'};">
                                        ${s.status == 'ACTIVE' ? '正常' : '冻结'}
                                    </span>
                                </td>
                                <td style="padding: 12px; text-align: center;">
                                    <c:choose>
                                        <c:when test="${s.status == 'FROZEN'}">
                                            <form method="post" action="${pageContext.request.contextPath}/admin/space/${s.sid}/unfreeze" style="display: inline;">
                                                <button class="btn btn--primary" type="submit" style="padding: 6px 16px; font-size: 0.9em;">解冻</button>
                                            </form>
                                        </c:when>
                                        <c:otherwise>
                                            <form method="post" action="${pageContext.request.contextPath}/admin/space/${s.sid}/freeze" style="display: inline;">
                                                <button class="btn btn--ghost" type="submit" style="padding: 6px 16px; font-size: 0.9em;">冻结</button>
                                            </form>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </section>
    </c:if>
</div>
<div data-logged-in="true" style="display:none;"></div>
<script src="${pageContext.request.contextPath}/assets/js/notification-polling.js"></script>
</body>
</html>


