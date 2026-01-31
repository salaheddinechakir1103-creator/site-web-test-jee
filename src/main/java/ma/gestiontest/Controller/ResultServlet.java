package ma.gestiontest.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.gestiontest.dao.QuestionDAO;
import ma.gestiontest.dao.ResultatDAO;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@WebServlet("/test/result")
public class ResultServlet extends HttpServlet {

    private final QuestionDAO questionDAO = new QuestionDAO();
    private final ResultatDAO resultatDAO = new ResultatDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null) {
            resp.sendRedirect(req.getContextPath() + "/session");
            return;
        }

        Long sessionExamId = (Long) session.getAttribute("sessionExamId");
        Long themeId = (Long) session.getAttribute("themeId");
        @SuppressWarnings("unchecked")
        List<Long> questionIds = (List<Long>) session.getAttribute("testQuestionIds");
        @SuppressWarnings("unchecked")
        Map<Long, List<Long>> answers = (Map<Long, List<Long>>) session.getAttribute("testAnswers");

        if (sessionExamId == null || themeId == null || questionIds == null || questionIds.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/test/themes");
            return;
        }

        int nbTotal = questionIds.size();
        int nbCorrect = 0;

        try {
            for (Long qid : questionIds) {
                List<Long> correct = questionDAO.listCorrectOptionIds(qid);
                List<Long> selected = answers == null ? null : answers.get(qid);

                List<Long> a = selected == null ? Collections.emptyList() : new ArrayList<>(selected);
                Collections.sort(a);

                List<Long> c = new ArrayList<>(correct);
                Collections.sort(c);

                if (a.equals(c)) {
                    nbCorrect++;
                }
            }

            int score = nbTotal == 0 ? 0 : (int) Math.round((nbCorrect * 100.0) / nbTotal);

            try {
                resultatDAO.insert(sessionExamId, themeId, nbCorrect, nbTotal, score);
            } catch (SQLException e) {
                e.printStackTrace();
            }

            req.setAttribute("nbCorrect", nbCorrect);
            req.setAttribute("nbTotal", nbTotal);
            req.setAttribute("score", score);

            session.removeAttribute("testQuestionIds");
            session.removeAttribute("testIndex");
            session.removeAttribute("testAnswers");

            req.getRequestDispatcher("/WEB-INF/views/test/result.jsp").forward(req, resp);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Erreur accès base de données (" + e.getMessage() + ")");
            req.getRequestDispatcher("/WEB-INF/views/test/result.jsp").forward(req, resp);
        }
    }
}
