<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.mycompany.codeajt.model.User" %>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard – Freelance Finder</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<nav class="navbar">
    <span class="brand">&#128269; Freelance Finder</span>
    <nav>
        <span style="color:#c7d2fe; font-size:.9rem;">Hi, <%= currentUser.getName() %></span>
        <a href="${pageContext.request.contextPath}/logout">Logout</a>
    </nav>
</nav>

<div class="container">
    <div class="search-card">
        <h2>Find Freelancing Opportunities</h2>
        <p>Enter your niche or domain to discover real-time opportunities from Reddit and LinkedIn.</p>

        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-error" style="max-width:420px; margin: 0 auto 1rem;">${error}</div>
        <% } %>

        <form method="post" action="${pageContext.request.contextPath}/dashboard">
            <div class="search-row">
                <input type="text" name="keyword" placeholder="e.g. AI, Web Development, Graphic Design"
                       required autofocus>
                <button type="submit" class="btn btn-primary" style="width:auto;">Search</button>
            </div>
        </form>

        <p style="margin-top:1.5rem; font-size:.85rem; color:#9ca3af;">
            Searches <strong>r/forhire</strong> on Reddit and LinkedIn job listings simultaneously.
        </p>
    </div>
</div>

<footer>&copy; 2024 Freelance Finder</footer>
</body>
</html>
