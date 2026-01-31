package ma.gestiontest.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.gestiontest.dao.AdminUserDAO;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/login")
public class AdminLoginServlet extends HttpServlet {

    private final AdminUserDAO adminUserDAO = new AdminUserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/admin/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");

        String user = trim(req.getParameter("username"));
        String pass = trim(req.getParameter("password"));

        if (user == null || user.isBlank() || pass == null || pass.isBlank()) {
            req.setAttribute("error", "Identifiants invalides.");
            req.getRequestDispatcher("/WEB-INF/views/admin/login.jsp").forward(req, resp);
            return;
        }

        boolean ok;
        if (adminUserDAO.tableExists()) {
            try {
                ok = adminUserDAO.authenticate(user, pass);
            } catch (SQLException e) {
                req.setAttribute("error", "Erreur BD (" + e.getMessage() + ")");
                req.getRequestDispatcher("/WEB-INF/views/admin/login.jsp").forward(req, resp);
                return;
            }
        } else {
            String expectedUser = valueOrDefault("ADMIN_USER", "admin");
            String expectedPass = valueOrDefault("ADMIN_PASSWORD", "admin");
            ok = user.equals(expectedUser) && pass.equals(expectedPass);
        }

        if (ok) {
            HttpSession session = req.getSession(true);
            session.setAttribute("isAdmin", Boolean.TRUE);
            session.setAttribute("flashSuccess", "Connexion réussie.");
            resp.sendRedirect(req.getContextPath() + "/admin/results");
            return;
        }

        req.setAttribute("error", "Identifiants invalides.");
        req.getRequestDispatcher("/WEB-INF/views/admin/login.jsp").forward(req, resp);
    }

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }

    private static String valueOrDefault(String key, String defaultValue) {
        String v = System.getProperty(key);
        if (v == null || v.isBlank()) {
            v = System.getenv(key);
        }
        if (v == null || v.isBlank()) {
            return defaultValue;
        }
        return v;
    }
}
