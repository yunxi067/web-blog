<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>扩容申请 · SpaceHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
</head>
<body class="space-body">
<div class="space-page">
    <header class="space-header">
        <div>
            <p class="status-pill">📦 扩容申请</p>
            <h1>空间容量申请</h1>
            <p class="section-description">下载次数达到 ${downloadThreshold} 次即可申请扩容。</p>
        </div>
        <div class="cta-group">
            <a class="btn btn--ghost" href="${pageContext.request.contextPath}/space/info">返回空间</a>
            <a class="btn btn--primary" href="${pageContext.request.contextPath}/files">管理文件</a>
        </div>
    </header>

    <c:if test="${not empty message}">
        <div class="alert alert--success">${message}</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert--error">${error}</div>
    </c:if>

    <c:if test="${space != null}">
        <section class="card">
            <h2 class="section-title" style="margin-bottom:16px;">当前容量概览</h2>
            <div class="space-stats">
                <article class="stat-card">
                    <p class="stat-card__label">总容量</p>
                    <p class="stat-card__value"><fmt:formatNumber value="${space.sizeTotal / 1024 / 1024}" maxFractionDigits="1"/> MB</p>
                </article>
                <article class="stat-card">
                    <p class="stat-card__label">已用/剩余</p>
                    <p class="stat-card__value">
                        <fmt:formatNumber value="${space.sizeUsed / 1024 / 1024}" maxFractionDigits="1"/> /
                        <fmt:formatNumber value="${(space.sizeTotal - space.sizeUsed) / 1024 / 1024}" maxFractionDigits="1"/> MB
                    </p>
                </article>
                <article class="stat-card">
                    <p class="stat-card__label">累计下载</p>
                    <p class="stat-card__value">${space.downloadTotal}</p>
                    <p class="stat-card__label">需 ≥ ${downloadThreshold}</p>
                </article>
            </div>
        </section>

        <section class="card">
            <h2 class="section-title" style="margin-bottom:12px;">提交扩容申请</h2>
            <c:if test="${space.downloadTotal < downloadThreshold}">
                <div class="alert alert--error">
                    下载次数不足，当前为 ${space.downloadTotal}，需达到 ${downloadThreshold} 次。
                </div>
            </c:if>
            <form class="upload-form" method="post" action="${pageContext.request.contextPath}/space/apply">
                <div class="field">
                    <label for="targetSizeMB">申请后总容量（MB）</label>
                    <input class="input" type="number" id="targetSizeMB" name="targetSizeMB"
                           min="${space.sizeTotal / 1024 / 1024 + 1}"
                           placeholder="例如：20（MB）" required>
                </div>
                <div class="field">
                    <label for="reason">申请理由</label>
                    <textarea class="input" id="reason" name="reason" rows="3" placeholder="简单描述扩容原因"></textarea>
                </div>
                <button class="btn btn--primary" type="submit"
                        <c:if test="${space.downloadTotal < downloadThreshold}">disabled</c:if>>
                    提交申请
                </button>
            </form>
        </section>
    </c:if>

    <section class="card">
        <h2 class="section-title" style="margin-bottom:12px;">历史申请记录</h2>
        <div class="table-responsive">
            <table class="table">
                <thead>
                <tr>
                    <th>申请时间</th>
                    <th>当前容量 (MB)</th>
                    <th>申请容量 (MB)</th>
                    <th>状态</th>
                    <th>审批备注</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${applies}" var="item">
                    <tr>
                        <td><fmt:formatDate value="${item.createdAtAsDate}" pattern="yyyy-MM-dd HH:mm"/></td>
                        <td><fmt:formatNumber value="${item.currentSize / 1024 / 1024}" maxFractionDigits="1"/></td>
                        <td><fmt:formatNumber value="${item.applySize / 1024 / 1024}" maxFractionDigits="1"/></td>
                        <td>${item.status}</td>
                        <td>${item.reviewRemark}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty applies}">
                    <tr>
                        <td colspan="5" style="text-align:center;padding:16px;">暂无申请记录</td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</div>
</body>
</html>



