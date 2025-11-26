<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>我的关注 · SpaceHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
</head>
<body class="space-body">
<div class="space-page">
    <header class="space-header">
        <div>
            <p class="status-pill">👀 我的关注</p>
            <h1>关注的空间</h1>
        </div>
        <a class="btn btn--ghost" href="${pageContext.request.contextPath}/">返回首页</a>
    </header>
    <section class="card">
        <div style="margin-bottom:16px;">
            <p class="section-description">关注的空间有新文件时会收到通知</p>
            <a class="btn btn--ghost" href="${pageContext.request.contextPath}/hot">去热力榜发现更多空间</a>
        </div>
        <div class="table-responsive">
            <table class="table">
                <thead>
                <tr>
                    <th>空间名称</th>
                    <th>空间ID</th>
                    <th>关注时间</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${follows}" var="f">
                    <c:set var="space" value="${spaceMap[f.spaceSid]}"/>
                    <c:set var="owner" value="${space != null ? userMap[space.uid] : null}"/>
                    <tr>
                        <td>
                            <a href="${pageContext.request.contextPath}/explore/space/${f.spaceSid}">
                                ${f.spaceName != null && !empty f.spaceName ? f.spaceName : (space != null ? space.sname : '空间 ' + f.spaceSid)}
                            </a>
                            <c:if test="${owner != null}">
                                <span style="color:#999; font-size:12px; margin-left:8px;">by ${owner.uname}</span>
                            </c:if>
                        </td>
                        <td>${f.spaceSid}</td>
                        <td><fmt:formatDate value="${f.createdAtAsDate}" pattern="yyyy-MM-dd HH:mm"/></td>
                        <td>
                            <a class="btn btn--ghost" href="${pageContext.request.contextPath}/explore/space/${f.spaceSid}">查看</a>
                            <form method="post" action="${pageContext.request.contextPath}/follow/${f.spaceSid}/cancel" style="display:inline;">
                                <button class="btn btn--ghost" type="submit" onclick="return confirm('确定取消关注？')">取消关注</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty follows}">
                    <tr>
                        <td colspan="4" style="text-align:center; padding:32px;">
                            <p style="color:#999; margin-bottom:16px;">还没有关注任何空间</p>
                            <a class="btn btn--primary" href="${pageContext.request.contextPath}/hot">去热力榜发现精彩内容</a>
                        </td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</div>
</body>
</html>


