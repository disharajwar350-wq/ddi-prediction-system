package com.ddi.controller;

import com.ddi.entity.*;
import com.ddi.jdbc.DrugJdbcDAO;
import com.ddi.service.DrugService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@RestController
public class DrugController {

    @Autowired
    private DrugService drugService;

    @Autowired
    private DrugJdbcDAO drugJdbcDAO;

    // ─────────────────────────────────────
    // HOME PAGE
    // ─────────────────────────────────────
    @GetMapping("/")
    public String home(HttpServletRequest request,
                       HttpServletResponse response) throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return null;
        }

        String username = (String) session.getAttribute("username");
        String role     = (String) session.getAttribute("role");
        int total       = drugJdbcDAO.countDrugs();

        // Only fetch latest 10 interactions instead of all
        List<Interaction> interactions = drugService.getRecentInteractions();
        long totalInteractions         = drugService.countInteractions();

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><title>DDI Predictor</title>");
        sb.append("<style>");
        sb.append("*{margin:0;padding:0;box-sizing:border-box}");
        sb.append("body{font-family:Arial;background:#f5f7fa}");
        sb.append(".navbar{background:#1F4E79;color:white;padding:15px 30px;display:flex;justify-content:space-between;align-items:center}");
        sb.append(".navbar h2{margin:0;font-size:20px}");
        sb.append(".nav-right{display:flex;align-items:center;gap:10px}");
        sb.append(".content{padding:30px}");
        sb.append("h2{color:#2E75B6;margin-top:20px}");
        sb.append(".stat{background:#1F4E79;color:white;padding:15px 30px;border-radius:8px;display:inline-block;margin:10px}");
        sb.append("table{border-collapse:collapse;width:100%;margin-top:15px}");
        sb.append("th{background:#1F4E79;color:white;padding:10px;text-align:left}");
        sb.append("td{padding:8px;border:1px solid #ddd}");
        sb.append("tr:nth-child(even){background:#EBF3FB}");
        sb.append(".btn{background:#2E75B6;color:white;padding:8px 16px;border:none;border-radius:4px;cursor:pointer;text-decoration:none;display:inline-block}");
        sb.append(".HIGH{color:white;background:#c0392b;padding:3px 10px;border-radius:4px}");
        sb.append(".MODERATE{color:white;background:#e67e22;padding:3px 10px;border-radius:4px}");
        sb.append(".LOW{color:white;background:#27ae60;padding:3px 10px;border-radius:4px}");
        sb.append(".INCREASE{color:white;background:#c0392b;padding:3px 10px;border-radius:4px}");
        sb.append(".DECREASE{color:white;background:#e67e22;padding:3px 10px;border-radius:4px}");
        sb.append(".btn-red{background:#c0392b;color:white;padding:8px 15px;border-radius:4px;text-decoration:none;font-size:13px}");
        sb.append(".btn-blue{background:#2980b9;color:white;padding:8px 15px;border-radius:4px;text-decoration:none;font-size:13px}");
        sb.append(".badge{display:inline-block;padding:3px 10px;border-radius:4px;font-size:12px;font-weight:bold;color:white}");
        sb.append(".ADMIN{background:#c0392b}");
        sb.append(".DOCTOR{background:#2980b9}");
        sb.append(".PHARMACIST{background:#27ae60}");
        sb.append(".info-bar{background:#e8f4fd;border-left:4px solid #2E75B6;padding:10px 16px;");
        sb.append("border-radius:4px;margin-top:15px;font-size:13px;color:#1F4E79}");
        sb.append("</style></head><body>");

        // Navbar
        sb.append("<div class='navbar'>");
        sb.append("<h2>💊 DDI Severity Predictor</h2>");
        sb.append("<div class='nav-right'>");
        sb.append("<span style='font-size:14px'>👤 " + username + "</span>");
        sb.append("<span class='badge " + role + "'>" + role + "</span>");
        sb.append("<a href='" + request.getContextPath() + "/SessionInfoServlet' class='btn-blue'>Session Info</a>");
        sb.append("<a href='" + request.getContextPath() + "/LogoutServlet' class='btn-red'>Logout</a>");
        sb.append("</div></div>");

        // Stats
        sb.append("<div class='content'>");
        sb.append("<div class='stat'>Total Drugs: " + total + "</div>");
        sb.append("<div class='stat'>Total Interactions: " + totalInteractions + "</div>");

        // Search
        sb.append("<h2>Search Drugs (JDBC)</h2>");
        sb.append("<form action='" + request.getContextPath() + "/search' method='get'>");
        sb.append("<input type='text' name='keyword' placeholder='e.g. Aspirin' "
                + "style='padding:8px;width:250px;border:1px solid #ccc;border-radius:4px'/>");
        sb.append("<button type='submit' style='background:#2E75B6;color:white;padding:8px 16px;"
                + "border:none;border-radius:4px;cursor:pointer;margin-left:5px'>Search</button>");
        sb.append("</form>");

        // Predict
        sb.append("<h2>Check Drug Interaction</h2>");
        sb.append("<a href='" + request.getContextPath() + "/predict' class='btn'>Predict Interaction</a>");

        // Recent History
        sb.append("<h2>Recent Interaction History</h2>");
        sb.append("<div class='info-bar'>Showing latest 10 of " + totalInteractions + " total interactions.</div>");

        if (interactions.isEmpty()) {
            sb.append("<p style='margin-top:15px'>No interactions yet.</p>");
        } else {
            sb.append("<table><tr><th>#</th><th>Drug 1</th><th>Drug 2</th>"
                    + "<th>Severity</th><th>Description</th><th>Action</th></tr>");
            for (Interaction i : interactions) {
                String sev = i.getSeverity() != null ? i.getSeverity() : "UNKNOWN";
                sb.append("<tr><td>" + i.getId() + "</td><td>"
                        + i.getDrug1().getName() + "</td><td>"
                        + i.getDrug2().getName() + "</td><td>"
                        + "<span class='" + sev + "'>" + sev + "</span></td><td>"
                        + i.getDescription() + "</td><td>"
                        + "<form action='" + request.getContextPath() + "/delete/" + i.getId() + "' method='post'>"
                        + "<button style='background:#c0392b;color:white;padding:6px 12px;"
                        + "border:none;border-radius:4px;cursor:pointer'>Delete</button>"
                        + "</form></td></tr>");
            }
            sb.append("</table>");
        }
        sb.append("</div></body></html>");
        return sb.toString();
    }

    // ─────────────────────────────────────
    // SEARCH PAGE
    // ─────────────────────────────────────
    @GetMapping("/search")
    public String search(@RequestParam String keyword,
                         HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return null;
        }

        int total = drugJdbcDAO.countDrugs();
        List<Drug> results = drugJdbcDAO.searchDrugs(keyword);

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><title>Search – DDI</title><style>"
                + "body{font-family:Arial;margin:30px;background:#f5f7fa}"
                + "h1{color:#1F4E79}"
                + "table{border-collapse:collapse;width:100%}"
                + "th{background:#1F4E79;color:white;padding:10px;text-align:left}"
                + "td{padding:8px;border:1px solid #ddd}"
                + "tr:nth-child(even){background:#EBF3FB}"
                + "</style></head><body>");
        sb.append("<h1>Results for: " + keyword + "</h1>");
        sb.append("<div style='background:#1F4E79;color:white;padding:15px 30px;"
                + "border-radius:8px;display:inline-block;margin:10px'>"
                + "Total Drugs: " + total + "</div>");

        if (results.isEmpty()) {
            sb.append("<p style='margin-top:15px'>No drugs found.</p>");
        } else {
            sb.append("<table><tr><th>DrugBank ID</th><th>Name</th><th>Groups</th>"
                    + "<th>Formula</th><th>Mol.Weight</th></tr>");
            for (Drug d : results) {
                sb.append("<tr><td>" + d.getDrugbankId() + "</td><td>"
                        + d.getName() + "</td><td>"
                        + d.getDrugGroups() + "</td><td>"
                        + d.getFormula() + "</td><td>"
                        + d.getMolWeight() + "</td></tr>");
            }
            sb.append("</table>");
        }
        sb.append("<br><a href='" + request.getContextPath() + "/' "
                + "style='background:#2E75B6;color:white;padding:8px 16px;"
                + "border-radius:4px;text-decoration:none'>Back to Home</a>");
        sb.append("</body></html>");
        return sb.toString();
    }

    // ─────────────────────────────────────
    // PREDICT FORM
    // ─────────────────────────────────────
    @GetMapping("/predict")
    public String predictForm(HttpServletRequest request,
                              HttpServletResponse response) throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return null;
        }

        List<Drug> drugs = drugService.getAllDrugs();

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><title>Predict – DDI</title><style>"
                + "body{font-family:Arial;margin:30px;background:#f5f7fa}"
                + "h1{color:#1F4E79}"
                + "label{font-weight:bold;display:block;margin-top:15px;color:#2E75B6}"
                + "select{padding:10px;width:400px;margin-top:5px;border:1px solid #ccc;"
                + "border-radius:4px;font-size:14px}"
                + "</style></head><body>");
        sb.append("<h1>Select Two Drugs</h1>");
        sb.append("<form action='" + request.getContextPath() + "/predict' method='post'>");
        sb.append("<label>Drug 1:</label><select name='drug1Id'>");
        for (Drug d : drugs) {
            sb.append("<option value='" + d.getId() + "'>"
                    + d.getName() + " (" + d.getDrugbankId() + ")</option>");
        }
        sb.append("</select>");
        sb.append("<label>Drug 2:</label><select name='drug2Id'>");
        for (Drug d : drugs) {
            sb.append("<option value='" + d.getId() + "'>"
                    + d.getName() + " (" + d.getDrugbankId() + ")</option>");
        }
        sb.append("</select><br><br>");
        sb.append("<button type='submit' style='background:#1F4E79;color:white;padding:12px 28px;"
                + "border:none;border-radius:4px;cursor:pointer;font-size:16px'>"
                + "Predict Severity</button>");
        sb.append("</form>");
        sb.append("<br><a href='" + request.getContextPath() + "/' style='color:#2E75B6'>"
                + "Back to Home</a>");
        sb.append("</body></html>");
        return sb.toString();
    }

    // ─────────────────────────────────────
    // PREDICT RESULT
    // ─────────────────────────────────────
    @PostMapping("/predict")
    public String predict(@RequestParam Long drug1Id,
                          @RequestParam Long drug2Id,
                          HttpServletRequest request,
                          HttpServletResponse response) throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return null;
        }

        Interaction result = drugService.predict(drug1Id, drug2Id);

        String color = result.getSeverity().equals("HIGH")     ? "#c0392b"
                     : result.getSeverity().equals("MODERATE") ? "#e67e22"
                     : result.getSeverity().equals("INCREASE") ? "#c0392b"
                     : result.getSeverity().equals("DECREASE") ? "#e67e22"
                     : "#27ae60";

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><title>Result – DDI</title><style>"
                + "body{font-family:Arial;margin:30px;background:#f5f7fa}"
                + ".card{background:white;padding:30px;border-radius:8px;"
                + "box-shadow:0 2px 8px rgba(0,0,0,0.1);max-width:700px}"
                + "h1{color:#1F4E79}"
                + "p{font-size:16px;margin:10px 0}"
                + "</style></head><body>");
        sb.append("<div class='card'><h1>Interaction Result</h1>");
        sb.append("<p><b>Drug 1:</b> " + result.getDrug1().getName()
                + " (" + result.getDrug1().getDrugbankId() + ")</p>");
        sb.append("<p><b>Drug 2:</b> " + result.getDrug2().getName()
                + " (" + result.getDrug2().getDrugbankId() + ")</p>");
        sb.append("<p><b>Formula 1:</b> " + result.getDrug1().getFormula() + "</p>");
        sb.append("<p><b>Formula 2:</b> " + result.getDrug2().getFormula() + "</p>");
        sb.append("<p><b>Mol.Weight 1:</b> " + result.getDrug1().getMolWeight() + "</p>");
        sb.append("<p><b>Mol.Weight 2:</b> " + result.getDrug2().getMolWeight() + "</p>");
        sb.append("<br><p><b>Severity:</b></p>");
        sb.append("<span style='color:white;background:" + color + ";padding:10px 24px;"
                + "font-size:22px;border-radius:6px'>" + result.getSeverity() + "</span>");
        sb.append("<br><br><p><b>Details:</b> " + result.getDescription() + "</p><br>");
        sb.append("<a href='" + request.getContextPath() + "/predict' "
                + "style='background:#1F4E79;color:white;padding:10px 22px;"
                + "border-radius:4px;text-decoration:none;margin-right:10px'>Check Another</a>");
        sb.append("<a href='" + request.getContextPath() + "/' "
                + "style='background:#1F4E79;color:white;padding:10px 22px;"
                + "border-radius:4px;text-decoration:none'>View History</a>");
        sb.append("</div></body></html>");
        return sb.toString();
    }

    // ─────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return null;
        }

        drugService.deleteInteraction(id);
        response.sendRedirect(request.getContextPath() + "/");
        return null;
    }
}