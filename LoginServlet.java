package com.ddi;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class LoginServlet extends HttpServlet {

    private static final Map<String, String[]> USERS = new HashMap<>();

    static {
        USERS.put("admin",  new String[]{"admin123",  "ADMIN"});
        USERS.put("doctor", new String[]{"doctor123", "DOCTOR"});
        USERS.put("pharma", new String[]{"pharma123", "PHARMACIST"});
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String path     = request.getContextPath();

        if (username != null && USERS.containsKey(username) &&
                USERS.get(username)[0].equals(password)) {
            HttpSession old = request.getSession(false);
            if (old != null) old.invalidate();

            HttpSession session = request.getSession(true);
            session.setAttribute("username",  username);
            session.setAttribute("role",      USERS.get(username)[1]);
            session.setAttribute("loginTime", new Date().toString());
            session.setMaxInactiveInterval(30 * 60);
            response.sendRedirect(path + "/");
        } else {
            response.sendRedirect(path + "/login.html?error=true");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/login.html");
    }
}