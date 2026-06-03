<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Публикация — Photogram</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="includes/header.jspf" %>
<div class="container">
    <article class="card">
        <div class="post-header">
            <c:set var="avatarPath" value="${post.authorAvatarPath}"/>
            <c:set var="avatarClass" value="avatar"/>
            <c:set var="initial" value="${fn:substring(post.authorUsername, 0, 1)}"/>
            <%@ include file="includes/avatar.jspf" %>
            <a href="${pageContext.request.contextPath}/profile?username=${post.authorUsername}" class="name">
                ${post.authorPublicName}
            </a>
        </div>
        <img class="post-image" src="${pageContext.request.contextPath}${post.imagePath}" alt="Публикация">
        <div class="post-actions">
            <c:if test="${not empty sessionScope.currentUser}">
                <form class="like-form" method="post" action="${pageContext.request.contextPath}/like">
                    <input type="hidden" name="postId" value="${post.id}">
                    <input type="hidden" name="redirect" value="${pageContext.request.contextPath}/post?id=${post.id}">
                    <button type="submit" class="like-btn ${post.likedByCurrentUser ? 'liked' : ''}">&#10084;</button>
                </form>
            </c:if>
            <div class="post-stats">${post.likesCount} отметок «Нравится» · ${post.commentsCount} комментариев</div>
            <c:if test="${not empty post.caption}">
                <div class="post-caption"><strong>${post.authorPublicName}</strong> ${post.caption}</div>
            </c:if>
            <c:if test="${isOwner}">
                <div style="margin-top:12px;display:flex;gap:8px">
                    <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/post/edit?id=${post.id}">Изменить описание</a>
                    <form method="post" action="${pageContext.request.contextPath}/post" onsubmit="return confirm('Удалить публикацию?');">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${post.id}">
                        <button type="submit" class="btn btn-danger btn-sm">Удалить</button>
                    </form>
                </div>
            </c:if>
        </div>
    </article>

    <div class="card card-body">
        <h2 style="font-size:1.1rem;margin-bottom:12px">Комментарии</h2>
        <c:forEach var="c" items="${comments}">
            <div class="comment">
                <a href="${pageContext.request.contextPath}/profile?username=${c.authorUsername}"><span class="comment-author">${c.authorPublicName}</span></a>
                <span>${c.text}</span>
                <c:if test="${not empty sessionScope.currentUser && sessionScope.currentUser.id == c.userId}">
                    <div class="comment-actions">
                        <details style="display:inline">
                            <summary class="btn btn-outline btn-sm" style="cursor:pointer;list-style:none">Изменить</summary>
                            <form method="post" action="${pageContext.request.contextPath}/comment" style="margin-top:8px">
                                <input type="hidden" name="action" value="update">
                                <input type="hidden" name="postId" value="${post.id}">
                                <input type="hidden" name="commentId" value="${c.id}">
                                <input type="text" name="text" value="${c.text}" required maxlength="500" style="width:100%;padding:8px;margin-bottom:6px">
                                <button type="submit" class="btn btn-primary btn-sm">Сохранить</button>
                            </form>
                        </details>
                        <form method="post" action="${pageContext.request.contextPath}/comment" style="display:inline">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="postId" value="${post.id}">
                            <input type="hidden" name="commentId" value="${c.id}">
                            <button type="submit" class="btn btn-outline btn-sm">Удалить</button>
                        </form>
                    </div>
                </c:if>
            </div>
        </c:forEach>
        <c:if test="${empty comments}">
            <p style="color:var(--muted)">Комментариев пока нет</p>
        </c:if>

        <c:if test="${not empty sessionScope.currentUser}">
            <form class="comment-form" method="post" action="${pageContext.request.contextPath}/comment">
                <input type="hidden" name="action" value="add">
                <input type="hidden" name="postId" value="${post.id}">
                <input type="text" name="text" placeholder="Добавить комментарий..." required maxlength="500">
                <button type="submit" class="btn btn-primary btn-sm">Отправить</button>
            </form>
        </c:if>
        <c:if test="${empty sessionScope.currentUser}">
            <p style="margin-top:12px"><a href="${pageContext.request.contextPath}/login">Войдите</a>, чтобы комментировать</p>
        </c:if>
    </div>
</div>
</body>
</html>
