package ma.gestiontest.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.gestiontest.dao.QuestionDAO;
import ma.gestiontest.dao.ThemeDAO;
import ma.gestiontest.model.AdminQuestionRow;
import ma.gestiontest.model.Question;
import ma.gestiontest.model.Theme;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/admin/questions")
public class AdminQuestionsServlet extends HttpServlet {

    private final QuestionDAO questionDAO = new QuestionDAO();
    private final ThemeDAO themeDAO = new ThemeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        String idStr = req.getParameter("id");
        if ("delete".equals(action) && idStr != null) {
            try {
                long id = Long.parseLong(idStr);
                questionDAO.deleteQuestion(id);
                HttpSession session = req.getSession();
                session.setAttribute("flashSuccess", "Question supprimée.");
                resp.sendRedirect(req.getContextPath() + "/admin/questions");
                return;
            } catch (Exception e) {
                HttpSession session = req.getSession();
                session.setAttribute("flashError", "Suppression impossible.");
                resp.sendRedirect(req.getContextPath() + "/admin/questions");
                return;
            }
        }

        try {
            themeDAO.seedIfEmpty();
            List<Theme> themes = themeDAO.listAll();
            List<AdminQuestionRow> questions = questionDAO.listAllForAdmin();
            req.setAttribute("themes", themes);
            req.setAttribute("questions", questions);
        } catch (SQLException e) {
            req.setAttribute("error", "Erreur BD (" + e.getMessage() + ")");
        }

        req.getRequestDispatcher("/WEB-INF/views/admin/questions.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");

        String themeIdStr = req.getParameter("themeId");
        String typeStr = req.getParameter("type");
        String enonce = trim(req.getParameter("enonce"));

        String o1 = trim(req.getParameter("o1"));
        String o2 = trim(req.getParameter("o2"));
        String o3 = trim(req.getParameter("o3"));
        String o4 = trim(req.getParameter("o4"));

        String[] correct = req.getParameterValues("correct");

        if (themeIdStr == null || typeStr == null || enonce == null || enonce.isBlank()) {
            req.setAttribute("error", "Veuillez remplir les champs.");
            doGet(req, resp);
            return;
        }

        long themeId;
        try {
            themeId = Long.parseLong(themeIdStr);
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Thème invalide.");
            doGet(req, resp);
            return;
        }

        Question.Type type;
        try {
            type = Question.Type.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", "Type invalide.");
            doGet(req, resp);
            return;
        }

        List<String> options = new ArrayList<>();
        if (o1 != null && !o1.isBlank()) options.add(o1);
        if (o2 != null && !o2.isBlank()) options.add(o2);
        if (o3 != null && !o3.isBlank()) options.add(o3);
        if (o4 != null && !o4.isBlank()) options.add(o4);

        if (options.size() < 2) {
            req.setAttribute("error", "Veuillez saisir au moins 2 réponses.");
            doGet(req, resp);
            return;
        }

        boolean[] isCorrect = new boolean[options.size()];
        if (correct != null) {
            for (String idxStr : correct) {
                try {
                    int idx = Integer.parseInt(idxStr);
                    if (idx >= 0 && idx < isCorrect.length) {
                        isCorrect[idx] = true;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }

        if (type == Question.Type.SINGLE) {
            int first = -1;
            for (int i = 0; i < isCorrect.length; i++) {
                if (isCorrect[i]) {
                    first = i;
                    break;
                }
            }
            for (int i = 0; i < isCorrect.length; i++) {
                isCorrect[i] = i == first;
            }
        }

        try {
            long qid = questionDAO.insertQuestion(themeId, type, enonce);
            for (int i = 0; i < options.size(); i++) {
                questionDAO.insertOption(qid, options.get(i), isCorrect[i]);
            }
            HttpSession session = req.getSession();
            session.setAttribute("flashSuccess", "Question ajoutée.");
            resp.sendRedirect(req.getContextPath() + "/admin/questions");
        } catch (SQLException e) {
            req.setAttribute("error", "Erreur BD (" + e.getMessage() + ")");
            doGet(req, resp);
        }
    }

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }
}
