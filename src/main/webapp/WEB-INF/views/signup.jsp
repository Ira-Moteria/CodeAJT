<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign Up – Freelance Finder</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<nav class="navbar">
    <span class="brand">&#128269; Freelance Finder</span>
    <nav>
        <a href="${pageContext.request.contextPath}/login">Login</a>
    </nav>
</nav>

<div class="auth-wrapper">
    <div class="auth-card">
        <h2>Create an Account</h2>

        <%-- Error message --%>
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-error">${error}</div>
        <% } %>

        <form method="post" action="${pageContext.request.contextPath}/signup" novalidate>
            <div class="form-group">
                <label for="name">Full Name</label>
                <input type="text" id="name" name="name" placeholder="John Doe"
                       value="${param.name}" required>
            </div>
            <div class="form-group">
                <label for="email">Email Address</label>
                <input type="email" id="email" name="email" placeholder="you@example.com"
                       value="${param.email}" required>
            </div>
            <div class="form-group">
                <label for="password">Password <small>(min 6 characters)</small></label>
                <input type="password" id="password" name="password" placeholder="••••••••" required>
            </div>
            <button type="submit" class="btn btn-primary">Create Account</button>
        </form>

        <p style="text-align:center; margin-top:1.2rem; font-size:.9rem; color:#6b7280;">
            Already have an account?
            <a href="${pageContext.request.contextPath}/login">Login</a>
        </p>
    </div>
</div>

<footer>&copy; 2024 Freelance Finder</footer>
</body>
</html>
