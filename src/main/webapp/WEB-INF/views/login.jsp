<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login – Freelance Finder</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<nav class="navbar">
    <span class="brand">&#128269; Freelance Finder</span>
    <nav>
        <a href="${pageContext.request.contextPath}/signup">Sign Up</a>
    </nav>
</nav>

<div class="auth-wrapper">
    <div class="auth-card">
        <h2>Welcome Back</h2>

        <%-- Success message after registration --%>
        <% if ("true".equals(request.getParameter("registered"))) { %>
            <div class="alert alert-success">Account created! Please log in.</div>
        <% } %>

        <%-- Error message --%>
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-error">${error}</div>
        <% } %>

        <form method="post" action="${pageContext.request.contextPath}/login" novalidate>
            <div class="form-group">
                <label for="email">Email Address</label>
                <input type="email" id="email" name="email" placeholder="you@example.com"
                       value="${param.email}" required>
            </div>
            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" placeholder="••••••••" required>
            </div>
            <button type="submit" class="btn btn-primary">Login</button>
        </form>

        <p style="text-align:center; margin-top:1.2rem; font-size:.9rem; color:#6b7280;">
            Don't have an account?
            <a href="${pageContext.request.contextPath}/signup">Sign Up</a>
        </p>
    </div>
</div>

<footer>&copy; 2024 Freelance Finder</footer>
</body>
</html>
