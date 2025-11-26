<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>${space.sname} · SpaceHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
</head>
<body class="space-body">
<div class="space-page">
    <header class="space-header">
        <div>
            <p class="status-pill">🌐 公共空间</p>
            <h1>${space.sname}</h1>
            <p class="section-description">由 ${owner.uname} 创建 · 访问量 ${space.visitCount} · 下载 ${space.downloadTotal}</p>
        </div>
        <div class="cta-group">
            <a class="btn btn--ghost" href="${pageContext.request.contextPath}/hot">返回热力榜</a>
            <c:if test="${canFollow}">
                <c:choose>
                    <c:when test="${following}">
                        <form method="post" action="${pageContext.request.contextPath}/follow/${space.sid}/cancel">
                            <button class="btn btn--ghost" type="submit">取消关注</button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <form method="post" action="${pageContext.request.contextPath}/follow/${space.sid}">
                            <button class="btn btn--primary" type="submit">关注空间</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </c:if>
        </div>
    </header>

    <section class="card">
        <h2 class="section-title">公开文件</h2>
        <div class="table-responsive">
            <table class="table">
                <thead>
                <tr>
                    <th>文件名</th>
                    <th>分类</th>
                    <th>大小</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${files}" var="f">
                    <tr>
                        <td>${f.fileName}</td>
                        <td>${f.category} / ${f.subCategory}</td>
                        <td><fmt:formatNumber value="${f.fileSize / 1024}" maxFractionDigits="1"/> KB</td>
                        <td>
                            <a class="btn btn--ghost" href="${pageContext.request.contextPath}/files/preview/${f.fid}">预览</a>
                            <a class="btn btn--primary" href="${pageContext.request.contextPath}/files/download/${f.fid}">下载</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty files}">
                    <tr><td colspan="4" style="text-align:center;padding:16px;">暂无公开文件</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</div>
</body>
</html>


