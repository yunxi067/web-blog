<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>多人空间博文社区</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/main.css">
    <script>
        // 设置全局上下文路径
        window.CONTEXT_PATH = '${pageContext.request.contextPath}';
    </script>
</head>
<body>
<div class="page">
    <header class="app-header">
        <div class="shell app-header__inner">
            <a class="logo" href="${pageContext.request.contextPath}/">SpaceHub</a>
            <nav class="nav">
                <a href="#features">功能亮点</a>
                <a href="#community">社区氛围</a>
                <a href="#cta">立即体验</a>
                <a href="${pageContext.request.contextPath}/hot">热力榜</a>
            </nav>
            <div class="cta-group">
                <c:choose>
                    <c:when test="${not empty loginUser}">
                        <a class="btn btn--ghost" href="${pageContext.request.contextPath}/space/info">个人空间</a>
                        <a class="btn btn--ghost" href="${pageContext.request.contextPath}/notifications" id="notificationLink">
                            通知<span id="notificationBadge" style="display:none; background:#ff4444; color:white; border-radius:10px; padding:2px 6px; font-size:12px; margin-left:4px;"></span>
                        </a>
                        <c:if test="${loginUser.role == 'ADMIN'}">
                            <a class="btn btn--ghost" href="${pageContext.request.contextPath}/admin">管理后台</a>
                        </c:if>
                        <a class="btn btn--primary" href="${pageContext.request.contextPath}/user/logout">退出</a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn--ghost" href="${pageContext.request.contextPath}/user/login">登录</a>
                        <a class="btn btn--primary" href="${pageContext.request.contextPath}/user/register">注册</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </header>

    <main class="shell">
        <section class="hero">
            <div>
                <p class="hero-card__badge">🚀 ${message}</p>
                <h1 class="hero__headline">打造你的多人协作空间与内容星球</h1>
                <p class="hero__description">
                    在这里，你可以记录灵感、展示作品、关注好友动态，
                    借助协作工具让创作更高效，让分享更具影响力。
                </p>
                <div class="hero__stats">
                    <div class="hero-stat">
                        <span class="hero-stat__value">3K+</span>
                        <span class="hero-stat__label">创作者社群</span>
                    </div>
                    <div class="hero-stat">
                        <span class="hero-stat__value">12K+</span>
                        <span class="hero-stat__label">发布博文</span>
                    </div>
                    <div class="hero-stat">
                        <span class="hero-stat__value">99%</span>
                        <span class="hero-stat__label">满意反馈</span>
                    </div>
                </div>
                <div class="cta-group" style="margin-top:28px;">
                    <a class="btn btn--primary" href="${pageContext.request.contextPath}/space/info">
                        <c:choose>
                            <c:when test="${not empty loginUser}">进入我的空间</c:when>
                            <c:otherwise>立即创建空间</c:otherwise>
                        </c:choose>
                    </a>
                    <a class="btn btn--ghost" href="#features">了解更多</a>
                </div>
            </div>
            <div class="hero-card">
                <div class="hero-card__badge">
                    <span>🧑‍🚀 当前状态</span>
                </div>
                <h2 class="hero-card__title">
                    <c:choose>
                        <c:when test="${not empty loginUser}">
                            欢迎回来，${loginUser.uname}！
                        </c:when>
                        <c:otherwise>
                            新朋友，开启创作之旅吧！
                        </c:otherwise>
                    </c:choose>
                </h2>
                <ul class="hero-card__list">
                    <li>✍️ Markdown 博文创作与实时预览</li>
                    <li>🤝 多人协作 & 评论讨论</li>
                    <li>🧩 自定义空间皮肤与模块</li>
                    <li>📊 数据洞察助力内容增长</li>
                </ul>
            </div>
        </section>

        <!-- 社区公开内容展示区 -->
        <section id="public-content" style="margin:48px 0;">
            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:24px;">
                <div>
                    <h2 class="section-title" style="margin-bottom:4px;">社区公开内容</h2>
                    <p class="section-description" style="margin:0;">浏览所有用户分享的公开文件，发现精彩内容</p>
                </div>
                <div>
                    <a class="btn btn--ghost" href="${pageContext.request.contextPath}/hot">查看热力榜</a>
                </div>
            </div>
            
            <c:choose>
                <c:when test="${not empty publicFiles && publicFiles.size() > 0}">
                    <div class="public-files-grid" style="display:grid; grid-template-columns:repeat(auto-fill, minmax(280px, 1fr)); gap:20px; margin-bottom:32px;">
                        <c:forEach items="${publicFiles}" var="file">
                            <c:set var="space" value="${spaceMap[file.sid]}"/>
                            <c:set var="owner" value="${space != null ? userMap[space.uid] : null}"/>
                            <article class="card" style="padding:16px; border:1px solid #e0e0e0; border-radius:8px; transition:transform 0.2s, box-shadow 0.2s;" 
                                     onmouseover="this.style.transform='translateY(-2px)'; this.style.boxShadow='0 4px 12px rgba(0,0,0,0.1)'"
                                     onmouseout="this.style.transform=''; this.style.boxShadow=''">
                                <div style="margin-bottom:12px;">
                                    <c:choose>
                                        <c:when test="${file.fileType != null && file.fileType.startsWith('image/')}">
                                            <a href="${pageContext.request.contextPath}/files/preview/${file.fid}" target="_blank">
                                                <div style="width:100%; height:160px; background:#f5f5f5; border-radius:4px; display:flex; align-items:center; justify-content:center; overflow:hidden;">
                                                    <img src="${pageContext.request.contextPath}/files/raw/${file.fid}" 
                                                         alt="${file.fileName}" 
                                                         style="max-width:100%; max-height:100%; object-fit:cover;"/>
                                                </div>
                                            </a>
                                        </c:when>
                                        <c:when test="${file.fileType != null && (file.fileType.startsWith('audio/') || file.fileType.startsWith('video/'))}">
                                            <a href="${pageContext.request.contextPath}/files/preview/${file.fid}" target="_blank">
                                                <div style="width:100%; height:160px; background:linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius:4px; display:flex; align-items:center; justify-content:center; color:white;">
                                                    <span style="font-size:48px;">
                                                        <c:choose>
                                                            <c:when test="${file.fileType.startsWith('audio/')}">🎵</c:when>
                                                            <c:otherwise>🎬</c:otherwise>
                                                        </c:choose>
                                                    </span>
                                                </div>
                                            </a>
                                        </c:when>
                                        <c:otherwise>
                                            <a href="${pageContext.request.contextPath}/files/download/${file.fid}">
                                                <div style="width:100%; height:160px; background:#f5f5f5; border-radius:4px; display:flex; align-items:center; justify-content:center;">
                                                    <span style="font-size:48px;">📄</span>
                                                </div>
                                            </a>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <h3 style="font-size:14px; font-weight:600; margin:0 0 8px 0; overflow:hidden; text-overflow:ellipsis; white-space:nowrap;" title="${file.fileName}">
                                    ${file.fileName}
                                </h3>
                                <div style="font-size:12px; color:#666; margin-bottom:8px;">
                                    <c:if test="${owner != null}">
                                        <span>👤 ${owner.uname}</span>
                                    </c:if>
                                    <c:if test="${space != null}">
                                        <span style="margin-left:8px;">📂 ${space.sname}</span>
                                    </c:if>
                                </div>
                                <div style="display:flex; justify-content:space-between; align-items:center; font-size:12px; color:#999;">
                                    <span>
                                        <c:if test="${not empty file.category}">
                                            <span class="chip" style="display:inline-block; padding:2px 8px; background:#e3f2fd; color:#1976d2; border-radius:12px; font-size:11px;">${file.category}</span>
                                        </c:if>
                                    </span>
                                    <span>📥 ${file.downloadCount} 次下载</span>
                                </div>
                                <div style="margin-top:12px; display:flex; gap:8px;">
                                    <a class="btn btn--ghost" style="flex:1; text-align:center; padding:6px 12px; font-size:13px;" 
                                       href="${pageContext.request.contextPath}/files/preview/${file.fid}" target="_blank">预览</a>
                                    <a class="btn btn--primary" style="flex:1; text-align:center; padding:6px 12px; font-size:13px;" 
                                       href="${pageContext.request.contextPath}/files/download/${file.fid}">下载</a>
                                    <c:if test="${space != null}">
                                        <a class="btn btn--ghost" style="padding:6px 12px; font-size:13px;" 
                                           href="${pageContext.request.contextPath}/explore/space/${space.sid}">空间</a>
                                    </c:if>
                                </div>
                            </article>
                        </c:forEach>
                    </div>
                    <c:if test="${hasMore}">
                        <div style="text-align:center;">
                            <a class="btn btn--primary" href="${pageContext.request.contextPath}/?page=${currentPage + 1}">加载更多</a>
                        </div>
                    </c:if>
                </c:when>
                <c:otherwise>
                    <div style="text-align:center; padding:48px; background:#f9f9f9; border-radius:8px;">
                        <p style="color:#999; margin:0;">暂无公开内容，成为第一个分享者吧！</p>
                        <a class="btn btn--primary" href="${pageContext.request.contextPath}/user/register" style="margin-top:16px;">立即注册</a>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section id="features" style="margin:48px 0;">
            <h2 class="section-title">功能亮点</h2>
            <p class="section-description">
                无论是个人创作者、团队伙伴还是兴趣社群，都能在这里找到顺手的工作流。
            </p>
            <div class="features">
                <article class="feature-card">
                    <div class="feature-card__icon">01</div>
                    <h3 class="feature-card__title">内容工作台</h3>
                    <p class="feature-card__text">富文本 + Markdown 双模式编辑，草稿自动保存，灵感随写随存。</p>
                </article>
                <article class="feature-card">
                    <div class="feature-card__icon">02</div>
                    <h3 class="feature-card__title">空间自定义</h3>
                    <p class="feature-card__text">主题、模块、导航任你组合，打造真正属于自己的内容主页。</p>
                </article>
                <article class="feature-card">
                    <div class="feature-card__icon">03</div>
                    <h3 class="feature-card__title">互动协作</h3>
                    <p class="feature-card__text">评论、点赞、关注、私信... 丰富互动玩法激活社区氛围。</p>
                </article>
                <article class="feature-card">
                    <div class="feature-card__icon">04</div>
                    <h3 class="feature-card__title">数据洞察</h3>
                    <p class="feature-card__text">实时关注访问趋势、互动热度，助你快速迭代内容策略。</p>
                </article>
            </div>
        </section>

        <section id="community" class="hero-card" style="margin-bottom:48px;">
            <div class="hero-card__badge">🌟 社区精选</div>
            <h2 class="section-title">与优秀创作者并肩</h2>
            <p class="section-description" style="max-width:720px;">
                产品设计、技术分享、生活方式、艺术创作…… 这里聚集着各行各业的灵感达人。
                订阅你爱的人，也让更多人发现你。
            </p>
            <div class="hero__stats">
                <div class="hero-stat">
                    <span class="hero-stat__value">480+</span>
                    <span class="hero-stat__label">专题合集</span>
                </div>
                <div class="hero-stat">
                    <span class="hero-stat__value">1.2K</span>
                    <span class="hero-stat__label">活跃讨论</span>
                </div>
                <div class="hero-stat">
                    <span class="hero-stat__value">24/7</span>
                    <span class="hero-stat__label">即时互动</span>
                </div>
            </div>
        </section>

        <section id="cta" class="cta">
            <h2 class="section-title" style="color:#fff;">准备好加入 SpaceHub 了吗？</h2>
            <p style="color:rgba(255,255,255,0.85); max-width:640px;">
                只需几步即可搭建属于你的内容空间，邀请同事与朋友一起协作，
            </p>
            <div class="cta__actions">
                <c:choose>
                    <c:when test="${not empty loginUser}">
                        <a class="btn btn--primary" href="${pageContext.request.contextPath}/space/info">立即进入个人空间</a>
                        <a class="btn btn--ghost" href="${pageContext.request.contextPath}/user/logout">切换账号</a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn--primary" href="${pageContext.request.contextPath}/user/register">免费注册</a>
                        <a class="btn btn--ghost" href="${pageContext.request.contextPath}/user/login">已有账号？马上登录</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>
    </main>

    <footer class="app-footer">
        <div class="shell app-footer__inner">
            <span>© ${pageContext.request.contextPath == '' ? 'SpaceHub' : 'SpaceHub'} 2025</span>
            <div class="footer-links">
                <a href="#features">产品特性</a>
                <a href="#community">创作者社区</a>
                <a href="mailto:hi@spacehub.com">联系我们</a>
            </div>
        </div>
    </footer>
</div>

<!-- 通知轮询脚本 -->
<div data-logged-in="${not empty loginUser ? 'true' : 'false'}" style="display:none;"></div>
<script src="${pageContext.request.contextPath}/assets/js/notification-polling.js"></script>
<script>
// 初始化通知徽章
(function() {
    <c:set var="initCount" value="${unreadCount != null ? unreadCount : 0}"/>
    var initialUnreadCount = <c:out value="${initCount}"/> || 0;
    var badge = document.getElementById('notificationBadge');
    if (badge && initialUnreadCount > 0) {
        badge.textContent = initialUnreadCount;
        badge.style.display = 'inline';
    }
})();
</script>
</body>
</html>
