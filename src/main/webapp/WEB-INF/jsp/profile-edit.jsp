<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Настройки профиля — Photogram</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="includes/header.jspf" %>
<div class="container form-page" style="max-width:480px">
    <h1>Редактирование профиля</h1>
    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/profile/edit" enctype="multipart/form-data">
        <div class="form-group">
            <label for="avatar">Аватар (JPEG, PNG)</label>
            <input type="file" id="avatar" name="avatar" accept="image/jpeg,image/png">
        </div>
        <div class="form-group">
            <label for="displayName">Отображаемое имя</label>
            <input type="text" id="displayName" name="displayName" value="${profileUser.displayName}">
        </div>
        <div class="form-group">
            <label for="bio">О себе</label>
            <textarea id="bio" name="bio">${profileUser.bio}</textarea>
        </div>
        <button type="submit" class="btn btn-primary" style="width:100%">Сохранить</button>
    </form>
</div>
</body>
</html>
