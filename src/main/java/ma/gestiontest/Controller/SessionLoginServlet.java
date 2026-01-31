package ma.gestiontest.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.gestiontest.dao.CandidatDAO;
import ma.gestiontest.dao.CreneauDAO;
import ma.gestiontest.dao.SessionExamDAO;
import ma.gestiontest.model.Candidat;
import ma.gestiontest.model.Creneau;
import ma.gestiontest.model.SessionExam;

import java.io.IOException;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;

@WebServlet("/session")
public class SessionLoginServlet extends HttpServlet {

    private final SessionExamDAO sessionExamDAO = new SessionExamDAO();
    private final CandidatDAO candidatDAO = new CandidatDAO();
    private final CreneauDAO creneauDAO = new CreneauDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Long sessionExamId = session == null ? null : (Long) session.getAttribute("sessionExamId");

        String error = req.getParameter("error");
        if (error != null && !error.isBlank()) {
            req.setAttribute("error", "Erreur: " + error);
        }

        if (sessionExamId == null) {
            req.setAttribute("mode", "ENTRY");
            req.getRequestDispatcher("/WEB-INF/views/test/session.jsp").forward(req, resp);
            return;
        }

        try {
            SessionExam sess = sessionExamDAO.findById(sessionExamId);
            if (sess == null) {
                session.removeAttribute("sessionExamId");
                session.removeAttribute("candidatId");
                req.setAttribute("mode", "ENTRY");
                req.setAttribute("error", "Session introuvable. Veuillez saisir votre code à nouveau.");
                req.getRequestDispatcher("/WEB-INF/views/test/session.jsp").forward(req, resp);
                return;
            }

            Creneau creneau = creneauDAO.findById(sess.getCreneauId());
            Candidat candidat = candidatDAO.findById(sess.getCandidatId());

            req.setAttribute("sessionExam", sess);
            req.setAttribute("creneau", creneau);
            req.setAttribute("candidat", candidat);

            if (creneau == null) {
                req.setAttribute("mode", "ENTRY");
                req.setAttribute("error", "Créneau introuvable. Veuillez ressaisir votre code.");
                req.getRequestDispatcher("/WEB-INF/views/test/session.jsp").forward(req, resp);
                return;
            }

            LocalDateTime startAt = LocalDateTime.of(creneau.getDate(), creneau.getHeureDebut());
            LocalDateTime endAt = LocalDateTime.of(creneau.getDate(), creneau.getHeureFin());
            LocalDateTime now = LocalDateTime.now();

            if (now.isAfter(endAt)) {
                req.setAttribute("mode", "EXPIRED");
                req.getRequestDispatcher("/WEB-INF/views/test/session.jsp").forward(req, resp);
                return;
            }

            if (now.isBefore(startAt)) {
                long secondsToStart = Math.max(0L, Duration.between(now, startAt).getSeconds());
                req.setAttribute("mode", "WAIT");
                req.setAttribute("secondsToStart", secondsToStart);
                req.getRequestDispatcher("/WEB-INF/views/test/session.jsp").forward(req, resp);
                return;
            }

            req.setAttribute("mode", "READY");
            req.getRequestDispatcher("/WEB-INF/views/test/session.jsp").forward(req, resp);
        } catch (SQLException e) {
            req.setAttribute("mode", "ENTRY");
            req.setAttribute("error", "Erreur accès base de données (" + e.getMessage() + ")");
            req.getRequestDispatcher("/WEB-INF/views/test/session.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String code = req.getParameter("code");
        if (code == null || code.isBlank()) {
            req.setAttribute("error", "Veuillez saisir votre code session.");
            req.setAttribute("mode", "ENTRY");
            req.getRequestDispatcher("/WEB-INF/views/test/session.jsp").forward(req, resp);
            return;
        }

        try {
            SessionExam s = sessionExamDAO.findByCode(code.trim());
            if (s == null) {
                req.setAttribute("error", "Code session invalide.");
                req.setAttribute("mode", "ENTRY");
                req.getRequestDispatcher("/WEB-INF/views/test/session.jsp").forward(req, resp);
                return;
            }

            HttpSession session = req.getSession(true);
            session.setAttribute("sessionExamId", s.getId());
            session.setAttribute("candidatId", s.getCandidatId());
            session.removeAttribute("themeId");
            session.removeAttribute("testQuestionIds");
            session.removeAttribute("testIndex");
            session.removeAttribute("testAnswers");
            session.removeAttribute("questionLimit");
            session.removeAttribute("questionSeconds");
            session.removeAttribute("currentQuestionId");
            session.removeAttribute("questionStartMs");
            resp.sendRedirect(req.getContextPath() + "/session");
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Erreur accès base de données (" + e.getMessage() + ")");
            req.setAttribute("mode", "ENTRY");
            req.getRequestDispatcher("/WEB-INF/views/test/session.jsp").forward(req, resp);
        }
    }
}
