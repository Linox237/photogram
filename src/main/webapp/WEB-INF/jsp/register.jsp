<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Регистрация — Photogram</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="includes/header.jspf" %>
<div class="container form-page">
    <h1>Регистрация</h1>
    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/register">
        <div class="form-group">
            <label for="username">Логин</label>
            <input type="text" id="username" name="username" value="${username}" required minlength="3">
        </div>
        <div class="form-group">
            <label for="email">Email</label>
            <input type="email" id="email" name="email" value="${email}" required>
        </div>
        <div class="form-group">
            <label for="password">Пароль</label>
            <input type="password" id="password" name="password" required minlength="6">
        </div>
        <div class="form-group">
            <label for="confirm">Повторите пароль</label>
            <input type="password" id="confirm" name="confirm" required minlength="6">
        </div>
        <button type="submit" class="btn btn-primary" style="width:100%">Зарегистрироваться</button>
    </form>
    <p style="text-align:center;margin-top:16px">
        Уже есть аккаунт? <a href="${pageContext.request.contextPath}/login">Войти</a>
    </p>
</div>
</body>
</html>
