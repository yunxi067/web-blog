<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>管理后台 · SpaceHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
</head>
<body class="space-body">
<div class="space-page">
    <header class="space-header">
        <div>
            <p class="status-pill">🛠 管理后台</p>
            <h1>SpaceHub 控制台</h1>
            <p class="section-description">审批扩容、管理用户/空间/文件。</p>
        </div>
        <div class="cta-group">
            <a class="btn btn--ghost" href="${pageContext.request.contextPath}/">首页</a>
            <a class="btn btn--primary" href="${pageContext.request.contextPath}/user/logout">退出</a>
        </div>
    </header>

    <c:if test="${not empty message}">
        <div class="alert alert--success">${message}</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert--error">${error}</div>
    </c:if>

    <section class="card">
        <div class="card__header">
            <div>
                <h2 class="section-title" style="margin-bottom:4px;">扩容申请</h2>
                <p class="section-description">下载次数达 ${downloadThreshold}+ 才可申请。</p>
            </div>
            <form method="get" action="${pageContext.request.contextPath}/admin">
                <select class="input" name="status" onchange="this.form.submit()">
                    <option value="">全部状态</option>
                    <option value="PENDING" ${statusFilter == 'PENDING' ? 'selected' : ''}>待审核</option>
                    <option value="APPROVED" ${statusFilter == 'APPROVED' ? 'selected' : ''}>已通过</option>
                    <option value="REJECTED" ${statusFilter == 'REJECTED' ? 'selected' : ''}>已驳回</option>
                </select>
            </form>
        </div>
        <div class="table-responsive">
            <table class="table">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>用户ID</th>
                    <th>当前容量</th>
                    <th>申请容量</th>
                    <th>下载量</th>
                    <th>状态</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${applies}" var="item">
                    <tr>
                        <td>${item.applyId}</td>
                        <td>${item.uid}</td>
                        <td><fmt:formatNumber value="${item.currentSize / 1024 / 1024}" maxFractionDigits="1"/> MB</td>
                        <td><fmt:formatNumber value="${item.applySize / 1024 / 1024}" maxFractionDigits="1"/> MB</td>
                        <td>${item.downloadCount}</td>
                        <td>${item.status}</td>
                        <td>
                            <c:if test="${item.status == 'PENDING'}">
                                <form style="display:inline;" method="post" action="${pageContext.request.contextPath}/admin/apply/${item.applyId}/approve">
                                    <input class="input" type="number" min="${item.currentSize / 1024 / 1024 + 1}" name="newSizeMB" placeholder="新容量(MB)" required>
                                    <input class="input" type="text" name="remark" placeholder="备注">
                                    <button class="btn btn--primary" type="submit">通过</button>
                                </form>
                                <form style="display:inline;" method="post" action="${pageContext.request.contextPath}/admin/apply/${item.applyId}/reject">
                                    <input class="input" type="text" name="remark" placeholder="驳回理由">
                                    <button class="btn btn--ghost" type="submit">驳回</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty applies}">
                    <tr><td colspan="7" style="text-align:center;padding:16px;">暂无申请</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>

    <section class="card">
        <h2 class="section-title" style="margin-bottom:8px;">用户管理</h2>
        <div class="table-responsive">
            <table class="table">
                <thead>
                <tr>
                    <th>UID</th>
                    <th>学号</th>
                    <th>姓名</th>
                    <th>角色</th>
                    <th>状态</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${users}" var="u">
                    <tr>
                        <td>${u.uid}</td>
                        <td>${u.stuNo}</td>
                        <td>${u.uname}</td>
                        <td>${u.role}</td>
                        <td>${u.status}</td>
                        <td>
                            <c:choose>
                                <c:when test="${u.status == 'FROZEN'}">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/user/${u.uid}/unfreeze">
                                        <button class="btn btn--primary" type="submit">解冻</button>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <form method="post" action="${pageContext.request.contextPath}/admin/user/${u.uid}/freeze">
                                        <button class="btn btn--ghost" type="submit">冻结</button>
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

    <section class="card">
        <h2 class="section-title" style="margin-bottom:8px;">空间管理</h2>
        <div class="table-responsive">
            <table class="table">
                <thead>
                <tr>
                    <th>SID</th>
                    <th>UID</th>
                    <th>名称</th>
                    <th>容量 (MB)</th>
                    <th>状态</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${spaces}" var="s">
                    <tr>
                        <td>${s.sid}</td>
                        <td>${s.uid}</td>
                        <td>${s.sname}</td>
                        <td><fmt:formatNumber value="${s.sizeTotal / 1024 / 1024}" maxFractionDigits="1"/></td>
                        <td>${s.status}</td>
                        <td>
                            <c:choose>
                                <c:when test="${s.status == 'FROZEN'}">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/space/${s.sid}/unfreeze">
                                        <button class="btn btn--primary" type="submit">解冻</button>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <form method="post" action="${pageContext.request.contextPath}/admin/space/${s.sid}/freeze">
                                        <button class="btn btn--ghost" type="submit">冻结</button>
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

    <section class="card">
        <h2 class="section-title" style="margin-bottom:8px;">文件审查</h2>
        <div class="table-responsive">
            <table class="table">
                <thead>
                <tr>
                    <th>FID</th>
                    <th>所属用户</th>
                    <th>文件名</th>
                    <th>分类</th>
                    <th>状态</th>
                    <th>操作</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${files}" var="f">
                    <tr>
                        <td>${f.fid}</td>
                        <td>${f.uid}</td>
                        <td>${f.fileName}</td>
                        <td>${f.category} / ${f.subCategory}</td>
                        <td>${f.status}</td>
                        <td class="table-actions">
                            <form method="post" action="${pageContext.request.contextPath}/files/${f.fid}/delete" onsubmit="return confirm('确定删除该文件？');">
                                <button class="btn btn--ghost" type="submit">删除</button>
                            </form>
                            <c:choose>
                                <c:when test="${f.status == 'FROZEN'}">
                                    <form method="post" action="${pageContext.request.contextPath}/files/${f.fid}/unfreeze">
                                        <button class="btn btn--primary" type="submit">解冻</button>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <form method="post" action="${pageContext.request.contextPath}/files/${f.fid}/freeze">
                                        <button class="btn btn--ghost" type="submit">冻结</button>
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
</div>
</body>
</html>



