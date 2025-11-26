<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>预览 ${file.fileName}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
</head>
<body class="space-body">
<div class="space-page">
    <header class="space-header">
        <div>
            <p class="status-pill">👀 文件预览</p>
            <h1>${file.fileName}</h1>
            <p class="section-description">${file.category} / ${file.subCategory}</p>
        </div>
        <a class="btn btn--ghost" href="javascript:history.back()">返回</a>
    </header>

    <section class="card" style="text-align:center;">
        <c:choose>
            <c:when test="${isImage}">
                <img src="${pageContext.request.contextPath}/files/raw/${file.fid}" alt="${file.fileName}" style="max-width:100%;">
            </c:when>
            <c:when test="${isAudio}">
                <audio controls style="width:100%;" src="${pageContext.request.contextPath}/files/raw/${file.fid}"></audio>
            </c:when>
            <c:when test="${isVideo}">
                <video controls style="width:100%; max-height:480px;" src="${pageContext.request.contextPath}/files/raw/${file.fid}"></video>
            </c:when>
            <c:otherwise>
                <p>暂不支持该类型的在线预览，请下载查看。</p>
            </c:otherwise>
        </c:choose>
        <p style="margin-top:16px;">
            <a class="btn btn--primary" href="${pageContext.request.contextPath}/files/download/${file.fid}">下载原文件</a>
        </p>
    </section>
</div>
</body>
</html>


