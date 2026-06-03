<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.photogram.util.SessionUtil" %>
<%
    if (SessionUtil.isLoggedIn(request)) {
        response.sendRedirect(request.getContextPath() + "/feed");
    } else {
        request.getRequestDispatcher("/WEB-INF/jsp/welcome.jsp").forward(request, response);
    }
%>
