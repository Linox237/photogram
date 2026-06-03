<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:forEach var="post" items="${posts}">
    <%@ include file="includes/post-card.jspf" %>
</c:forEach>
<div id="feed-sentinel"
     data-page="${page}"
     data-has-more="${hasMore}"
     data-ctx="${pageContext.request.contextPath}"></div>
