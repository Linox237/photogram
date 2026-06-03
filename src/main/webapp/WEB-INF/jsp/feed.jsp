<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Лента — Photogram</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="includes/header.jspf" %>
<div class="container">
    <h1 style="padding:20px 0 12px">Лента</h1>
    <c:if test="${empty posts}">
        <div class="card card-body">
            <p>Лента пуста. Подпишитесь на других пользователей или опубликуйте первое фото.</p>
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/search" style="margin-top:12px">Найти людей</a>
        </div>
    </c:if>
    <div id="feed-list">
        <c:forEach var="post" items="${posts}">
            <%@ include file="includes/post-card.jspf" %>
        </c:forEach>
    </div>
    <div id="feed-sentinel"
         data-page="${page}"
         data-has-more="${hasMore}"
         data-ctx="${pageContext.request.contextPath}"></div>
    <c:if test="${!hasMore && not empty posts}">
        <p class="load-more">Вы посмотрели все публикации</p>
    </c:if>
</div>
<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
