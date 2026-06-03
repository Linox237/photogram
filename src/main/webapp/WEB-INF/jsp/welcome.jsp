<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Photogram — социальная сеть на фотографиях</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="includes/header.jspf" %>
<section class="hero">
    <h1>Делитесь моментами</h1>
    <p>Учебная социальная сеть на фотографиях — лента, лайки, комментарии и подписки.</p>
    <div class="hero-actions">
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/register">Создать аккаунт</a>
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/login">Войти</a>
    </div>
</section>
<p class="footer-note">Гости могут регистрироваться и просматривать публичные профили.</p>
</body>
</html>
