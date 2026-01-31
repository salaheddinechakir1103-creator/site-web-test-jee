package ma.gestiontest.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.gestiontest.dao.AdminResultDAO;
import ma.gestiontest.model.AdminResultRow;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/results")
public class AdminResultsServlet extends HttpServlet {

    private final AdminResultDAO adminResultDAO = new AdminResultDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        String idStr = req.getParameter("id");
        String q = req.getParameter("q");
        if ("delete".equals(action) && idStr != null) {
            try {
                long id = Long.parseLong(idStr);
                adminResultDAO.deleteById(id);
                HttpSession session = req.getSession();
                session.setAttribute("flashSuccess", "Résultat supprimé.");
                if (q == null || q.isBlank()) {
                    resp.sendRedirect(req.getContextPath() + "/admin/results");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/results?q=" + URLEncoder.encode(q, StandardCharsets.UTF_8));
                }
                return;
            } catch (Exception e) {
                HttpSession session = req.getSession();
                session.setAttribute("flashError", "Suppression impossible.");
                if (q == null || q.isBlank()) {
                    resp.sendRedirect(req.getContextPath() + "/admin/results");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/admin/results?q=" + URLEncoder.encode(q, StandardCharsets.UTF_8));
                }
                return;
            }
        }
        try {
            List<AdminResultRow> results = adminResultDAO.search(q, 200);
            req.setAttribute("q", q);
            req.setAttribute("results", results);
        } catch (SQLException e) {
            req.setAttribute("error", "Erreur BD (" + e.getMessage() + ")");
        }

        req.getRequestDispatcher("/WEB-INF/views/admin/results.jsp").forward(req, resp);
    }
}
