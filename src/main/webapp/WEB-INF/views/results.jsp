<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.mycompany.codeajt.model.User" %>
<%@ page import="com.mycompany.codeajt.model.Opportunity" %>
<%@ page import="java.util.List" %>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    List<Opportunity> opportunities = (List<Opportunity>) request.getAttribute("opportunities");
    String keyword = (String) request.getAttribute("keyword");
    int count = (opportunities != null) ? opportunities.size() : 0;
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Results – Freelance Finder</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        /* ── Results Table ── */
        .results-table-wrapper {
            background: #fff;
            border-radius: 12px;
            box-shadow: 0 2px 16px rgba(0,0,0,.07);
            overflow: hidden;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            font-size: .9rem;
        }

        thead {
            background: #4f46e5;
            color: #fff;
        }

        thead th {
            padding: .9rem 1rem;
            text-align: left;
            font-weight: 600;
            letter-spacing: .03em;
        }

        tbody tr {
            border-bottom: 1px solid #f0f0f0;
            transition: background .15s;
        }

        tbody tr:last-child { border-bottom: none; }
        tbody tr:hover      { background: #f5f3ff; }

        tbody td {
            padding: .85rem 1rem;
            vertical-align: top;
            color: #374151;
        }

        /* Source badge */
        .badge {
            display: inline-block;
            padding: .2rem .65rem;
            border-radius: 20px;
            font-size: .75rem;
            font-weight: 700;
            text-transform: uppercase;
            white-space: nowrap;
        }
        .badge-reddit   { background: #fff1f0; color: #ff4500; }
        .badge-linkedin { background: #e8f4fd; color: #0077b5; }

        /* Title column */
        .td-title { font-weight: 600; color: #1e1b4b; max-width: 220px; }

        /* Description column */
        .td-desc  { color: #6b7280; max-width: 340px; line-height: 1.5; }

        /* Email column */
        .td-email a { color: #059669; font-size: .85rem; }

        /* Link column */
        .td-link a {
            color: #4f46e5;
            font-weight: 600;
            white-space: nowrap;
        }

        /* No results */
        .no-results {
            text-align: center;
            padding: 3rem 1rem;
            color: #9ca3af;
        }
        .no-results span { font-size: 3rem; display: block; margin-bottom: 1rem; }
    </style>
</head>
<body>

<nav class="navbar">
    <span class="brand">&#128269; Freelance Finder</span>
    <nav>
        <a href="${pageContext.request.contextPath}/dashboard">New Search</a>
        <a href="${pageContext.request.contextPath}/logout">Logout</a>
    </nav>
</nav>

<div class="container">

    <div class="results-header">
        <h2>Results for "<%= keyword %>"</h2>
        <span class="results-count"><%= count %> opportunit<%= count == 1 ? "y" : "ies" %> found</span>
    </div>

    <% if (count == 0) { %>
        <div class="no-results">
            <span>&#128269;</span>
            No opportunities found for "<%= keyword %>". Try a different keyword.
            <br><br>
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline">Try Again</a>
        </div>
    <% } else { %>

        <div class="results-table-wrapper">
            <table>
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Source</th>
                        <th>Title</th>
                        <th>Description</th>
                        <th>Contact</th>
                        <th>Link</th>
                    </tr>
                </thead>
                <tbody>
                    <% int i = 1;
                       for (Opportunity opp : opportunities) {
                           String badgeCss = "Reddit".equals(opp.getSource()) ? "badge-reddit" : "badge-linkedin";
                    %>
                    <tr>
                        <td><%= i++ %></td>
                        <td><span class="badge <%= badgeCss %>"><%= opp.getSource() %></span></td>
                        <td class="td-title"><%= opp.getTitle() != null ? opp.getTitle() : "Untitled" %></td>
                        <td class="td-desc">
                            <%= opp.getDescription() != null ? opp.getDescription() : "—" %>
                        </td>
                        <td class="td-email">
                            <% if (opp.getEmail() != null && !opp.getEmail().isBlank()) { %>
                                <a href="mailto:<%= opp.getEmail() %>">&#9993; <%= opp.getEmail() %></a>
                            <% } else { %>
                                <span style="color:#d1d5db;">—</span>
                            <% } %>
                        </td>
                        <td class="td-link">
                            <a href="<%= opp.getLink() %>" target="_blank" rel="noopener noreferrer">
                                View &#8599;
                            </a>
                        </td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>

        <div style="text-align:center; margin-top:1.5rem;">
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline">&#8592; New Search</a>
        </div>

    <% } %>
</div>

<footer>&copy; 2024 Freelance Finder</footer>
</body>
</html>
