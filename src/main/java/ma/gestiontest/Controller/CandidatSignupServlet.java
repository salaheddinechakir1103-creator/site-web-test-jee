package ma.gestiontest.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.gestiontest.dao.CandidatDAO;
import ma.gestiontest.model.Candidat;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/candidat/signup")
public class CandidatSignupServlet extends HttpServlet {

    private final CandidatDAO candidatDAO = new CandidatDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/candidat/signup.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");

        String nom = trim(req.getParameter("nom"));
        String prenom = trim(req.getParameter("prenom"));
        String ecole = trim(req.getParameter("ecole"));
        String filiere = trim(req.getParameter("filiere"));
        String email = trim(req.getParameter("email"));
        String gsm = trim(req.getParameter("gsm"));

        if (isBlank(nom) || isBlank(prenom) || isBlank(ecole) || isBlank(email) || isBlank(gsm)) {
            req.setAttribute("error", "Veuillez renseigner tous les champs obligatoires.");
            req.getRequestDispatcher("/WEB-INF/views/candidat/signup.jsp").forward(req, resp);
            return;
        }

        Candidat c = new Candidat();
        c.setNom(nom);
        c.setPrenom(prenom);
        c.setEcole(ecole);
        c.setFiliere(filiere);
        c.setEmail(email);
        c.setGsm(gsm);

        try {
            long candidatId = candidatDAO.insert(c);
            HttpSession session = req.getSession(true);
            session.setAttribute("candidatId", candidatId);
            resp.sendRedirect(req.getContextPath() + "/candidat/creneaux");
        } catch (SQLException e) {
            e.printStackTrace();
            String details = e.getMessage() == null ? "" : (" (" + e.getMessage() + ")");
            req.setAttribute("error", "Erreur lors de l'inscription. Vérifiez la connexion à la base de données" + details + ".");
            req.getRequestDispatcher("/WEB-INF/views/candidat/signup.jsp").forward(req, resp);
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }
}
