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
import ma.gestiontest.model.SessionExam;
import ma.gestiontest.service.CodeGenerator;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

@WebServlet("/candidat/creneaux")
public class CreneauChoiceServlet extends HttpServlet {

    private final CreneauDAO creneauDAO = new CreneauDAO();
    private final CandidatDAO candidatDAO = new CandidatDAO();
    private final SessionExamDAO sessionExamDAO = new SessionExamDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Long candidatId = session == null ? null : (Long) session.getAttribute("candidatId");
        if (candidatId == null) {
            resp.sendRedirect(req.getContextPath() + "/candidat/signup");
            return;
        }

        try {
            Candidat candidat = candidatDAO.findById(candidatId);
            req.setAttribute("candidat", candidat);
            req.getRequestDispatcher("/WEB-INF/views/candidat/creneaux.jsp").forward(req, resp);
        } catch (SQLException e) {
            req.setAttribute("error", "Erreur lors du chargement des créneaux. Vérifiez la base de données.");
            req.getRequestDispatcher("/WEB-INF/views/candidat/creneaux.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        HttpSession session = req.getSession(false);
        Long candidatId = session == null ? null : (Long) session.getAttribute("candidatId");
        if (candidatId == null) {
            resp.sendRedirect(req.getContextPath() + "/candidat/signup");
            return;
        }

        req.setCharacterEncoding("UTF-8");
        String startStr = req.getParameter("startAt");
        String endStr = req.getParameter("endAt");
        if (startStr == null || startStr.isBlank() || endStr == null || endStr.isBlank()) {
            req.setAttribute("error", "Veuillez choisir une date/heure de début et de fin.");
            doGet(req, resp);
            return;
        }

        LocalDateTime startAt;
        LocalDateTime endAt;
        try {
            startAt = LocalDateTime.parse(startStr);
            endAt = LocalDateTime.parse(endStr);
        } catch (DateTimeParseException e) {
            req.setAttribute("error", "Format de date/heure invalide.");
            doGet(req, resp);
            return;
        }

        if (!endAt.isAfter(startAt)) {
            req.setAttribute("error", "L'heure de fin doit être après l'heure de début.");
            doGet(req, resp);
            return;
        }
        if (!startAt.toLocalDate().equals(endAt.toLocalDate())) {
            req.setAttribute("error", "Le créneau doit être dans la même journée.");
            doGet(req, resp);
            return;
        }

        LocalDate date = startAt.toLocalDate();
        LocalTime heureDebut = startAt.toLocalTime();
        LocalTime heureFin = endAt.toLocalTime();

        try {
            long creneauId = creneauDAO.findOrCreate(date, heureDebut, heureFin);
            String code;
            SessionExam created;
            do {
                code = CodeGenerator.generateSessionCode(8);
                created = sessionExamDAO.findByCode(code);
            } while (created != null);

            SessionExam s = new SessionExam();
            s.setCandidatId(candidatId);
            s.setCreneauId(creneauId);
            s.setCodeSession(code);
            s.setStatus(SessionExam.Status.VALIDATED);
            long sessionExamId = sessionExamDAO.create(s);

            session.setAttribute("sessionExamId", sessionExamId);
            resp.sendRedirect(req.getContextPath() + "/candidat/recap");
        } catch (SQLException e) {
            req.setAttribute("error", "Erreur lors de la confirmation du créneau.");
            req.getRequestDispatcher("/WEB-INF/views/candidat/creneaux.jsp").forward(req, resp);
        }
    }
}
