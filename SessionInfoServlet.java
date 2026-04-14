package com.ddi;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;

public class SessionInfoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        String path = request.getContextPath();
        HttpSession session = request.getSession(false);

        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Session Info – DDI</title><style>");
        out.println("*{box-sizing:border-box;margin:0;padding:0}");
        out.println("body{font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Arial,sans-serif;background:#f0f2f5;min-height:100vh}");
        out.println(".navbar{background:linear-gradient(135deg,#1F4E79,#2E75B6);color:white;padding:14px 32px;display:flex;align-items:center;justify-content:space-between;box-shadow:0 2px 10px rgba(0,0,0,0.2)}");
        out.println(".nav-logo{font-weight:800;font-size:22px;color:#64B5F6;margin-right:6px}");
        out.println(".container{max-width:750px;margin:40px auto;padding:0 20px}");
        out.println(".card{background:white;border-radius:14px;padding:32px;box-shadow:0 2px 12px rgba(0,0,0,0.08)}");
        out.println("h1{font-size:22px;color:#1F4E79;margin-bottom:20px;font-weight:700}");
        out.println(".status-badge{display:inline-block;padding:6px 18px;border-radius:20px;font-size:13px;font-weight:700;margin-bottom:22px}");
        out.println(".active{background:#d5f5e3;color:#1e8449} .inactive{background:#fdedec;color:#922b21}");
        out.println("table{width:100%;border-collapse:collapse;font-size:14px}");
        out.println("th{background:#1F4E79;color:white;padding:12px 16px;text-align:left;font-weight:600}");
        out.println("td{padding:11px 16px;border-bottom:1px solid #f0f0f0}");
        out.println("td:first-child{font-weight:600;color:#555;width:38%}");
        out.println("tr:hover td{background:#f8faff}");
        out.println(".btn{padding:10px 22px;border:none;border-radius:8px;cursor:pointer;font-size:14px;font-weight:600;text-decoration:none;margin-right:10px;margin-top:20px;display:inline-block;transition:all 0.2s}");
        out.println(".btn-primary{background:#2E75B6;color:white} .btn-primary:hover{background:#1F4E79}");
        out.println(".btn-danger{background:#c0392b;color:white} .btn-danger:hover{background:#96281b}");
        out.println("</style></head><body>");

        out.println("<nav class='navbar'><span><span class='nav-logo'>DDI</span> Session Management</span>"
                  + "<a href='" + path + "/' style='color:white;text-decoration:none;font-size:13px;'>&#8592; Back to Home</a></nav>");
        out.println("<div class='container'><div class='card'>");
        out.println("<h1>Session Management Details</h1>");

        if (session != null && session.getAttribute("username") != null) {
            String username  = (String) session.getAttribute("username");
            String role      = (String) session.getAttribute("role");
            String loginTime = (String) session.getAttribute("loginTime");
            long age = (System.currentTimeMillis() - session.getCreationTime()) / 1000;

            out.println("<span class='status-badge active'>&#10003; SESSION ACTIVE</span>");
            out.println("<table><thead><tr><th>Property</th><th>Value</th></tr></thead><tbody>");
            out.println("<tr><td>Session ID</td><td>" + session.getId() + "</td></tr>");
            out.println("<tr><td>Username</td><td>" + username + "</td></tr>");
            out.println("<tr><td>Role</td><td>" + role + "</td></tr>");
            out.println("<tr><td>Login Time</td><td>" + loginTime + "</td></tr>");
            out.println("<tr><td>Session Created</td><td>" + new Date(session.getCreationTime()) + "</td></tr>");
            out.println("<tr><td>Last Accessed</td><td>" + new Date(session.getLastAccessedTime()) + "</td></tr>");
            out.println("<tr><td>Session Age</td><td>" + age + " seconds</td></tr>");
            out.println("<tr><td>Timeout</td><td>" + session.getMaxInactiveInterval() + " seconds</td></tr>");
            out.println("<tr><td>Is New Session?</td><td>" + session.isNew() + "</td></tr>");
            out.println("</tbody></table>");
            out.println("<a href='" + path + "/' class='btn btn-primary'>Home</a>");
            out.println("<a href='" + path + "/LogoutServlet' class='btn btn-danger'>Logout</a>");
        } else {
            out.println("<span class='status-badge inactive'>&#10007; NO ACTIVE SESSION</span>");
            out.println("<p style='color:#666;margin:12px 0;font-size:14px'>User is not logged in.</p>");
            out.println("<a href='" + path + "/login.html' class='btn btn-primary'>Go to Login</a>");
        }
        out.println("</div></div></body></html>");
    }
}