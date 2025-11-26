<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>热力榜 · SpaceHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
</head>
<body class="space-body">
<div class="space-page">
    <header class="space-header">
        <div>
            <p class="status-pill">🔥 热力榜</p>
            <h1>最受欢迎的空间</h1>
            <p class="section-description">根据访问量与下载量综合评定的 Top 10 排行榜。</p>
        </div>
        <a class="btn btn--ghost" href="${pageContext.request.contextPath}/">返回首页</a>
    </header>

    <section class="card">
        <h2 class="section-title">空间排行</h2>
        <div class="table-responsive">
            <table class="table">
                <thead>
                <tr>
                    <th>#</th>
                    <th>空间名称</th>
                    <th>访问量</th>
                    <th>下载量</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${topSpaces}" var="space" varStatus="loop">
                    <tr>
                        <td>${loop.index + 1}</td>
                        <td>${space.sname}</td>
                        <td>${space.visitCount}</td>
                        <td>${space.downloadTotal}</td>
                        <td>
                            <a class="btn btn--ghost" href="${pageContext.request.contextPath}/explore/space/${space.sid}">进入空间</a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </section>

    <section class="card">
        <h2 class="section-title">精选图片轮播</h2>
        <div class="carousel">
            <c:forEach items="${previewImages}" var="img">
                <div class="carousel-item">
                    <img src="${pageContext.request.contextPath}/files/raw/${img.fid}" alt="${img.fileName}" style="max-height:260px;">
                    <p>${img.fileName}</p>
                </div>
            </c:forEach>
        </div>
    </section>

    <section class="card">
        <h2 class="section-title">在线音频试听</h2>
        <div class="media-grid">
            <c:forEach items="${previewAudios}" var="audio">
                <div class="media-card">
                    <p>${audio.fileName}</p>
                    <audio controls src="${pageContext.request.contextPath}/files/raw/${audio.fid}"></audio>
                </div>
            </c:forEach>
        </div>
    </section>

    <section class="card">
        <h2 class="section-title">视频在线播放</h2>
        <div class="media-grid">
            <c:forEach items="${previewVideos}" var="video">
                <div class="media-card">
                    <p>${video.fileName}</p>
                    <video controls width="320" src="${pageContext.request.contextPath}/files/raw/${video.fid}"></video>
                </div>
            </c:forEach>
        </div>
    </section>
</div>
</body>
</html>


