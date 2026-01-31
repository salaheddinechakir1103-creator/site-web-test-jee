package ma.gestiontest.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.gestiontest.dao.AppSettingDAO;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/settings")
public class AdminSettingsServlet extends HttpServlet {

    private final AppSettingDAO appSettingDAO = new AppSettingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int questionLimit = appSettingDAO.getInt("question_limit", 20);
        int questionSeconds = appSettingDAO.getInt("question_seconds", 120);

        req.setAttribute("questionLimit", questionLimit);
        req.setAttribute("questionSeconds", questionSeconds);
        req.getRequestDispatcher("/WEB-INF/views/admin/settings.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");

        String limitStr = req.getParameter("questionLimit");
        String secondsStr = req.getParameter("questionSeconds");

        Integer limit = parsePositiveInt(limitStr);
        Integer seconds = parsePositiveInt(secondsStr);

        if (limit == null || seconds == null) {
            req.setAttribute("error", "Valeurs invalides.");
            doGet(req, resp);
            return;
        }

        try {
            appSettingDAO.upsert("question_limit", String.valueOf(limit));
            appSettingDAO.upsert("question_seconds", String.valueOf(seconds));
            HttpSession session = req.getSession();
            session.setAttribute("flashSuccess", "Paramètres enregistrés.");
            resp.sendRedirect(req.getContextPath() + "/admin/settings");
        } catch (SQLException e) {
            req.setAttribute("error", "Erreur BD (" + e.getMessage() + ")");
            doGet(req, resp);
        }
    }

    private static Integer parsePositiveInt(String s) {
        if (s == null) {
            return null;
        }
        try {
            int v = Integer.parseInt(s.trim());
            if (v <= 0) {
                return null;
            }
            return v;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
