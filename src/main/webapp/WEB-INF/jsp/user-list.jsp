<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${listTitle} — Photogram</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="includes/header.jspf" %>
<div class="container">
    <h1 style="padding:20px 0">${listTitle}</h1>
    <p><a href="${pageContext.request.contextPath}/profile?username=${param.username}">← Назад к профилю</a></p>
    <div class="card card-body">
        <c:if test="${empty userList}">
            <p style="color:var(--muted)">Список пуст</p>
        </c:if>
        <c:forEach var="u" items="${userList}">
            <div class="user-list-item">
                <c:set var="avatarPath" value="${u.avatarPath}"/>
                <c:set var="avatarClass" value="avatar"/>
                <c:set var="initial" value="${fn:substring(u.username, 0, 1)}"/>
                <%@ include file="includes/avatar.jspf" %>
                <a href="${pageContext.request.contextPath}/profile?username=${u.username}">
                    <strong>${u.publicName}</strong><br>
                    <span style="color:var(--muted)">@${u.username}</span>
                </a>
            </div>
        </c:forEach>
    </div>
</div>
</body>
</html>
