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

@WebServlet("/candidat/recap")
public class CandidatRecapServlet extends HttpServlet {

    private final CandidatDAO candidatDAO = new CandidatDAO();
    private final CreneauDAO creneauDAO = new CreneauDAO();
    private final SessionExamDAO sessionExamDAO = new SessionExamDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Long candidatId = session == null ? null : (Long) session.getAttribute("candidatId");
        Long sessionExamId = session == null ? null : (Long) session.getAttribute("sessionExamId");

        if (candidatId == null) {
            resp.sendRedirect(req.getContextPath() + "/candidat/signup");
            return;
        }
        if (sessionExamId == null) {
            resp.sendRedirect(req.getContextPath() + "/candidat/creneaux");
            return;
        }

        try {
            Candidat candidat = candidatDAO.findById(candidatId);
            SessionExam sess = sessionExamDAO.findById(sessionExamId);
            Creneau creneau = sess == null ? null : creneauDAO.findById(sess.getCreneauId());

            req.setAttribute("candidat", candidat);
            req.setAttribute("sessionExam", sess);
            req.setAttribute("creneau", creneau);
            req.getRequestDispatcher("/WEB-INF/views/candidat/recap.jsp").forward(req, resp);
        } catch (SQLException e) {
            req.setAttribute("error", "Erreur lors du chargement du récapitulatif.");
            req.getRequestDispatcher("/WEB-INF/views/candidat/recap.jsp").forward(req, resp);
        }
    }
}
