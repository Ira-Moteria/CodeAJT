package com.mycompany.codeajt.controller;

import com.mycompany.codeajt.model.Opportunity;
import com.mycompany.codeajt.model.User;
import com.mycompany.codeajt.service.OpportunityService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Dashboard controller:
 *  GET  → show the niche input form
 *  POST → fetch opportunities and forward to results view
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final OpportunityService opportunityService = new OpportunityService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!isLoggedIn(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!isLoggedIn(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String keyword = req.getParameter("keyword");

        if (keyword == null || keyword.isBlank()) {
            req.setAttribute("error", "Please enter a niche or domain.");
            req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
            return;
        }

        List<Opportunity> opportunities = opportunityService.findOpportunities(keyword.trim());

        req.setAttribute("keyword", keyword.trim());
        req.setAttribute("opportunities", opportunities);
        req.getRequestDispatcher("/WEB-INF/views/results.jsp").forward(req, resp);
    }

    private boolean isLoggedIn(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute("user") != null;
    }
}
