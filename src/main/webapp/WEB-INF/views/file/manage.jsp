<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>文件管理中心</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
</head>
<body class="file-body">
<div class="file-page">
    <header class="file-header">
        <div>
            <p class="status-pill">📂 文件管理中心</p>
            <h1>欢迎，${user.uname}</h1>
            <p class="section-description" style="margin:0;">上传、整理并快速操作你的创作文件。</p>
        </div>
        <div class="cta-group">
            <a class="btn btn--ghost" href="${pageContext.request.contextPath}/space/info">返回空间</a>
            <a class="btn btn--primary" href="${pageContext.request.contextPath}/user/logout">退出</a>
        </div>
    </header>

    <c:if test="${not empty message}">
        <div class="alert alert--success">${message}</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert--error">${error}</div>
    </c:if>

    <section class="card upload-card">
        <div class="upload-card__info">
            <h2 class="section-title" style="margin-bottom:8px;">上传新文件</h2>
            <p class="section-description" style="margin-bottom:16px;">
                支持常见文档、图片与压缩包，单次可附带分类信息并设置公开范围。
            </p>
            <ul class="hero-card__list">
                <li>⚡️ 支持 200MB 以内的文件</li>
                <li>🏷️ 分类可用于快速筛选</li>
                <li>🔐 可配置公开 / 私密状态</li>
            </ul>
        </div>
        <form class="upload-form" method="post" action="${pageContext.request.contextPath}/files/upload" enctype="multipart/form-data">
            <label class="field file-picker">
                <span>上传文件</span>
                <small>点击或拖拽文件到此区域</small>
                <input type="file" name="file" required>
            </label>
            <div class="field">
                <label for="category">一级分类</label>
                <input class="input" id="category" type="text" name="category" placeholder="如：课程 / 项目">
            </div>
            <div class="field">
                <label for="subCategory">二级分类</label>
                <input class="input" id="subCategory" type="text" name="subCategory" placeholder="如：实验一 / 草稿箱">
            </div>
            <div class="field">
                <label for="isPublic">可见范围</label>
                <select class="input" id="isPublic" name="isPublic">
                    <option value="true">公开</option>
                    <option value="false">私密</option>
                </select>
            </div>
            <button class="btn btn--primary" type="submit">开始上传</button>
        </form>
    </section>

    <section class="card">
        <div class="card__header">
            <div>
                <h2 class="section-title" style="margin-bottom:4px;">文件列表</h2>
                <p class="section-description" style="margin:0;">按分类筛选或直接操作下方文件。</p>
            </div>
            <form class="filters" method="get" action="${pageContext.request.contextPath}/files">
                <input class="input" type="text" name="category" placeholder="一级分类"
                       value="${category != null ? category : ''}">
                <input class="input" type="text" name="subCategory" placeholder="二级分类"
                       value="${subCategory != null ? subCategory : ''}">
                <button class="btn btn--ghost" type="submit">筛选</button>
                <a class="btn btn--primary" style="text-decoration:none;" href="${pageContext.request.contextPath}/files">重置</a>
            </form>
        </div>

        <div class="table-responsive">
            <table class="table">
                <thead>
                <tr>
                    <th>文件名</th>
                    <th>分类</th>
                    <th>大小</th>
                    <th>状态</th>
                    <th>下载数</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${files}" var="item">
                    <tr>
                        <td>${item.fileName}</td>
                        <td>
                            <span class="chip">${item.category}</span>
                            <c:if test="${not empty item.subCategory}">
                                <span class="chip chip--success">${item.subCategory}</span>
                            </c:if>
                        </td>
                        <td><fmt:formatNumber value="${item.fileSize / 1024}" maxFractionDigits="1"/> KB</td>
                        <td>
                            <span class="chip ${item.status == 'FROZEN' ? 'chip--danger' : 'chip--success'}">
                                ${item.status}
                            </span>
                        </td>
                        <td>${item.downloadCount}</td>
                        <td>
                            <div class="table-actions">
                                <a class="btn btn--ghost" href="${pageContext.request.contextPath}/files/download/${item.fid}">下载</a>
                        <a class="btn btn--ghost" href="${pageContext.request.contextPath}/files/preview/${item.fid}">预览</a>
                                <form method="post" action="${pageContext.request.contextPath}/files/${item.fid}/delete"
                                      onsubmit="return confirm('确定删除该文件？');">
                                    <button class="btn btn--ghost" type="submit">删除</button>
                                </form>
                                <form method="post" action="${pageContext.request.contextPath}/files/${item.fid}/rename">
                                    <input class="input" type="text" name="newName" placeholder="新文件名">
                                    <button class="btn btn--ghost" type="submit">重命名</button>
                                </form>
                                <form method="post" action="${pageContext.request.contextPath}/files/${item.fid}/category">
                                    <input class="input" type="text" name="category" placeholder="一级分类">
                                    <input class="input" type="text" name="subCategory" placeholder="二级分类">
                                    <button class="btn btn--ghost" type="submit">调整分类</button>
                                </form>
                                <c:if test="${user.role == 'ADMIN'}">
                                    <c:choose>
                                        <c:when test="${item.status == 'FROZEN'}">
                                            <form method="post" action="${pageContext.request.contextPath}/files/${item.fid}/unfreeze">
                                                <button class="btn btn--primary" type="submit">解冻</button>
                                            </form>
                                        </c:when>
                                        <c:otherwise>
                                            <form method="post" action="${pageContext.request.contextPath}/files/${item.fid}/freeze">
                                                <button class="btn btn--ghost" type="submit">冻结</button>
                                            </form>
                                        </c:otherwise>
                                    </c:choose>
                                </c:if>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty files}">
                    <tr>
                        <td colspan="6" style="text-align:center; padding:24px;">暂无文件，立即上传首个作品吧！</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</div>
</body>
</html>


