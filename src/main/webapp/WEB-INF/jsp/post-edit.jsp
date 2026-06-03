<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Редактировать публикацию — Photogram</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="includes/header.jspf" %>
<div class="container form-page" style="max-width:480px">
    <h1>Редактировать описание</h1>
    <img class="post-image" style="border-radius:8px;margin-bottom:16px"
         src="${pageContext.request.contextPath}${post.imagePath}" alt="">
    <form method="post" action="${pageContext.request.contextPath}/post">
        <input type="hidden" name="action" value="update">
        <input type="hidden" name="id" value="${post.id}">
        <div class="form-group">
            <label for="caption">Описание</label>
            <textarea id="caption" name="caption">${post.caption}</textarea>
        </div>
        <button type="submit" class="btn btn-primary" style="width:100%">Сохранить</button>
    </form>
</div>
</body>
</html>
