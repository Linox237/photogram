<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Поиск — Photogram</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="includes/header.jspf" %>
<div class="container">
    <h1 style="padding:20px 0">Поиск</h1>
    <form class="search-form" method="get" action="${pageContext.request.contextPath}/search" style="margin-bottom:20px">
        <input type="search" name="q" value="${query}" placeholder="Логин, имя или текст публикации..." minlength="2" required style="flex:1">
        <button type="submit" class="btn btn-primary">Найти</button>
    </form>

    <c:if test="${not empty query}">
        <div class="search-section">
            <h2>Пользователи</h2>
            <c:if test="${empty users}">
                <p style="color:var(--muted)">Никого не найдено</p>
            </c:if>
            <c:forEach var="u" items="${users}">
                <div class="search-user">
                    <c:set var="avatarPath" value="${u.avatarPath}"/>
                    <c:set var="avatarClass" value="avatar"/>
                    <c:set var="initial" value="${fn:substring(u.username, 0, 1)}"/>
                    <%@ include file="includes/avatar.jspf" %>
                    <a href="${pageContext.request.contextPath}/profile?username=${u.username}">
                        <strong>${u.publicName}</strong> @${u.username}
                    </a>
                </div>
            </c:forEach>
        </div>

        <div class="search-section">
            <h2>Публикации</h2>
            <c:if test="${empty posts}">
                <p style="color:var(--muted)">Публикаций не найдено</p>
            </c:if>
            <c:forEach var="post" items="${posts}">
                <%@ include file="includes/post-card.jspf" %>
            </c:forEach>
        </div>
    </c:if>
</div>
</body>
</html>
