<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${profileUser.publicName} — Photogram</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="includes/header.jspf" %>
<div class="wide-container">
    <div class="profile-header">
        <c:set var="avatarPath" value="${profileUser.avatarPath}"/>
        <c:set var="avatarClass" value="avatar-lg"/>
        <c:set var="initial" value="${fn:substring(profileUser.username, 0, 1)}"/>
        <%@ include file="includes/avatar.jspf" %>
        <div>
            <h1>${profileUser.publicName}</h1>
            <p style="color:var(--muted)">@${profileUser.username}</p>
            <div class="profile-stats">
                <span>${profileUser.postsCount} публикаций</span>
                <a href="${pageContext.request.contextPath}/profile/followers?username=${profileUser.username}">
                    <span>${profileUser.followersCount} подписчиков</span>
                </a>
                <a href="${pageContext.request.contextPath}/profile/following?username=${profileUser.username}">
                    <span>${profileUser.followingCount} подписок</span>
                </a>
            </div>
            <c:if test="${not empty profileUser.bio}">
                <p style="margin-top:8px">${profileUser.bio}</p>
            </c:if>
            <div style="margin-top:12px;display:flex;gap:8px;flex-wrap:wrap">
                <c:if test="${isOwnProfile}">
                    <a class="btn btn-outline" href="${pageContext.request.contextPath}/profile/edit">Редактировать</a>
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/post/new">Новая публикация</a>
                </c:if>
                <c:if test="${!isOwnProfile && not empty sessionScope.currentUser}">
                    <form method="post" action="${pageContext.request.contextPath}/follow" style="display:inline">
                        <input type="hidden" name="userId" value="${profileUser.id}">
                        <input type="hidden" name="username" value="${profileUser.username}">
                        <c:choose>
                            <c:when test="${isFollowing}">
                                <input type="hidden" name="action" value="unfollow">
                                <button type="submit" class="btn btn-outline">Отписаться</button>
                            </c:when>
                            <c:otherwise>
                                <button type="submit" class="btn btn-primary">Подписаться</button>
                            </c:otherwise>
                        </c:choose>
                    </form>
                </c:if>
            </div>
        </div>
    </div>
    <c:if test="${empty posts}">
        <p class="footer-note">Публикаций пока нет</p>
    </c:if>
    <div class="profile-grid">
        <c:forEach var="post" items="${posts}">
            <a href="${pageContext.request.contextPath}/post?id=${post.id}">
                <img src="${pageContext.request.contextPath}${post.imagePath}" alt="">
            </a>
        </c:forEach>
    </div>
</div>
</body>
</html>
