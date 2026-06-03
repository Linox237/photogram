<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Новая публикация — Photogram</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="includes/header.jspf" %>
<div class="container form-page" style="max-width:480px">
    <h1>Новая публикация</h1>
    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/post" enctype="multipart/form-data">
        <div class="form-group">
            <label for="image">Фото (JPEG, PNG)</label>
            <input type="file" id="image" name="image" accept="image/jpeg,image/png" required>
        </div>
        <div class="form-group">
            <label for="caption">Описание</label>
            <textarea id="caption" name="caption" placeholder="Подпись к фото..."></textarea>
        </div>
        <button type="submit" class="btn btn-primary" style="width:100%">Опубликовать</button>
    </form>
</div>
</body>
</html>
