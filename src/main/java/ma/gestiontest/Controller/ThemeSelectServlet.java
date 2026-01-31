package ma.gestiontest.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.gestiontest.dao.ThemeDAO;
import ma.gestiontest.model.Theme;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/test/themes")
public class ThemeSelectServlet extends HttpServlet {

    private final ThemeDAO themeDAO = new ThemeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Long sessionExamId = session == null ? null : (Long) session.getAttribute("sessionExamId");
        if (sessionExamId == null) {
            resp.sendRedirect(req.getContextPath() + "/session");
            return;
        }

        try {
            themeDAO.seedIfEmpty();
            List<Theme> themes = themeDAO.listAll();
            req.setAttribute("themes", themes);
            req.getRequestDispatcher("/WEB-INF/views/test/themes.jsp").forward(req, resp);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Erreur accès base de données (" + e.getMessage() + ")");
            req.getRequestDispatcher("/WEB-INF/views/test/themes.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        Long sessionExamId = session == null ? null : (Long) session.getAttribute("sessionExamId");
        if (sessionExamId == null) {
            resp.sendRedirect(req.getContextPath() + "/session");
            return;
        }

        String themeId = req.getParameter("themeId");
        if (themeId == null || themeId.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/test/themes");
            return;
        }

        session.setAttribute("themeId", Long.parseLong(themeId));

        session.removeAttribute("testQuestionIds");
        session.removeAttribute("testIndex");
        session.removeAttribute("testAnswers");

        resp.sendRedirect(req.getContextPath() + "/test/questions");
    }
}
