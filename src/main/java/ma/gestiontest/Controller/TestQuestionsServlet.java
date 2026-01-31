package ma.gestiontest.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.gestiontest.dao.AppSettingDAO;
import ma.gestiontest.dao.QuestionDAO;
import ma.gestiontest.dao.ThemeDAO;
import ma.gestiontest.dao.CreneauDAO;
import ma.gestiontest.dao.SessionExamDAO;
import ma.gestiontest.model.OptionReponse;
import ma.gestiontest.model.Question;
import ma.gestiontest.model.Theme;
import ma.gestiontest.model.Creneau;
import ma.gestiontest.model.SessionExam;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/test/questions")
public class TestQuestionsServlet extends HttpServlet {

    private final QuestionDAO questionDAO = new QuestionDAO();
    private final ThemeDAO themeDAO = new ThemeDAO();
    private final SessionExamDAO sessionExamDAO = new SessionExamDAO();
    private final CreneauDAO creneauDAO = new CreneauDAO();
    private final AppSettingDAO appSettingDAO = new AppSettingDAO();
    private static final int DEFAULT_QUESTION_LIMIT = 20;
    private static final int DEFAULT_QUESTION_SECONDS = 120;
    private static final String SESSION_QUESTION_LIMIT = "questionLimit";
    private static final String SESSION_QUESTION_SECONDS = "questionSeconds";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Long sessionExamId = session == null ? null : (Long) session.getAttribute("sessionExamId");
        Long themeId = session == null ? null : (Long) session.getAttribute("themeId");
        if (sessionExamId == null) {
            resp.sendRedirect(req.getContextPath() + "/session");
            return;
        }
        if (!isWithinCreneau(sessionExamId)) {
            resp.sendRedirect(req.getContextPath() + "/session");
            return;
        }
        if (themeId == null) {
            resp.sendRedirect(req.getContextPath() + "/test/themes");
            return;
        }

        int questionLimit = resolveQuestionLimit(session);

        try {
            ensureSampleQuestions(themeId);
            @SuppressWarnings("unchecked")
            List<Long> testQuestionIds = (List<Long>) session.getAttribute("testQuestionIds");
            Integer idx = (Integer) session.getAttribute("testIndex");
            if (testQuestionIds == null || testQuestionIds.isEmpty()) {
                testQuestionIds = questionDAO.pickRandomQuestionIdsByTheme(themeId, questionLimit);
                session.setAttribute("testQuestionIds", testQuestionIds);
                idx = 0;
                session.setAttribute("testIndex", idx);
                session.setAttribute("testAnswers", new HashMap<Long, List<Long>>());
            }
            if (idx == null) {
                idx = 0;
                session.setAttribute("testIndex", idx);
            }

            if (testQuestionIds.isEmpty()) {
                req.setAttribute("error", "Aucune question disponible pour ce thème.");
                req.getRequestDispatcher("/WEB-INF/views/test/questions.jsp").forward(req, resp);
                return;
            }

            if (idx < 0) {
                idx = 0;
            }
            if (idx >= testQuestionIds.size()) {
                resp.sendRedirect(req.getContextPath() + "/test/result");
                return;
            }

            long qid = testQuestionIds.get(idx);

            Integer remainingSeconds = remainingSeconds(session, qid);
            if (remainingSeconds != null && remainingSeconds <= 0) {
                storeEmptyAnswerIfMissing(session, qid);
                int nextIdx = idx + 1;
                session.setAttribute("testIndex", nextIdx);
                session.removeAttribute("currentQuestionId");
                session.removeAttribute("questionStartMs");
                if (nextIdx >= testQuestionIds.size()) {
                    resp.sendRedirect(req.getContextPath() + "/test/result");
                    return;
                }
                resp.sendRedirect(req.getContextPath() + "/test/questions");
                return;
            }

            Question question = questionDAO.findById(qid);
            List<OptionReponse> options = questionDAO.listOptionsByQuestion(qid);

            Theme selected = null;
            for (Theme t : themeDAO.listAll()) {
                if (t.getId().equals(themeId)) {
                    selected = t;
                    break;
                }
            }

            req.setAttribute("theme", selected);
            req.setAttribute("options", options);
            req.setAttribute("question", question);
            req.setAttribute("index", idx);
            req.setAttribute("total", testQuestionIds.size());
            req.setAttribute("isLast", idx == testQuestionIds.size() - 1);
            req.setAttribute("remainingSeconds", remainingSeconds);
            req.getRequestDispatcher("/WEB-INF/views/test/questions.jsp").forward(req, resp);
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Erreur accès base de données (" + e.getMessage() + ")");
            req.getRequestDispatcher("/WEB-INF/views/test/questions.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        HttpSession session = req.getSession(false);
        Long sessionExamId = session == null ? null : (Long) session.getAttribute("sessionExamId");
        Long themeId = session == null ? null : (Long) session.getAttribute("themeId");
        if (sessionExamId == null) {
            resp.sendRedirect(req.getContextPath() + "/session");
            return;
        }
        if (!isWithinCreneau(sessionExamId)) {
            resp.sendRedirect(req.getContextPath() + "/session");
            return;
        }
        if (themeId == null) {
            resp.sendRedirect(req.getContextPath() + "/test/themes");
            return;
        }

        @SuppressWarnings("unchecked")
        List<Long> testQuestionIds = (List<Long>) session.getAttribute("testQuestionIds");
        Integer idx = (Integer) session.getAttribute("testIndex");
        @SuppressWarnings("unchecked")
        Map<Long, List<Long>> answers = (Map<Long, List<Long>>) session.getAttribute("testAnswers");
        if (testQuestionIds == null || idx == null || idx < 0 || idx >= testQuestionIds.size()) {
            resp.sendRedirect(req.getContextPath() + "/test/questions");
            return;
        }
        if (answers == null) {
            answers = new HashMap<>();
            session.setAttribute("testAnswers", answers);
        }

        long qid = testQuestionIds.get(idx);
        Integer remaining = remainingSeconds(session, qid);
        boolean expired = remaining != null && remaining <= 0;

        List<Long> chosen = new ArrayList<>();
        if (!expired) {
            String[] selected = req.getParameterValues("optionId");
            if (selected != null) {
                for (String s : selected) {
                    try {
                        chosen.add(Long.parseLong(s));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        answers.put(qid, chosen);
        session.removeAttribute("currentQuestionId");
        session.removeAttribute("questionStartMs");

        String action = req.getParameter("action");
        if ("finish".equals(action)) {
            session.setAttribute("testIndex", testQuestionIds.size());
            resp.sendRedirect(req.getContextPath() + "/test/result");
            return;
        }

        session.setAttribute("testIndex", idx + 1);
        resp.sendRedirect(req.getContextPath() + "/test/questions");
    }

    private boolean isWithinCreneau(long sessionExamId) {
        try {
            SessionExam sess = sessionExamDAO.findById(sessionExamId);
            if (sess == null) {
                return false;
            }
            Creneau c = creneauDAO.findById(sess.getCreneauId());
            if (c == null) {
                return false;
            }
            LocalDateTime startAt = LocalDateTime.of(c.getDate(), c.getHeureDebut());
            LocalDateTime endAt = LocalDateTime.of(c.getDate(), c.getHeureFin());
            LocalDateTime now = LocalDateTime.now();
            return !now.isBefore(startAt) && !now.isAfter(endAt);
        } catch (SQLException e) {
            return false;
        }
    }

    private Integer remainingSeconds(HttpSession session, long qid) {
        if (session == null) {
            return null;
        }

        int questionSeconds = resolveQuestionSeconds(session);

        Long current = (Long) session.getAttribute("currentQuestionId");
        Long startMs = (Long) session.getAttribute("questionStartMs");
        long nowMs = System.currentTimeMillis();
        if (current == null || startMs == null || !current.equals(qid)) {
            session.setAttribute("currentQuestionId", qid);
            session.setAttribute("questionStartMs", nowMs);
            return questionSeconds;
        }
        long elapsedMs = Math.max(0L, nowMs - startMs);
        long remainingMs = (questionSeconds * 1000L) - elapsedMs;
        return (int) Math.max(0L, (remainingMs + 999L) / 1000L);
    }

    private int resolveQuestionLimit(HttpSession session) {
        Integer cached = session == null ? null : (Integer) session.getAttribute(SESSION_QUESTION_LIMIT);
        if (cached != null && cached > 0) {
            return cached;
        }
        int v = appSettingDAO.getInt("question_limit", DEFAULT_QUESTION_LIMIT);
        if (session != null) {
            session.setAttribute(SESSION_QUESTION_LIMIT, v);
        }
        return v;
    }

    private int resolveQuestionSeconds(HttpSession session) {
        Integer cached = session == null ? null : (Integer) session.getAttribute(SESSION_QUESTION_SECONDS);
        if (cached != null && cached > 0) {
            return cached;
        }
        int v = appSettingDAO.getInt("question_seconds", DEFAULT_QUESTION_SECONDS);
        if (session != null) {
            session.setAttribute(SESSION_QUESTION_SECONDS, v);
        }
        return v;
    }

    private void storeEmptyAnswerIfMissing(HttpSession session, long qid) {
        if (session == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<Long, List<Long>> answers = (Map<Long, List<Long>>) session.getAttribute("testAnswers");
        if (answers == null) {
            answers = new HashMap<>();
            session.setAttribute("testAnswers", answers);
        }
        answers.putIfAbsent(qid, new ArrayList<>());
    }

    private void ensureSampleQuestions(long themeId) throws SQLException {
        final int QUESTION_LIMIT = DEFAULT_QUESTION_LIMIT;
        questionDAO.deletePlaceholderQuestionsByTheme(themeId);
        int existing = questionDAO.listByTheme(themeId).size();
        if (existing >= QUESTION_LIMIT) {
            return;
        }

        Theme selected = null;
        for (Theme t : themeDAO.listAll()) {
            if (t.getId().equals(themeId)) {
                selected = t;
                break;
            }
        }
        String lib = selected == null || selected.getLibelle() == null ? "" : selected.getLibelle().toLowerCase();

        int inserted = 0;

        if (lib.contains("sql")) {
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle clause permet de filtrer les lignes avant agrégation ?");
                questionDAO.insertOption(q, "WHERE", true);
                questionDAO.insertOption(q, "HAVING", false);
                questionDAO.insertOption(q, "GROUP BY", false);
                questionDAO.insertOption(q, "ORDER BY", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle clause permet de filtrer les groupes après un GROUP BY ?");
                questionDAO.insertOption(q, "HAVING", true);
                questionDAO.insertOption(q, "WHERE", false);
                questionDAO.insertOption(q, "LIMIT", false);
                questionDAO.insertOption(q, "DISTINCT", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.MULTIPLE, "Quelles affirmations sur les JOIN sont vraies ?");
                questionDAO.insertOption(q, "INNER JOIN conserve uniquement les lignes qui matchent", true);
                questionDAO.insertOption(q, "LEFT JOIN conserve toutes les lignes de la table de gauche", true);
                questionDAO.insertOption(q, "RIGHT JOIN conserve toutes les lignes de la table de gauche", false);
                questionDAO.insertOption(q, "CROSS JOIN nécessite une condition ON", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "À quoi sert un index en base de données ?");
                questionDAO.insertOption(q, "Accélérer certaines requêtes de lecture", true);
                questionDAO.insertOption(q, "Compresser automatiquement les tables", false);
                questionDAO.insertOption(q, "Empêcher les doublons sans contrainte", false);
                questionDAO.insertOption(q, "Supprimer les colonnes inutiles", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle fonction agrégée retourne le nombre de lignes ?");
                questionDAO.insertOption(q, "COUNT(*)", true);
                questionDAO.insertOption(q, "SUM(*)", false);
                questionDAO.insertOption(q, "TOTAL(*)", false);
                questionDAO.insertOption(q, "NB(*)", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Que fait DISTINCT dans une requête SELECT ?");
                questionDAO.insertOption(q, "Supprime les doublons dans le résultat", true);
                questionDAO.insertOption(q, "Supprime les NULL", false);
                questionDAO.insertOption(q, "Trie le résultat", false);
                questionDAO.insertOption(q, "Force un index", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle commande permet de modifier la structure d'une table ?");
                questionDAO.insertOption(q, "ALTER TABLE", true);
                questionDAO.insertOption(q, "UPDATE TABLE", false);
                questionDAO.insertOption(q, "MODIFY TABLE", false);
                questionDAO.insertOption(q, "CHANGE TABLE", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.MULTIPLE, "Quelles sont des contraintes SQL (constraints) ?");
                questionDAO.insertOption(q, "PRIMARY KEY", true);
                questionDAO.insertOption(q, "FOREIGN KEY", true);
                questionDAO.insertOption(q, "ORDER BY", false);
                questionDAO.insertOption(q, "CHECK", true);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "En SQL, à quoi sert GROUP BY ?");
                questionDAO.insertOption(q, "Regrouper des lignes pour appliquer des agrégats", true);
                questionDAO.insertOption(q, "Limiter le nombre de lignes", false);
                questionDAO.insertOption(q, "Changer le nom de colonnes", false);
                questionDAO.insertOption(q, "Mettre à jour une table", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel opérateur permet de tester l'appartenance à une liste ?");
                questionDAO.insertOption(q, "IN", true);
                questionDAO.insertOption(q, "BETWEEN", false);
                questionDAO.insertOption(q, "LIKE", false);
                questionDAO.insertOption(q, "IS", false);
                inserted++;
            }

            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle commande supprime une table ?");
                questionDAO.insertOption(q, "DROP TABLE", true);
                questionDAO.insertOption(q, "DELETE TABLE", false);
                questionDAO.insertOption(q, "REMOVE TABLE", false);
                questionDAO.insertOption(q, "TRUNCATE ROW", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle commande supprime toutes les lignes d'une table rapidement (sans WHERE) ?");
                questionDAO.insertOption(q, "TRUNCATE TABLE", true);
                questionDAO.insertOption(q, "DELETE *", false);
                questionDAO.insertOption(q, "DROP TABLE", false);
                questionDAO.insertOption(q, "REMOVE", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Que fait une clé étrangère (FOREIGN KEY) ?");
                questionDAO.insertOption(q, "Assure l'intégrité référentielle entre deux tables", true);
                questionDAO.insertOption(q, "Accélère toujours les INSERT", false);
                questionDAO.insertOption(q, "Compresse les données", false);
                questionDAO.insertOption(q, "Remplace les index", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle commande sert à ajouter des lignes ?");
                questionDAO.insertOption(q, "INSERT INTO", true);
                questionDAO.insertOption(q, "ADD INTO", false);
                questionDAO.insertOption(q, "APPEND", false);
                questionDAO.insertOption(q, "MERGE ONLY", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel type de JOIN retourne toutes les lignes des deux tables (même sans correspondance) ?");
                questionDAO.insertOption(q, "FULL OUTER JOIN", true);
                questionDAO.insertOption(q, "INNER JOIN", false);
                questionDAO.insertOption(q, "LEFT JOIN", false);
                questionDAO.insertOption(q, "RIGHT JOIN", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.MULTIPLE, "Quelles commandes font partie du DDL (Data Definition Language) ?");
                questionDAO.insertOption(q, "CREATE", true);
                questionDAO.insertOption(q, "ALTER", true);
                questionDAO.insertOption(q, "INSERT", false);
                questionDAO.insertOption(q, "DROP", true);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle clause permet de trier les résultats ?");
                questionDAO.insertOption(q, "ORDER BY", true);
                questionDAO.insertOption(q, "SORT BY", false);
                questionDAO.insertOption(q, "GROUP BY", false);
                questionDAO.insertOption(q, "ARRANGE", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel opérateur permet de filtrer avec un motif (pattern) ?");
                questionDAO.insertOption(q, "LIKE", true);
                questionDAO.insertOption(q, "IN", false);
                questionDAO.insertOption(q, "IS", false);
                questionDAO.insertOption(q, "MATCHES", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Que retourne COUNT(colonne) quand la colonne contient des NULL ?");
                questionDAO.insertOption(q, "Il ne compte pas les valeurs NULL", true);
                questionDAO.insertOption(q, "Il compte les NULL", false);
                questionDAO.insertOption(q, "Il retourne toujours 0", false);
                questionDAO.insertOption(q, "Il fait la somme", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle commande permet de modifier des lignes existantes ?");
                questionDAO.insertOption(q, "UPDATE", true);
                questionDAO.insertOption(q, "MODIFY", false);
                questionDAO.insertOption(q, "CHANGE", false);
                questionDAO.insertOption(q, "ALTER", false);
                inserted++;
            }
        } else if (lib.contains("réseau") || lib.contains("reseau") || lib.contains("network")) {
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel est le port par défaut de HTTPS ?");
                questionDAO.insertOption(q, "443", true);
                questionDAO.insertOption(q, "80", false);
                questionDAO.insertOption(q, "22", false);
                questionDAO.insertOption(q, "8080", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel protocole est utilisé pour résoudre les noms de domaine ?");
                questionDAO.insertOption(q, "DNS", true);
                questionDAO.insertOption(q, "DHCP", false);
                questionDAO.insertOption(q, "NTP", false);
                questionDAO.insertOption(q, "ICMP", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.MULTIPLE, "Quels protocoles fonctionnent sur TCP ?");
                questionDAO.insertOption(q, "HTTP", true);
                questionDAO.insertOption(q, "FTP", true);
                questionDAO.insertOption(q, "DNS (classique en UDP)", false);
                questionDAO.insertOption(q, "SSH", true);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Que signifie CIDR dans 192.168.1.0/24 ?");
                questionDAO.insertOption(q, "Le préfixe réseau (masque)", true);
                questionDAO.insertOption(q, "Le port utilisé", false);
                questionDAO.insertOption(q, "Le protocole de transport", false);
                questionDAO.insertOption(q, "Le TTL", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel équipement fonctionne principalement à la couche 2 (OSI) ?");
                questionDAO.insertOption(q, "Switch", true);
                questionDAO.insertOption(q, "Routeur", false);
                questionDAO.insertOption(q, "Firewall applicatif", false);
                questionDAO.insertOption(q, "Proxy HTTP", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel protocole attribue automatiquement une adresse IP ?");
                questionDAO.insertOption(q, "DHCP", true);
                questionDAO.insertOption(q, "DNS", false);
                questionDAO.insertOption(q, "ARP", false);
                questionDAO.insertOption(q, "SMTP", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.MULTIPLE, "Qu'est-ce qui est vrai à propos d'ICMP ?");
                questionDAO.insertOption(q, "Utilisé par ping", true);
                questionDAO.insertOption(q, "Fonctionne au-dessus d'IP", true);
                questionDAO.insertOption(q, "Chiffre le trafic", false);
                questionDAO.insertOption(q, "Remplace TCP", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "À quoi sert ARP ?");
                questionDAO.insertOption(q, "Associer une IP à une adresse MAC", true);
                questionDAO.insertOption(q, "Associer un port à un service", false);
                questionDAO.insertOption(q, "Résoudre un nom en IP", false);
                questionDAO.insertOption(q, "Synchroniser l'heure", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle est la taille d'une adresse IPv4 ?");
                questionDAO.insertOption(q, "32 bits", true);
                questionDAO.insertOption(q, "64 bits", false);
                questionDAO.insertOption(q, "128 bits", false);
                questionDAO.insertOption(q, "16 bits", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel est le port par défaut de SSH ?");
                questionDAO.insertOption(q, "22", true);
                questionDAO.insertOption(q, "21", false);
                questionDAO.insertOption(q, "25", false);
                questionDAO.insertOption(q, "3389", false);
                inserted++;
            }

            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle commande affiche la table de routage sur un système ?");
                questionDAO.insertOption(q, "route / netstat -r", true);
                questionDAO.insertOption(q, "ping", false);
                questionDAO.insertOption(q, "nslookup", false);
                questionDAO.insertOption(q, "tracert uniquement", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel protocole est utilisé pour envoyer des emails ?");
                questionDAO.insertOption(q, "SMTP", true);
                questionDAO.insertOption(q, "SNMP", false);
                questionDAO.insertOption(q, "SFTP", false);
                questionDAO.insertOption(q, "SCP", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel protocole permet de récupérer des emails depuis un serveur (classique) ?");
                questionDAO.insertOption(q, "IMAP/POP3", true);
                questionDAO.insertOption(q, "SMTP", false);
                questionDAO.insertOption(q, "DHCP", false);
                questionDAO.insertOption(q, "ARP", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel champ IP est décrémenté à chaque routeur ?");
                questionDAO.insertOption(q, "TTL", true);
                questionDAO.insertOption(q, "MTU", false);
                questionDAO.insertOption(q, "MAC", false);
                questionDAO.insertOption(q, "PORT", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.MULTIPLE, "Quelles sont des adresses IPv4 privées ?");
                questionDAO.insertOption(q, "10.0.0.0/8", true);
                questionDAO.insertOption(q, "172.16.0.0/12", true);
                questionDAO.insertOption(q, "192.168.0.0/16", true);
                questionDAO.insertOption(q, "8.8.8.8", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle couche OSI correspond au routage IP ?");
                questionDAO.insertOption(q, "Couche 3 (Réseau)", true);
                questionDAO.insertOption(q, "Couche 2 (Liaison)", false);
                questionDAO.insertOption(q, "Couche 4 (Transport)", false);
                questionDAO.insertOption(q, "Couche 7 (Application)", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "À quoi sert NAT ?");
                questionDAO.insertOption(q, "Traduire des adresses privées en adresse(s) publique(s)", true);
                questionDAO.insertOption(q, "Chiffrer le trafic", false);
                questionDAO.insertOption(q, "Accélérer DNS", false);
                questionDAO.insertOption(q, "Remplacer DHCP", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.MULTIPLE, "À propos de TCP, quelles affirmations sont vraies ?");
                questionDAO.insertOption(q, "Fiable (ACK, retransmissions)", true);
                questionDAO.insertOption(q, "Orienté connexion (3-way handshake)", true);
                questionDAO.insertOption(q, "Sans contrôle de congestion", false);
                questionDAO.insertOption(q, "Toujours plus rapide que UDP", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle commande teste la connectivité ICMP ?");
                questionDAO.insertOption(q, "ping", true);
                questionDAO.insertOption(q, "ssh", false);
                questionDAO.insertOption(q, "curl", false);
                questionDAO.insertOption(q, "ipconfig", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel protocole synchronise l'heure sur un réseau ?");
                questionDAO.insertOption(q, "NTP", true);
                questionDAO.insertOption(q, "FTP", false);
                questionDAO.insertOption(q, "Telnet", false);
                questionDAO.insertOption(q, "SNMP", false);
                inserted++;
            }
        } else {
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "En Java, quelle structure est la plus adaptée pour un accès clé -> valeur ?");
                questionDAO.insertOption(q, "HashMap", true);
                questionDAO.insertOption(q, "ArrayList", false);
                questionDAO.insertOption(q, "String", false);
                questionDAO.insertOption(q, "Stack", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "À quoi sert un try-with-resources en Java ?");
                questionDAO.insertOption(q, "Fermer automatiquement les ressources", true);
                questionDAO.insertOption(q, "Accélérer le code", false);
                questionDAO.insertOption(q, "Créer un thread", false);
                questionDAO.insertOption(q, "Désactiver le GC", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.MULTIPLE, "Quels sont des principes SOLID ?");
                questionDAO.insertOption(q, "Single Responsibility", true);
                questionDAO.insertOption(q, "Open/Closed", true);
                questionDAO.insertOption(q, "Don't Repeat Yourself", false);
                questionDAO.insertOption(q, "Dependency Inversion", true);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle est la différence principale entre interface et classe abstraite ?");
                questionDAO.insertOption(q, "Une interface définit un contrat; une abstraite peut porter de l'état", true);
                questionDAO.insertOption(q, "Une interface ne peut pas être implémentée", false);
                questionDAO.insertOption(q, "Une abstraite ne peut pas avoir de méthodes", false);
                questionDAO.insertOption(q, "Aucune différence", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel verbe HTTP est utilisé pour mettre à jour complètement une ressource ?");
                questionDAO.insertOption(q, "PUT", true);
                questionDAO.insertOption(q, "GET", false);
                questionDAO.insertOption(q, "TRACE", false);
                questionDAO.insertOption(q, "CONNECT", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel pattern permet de séparer la logique métier de l'UI dans une app web ?");
                questionDAO.insertOption(q, "MVC", true);
                questionDAO.insertOption(q, "Singleton", false);
                questionDAO.insertOption(q, "Prototype", false);
                questionDAO.insertOption(q, "Flyweight", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.MULTIPLE, "Qu'est-ce qui est vrai à propos des exceptions en Java ?");
                questionDAO.insertOption(q, "RuntimeException est non-checkée", true);
                questionDAO.insertOption(q, "IOException est checkée", true);
                questionDAO.insertOption(q, "Toutes les exceptions doivent être catchées", false);
                questionDAO.insertOption(q, "finally est toujours exécuté (sauf arrêt brutal)", true);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Dans une servlet, quelle méthode correspond typiquement à une requête GET ?");
                questionDAO.insertOption(q, "doGet", true);
                questionDAO.insertOption(q, "doPost", false);
                questionDAO.insertOption(q, "init", false);
                questionDAO.insertOption(q, "destroy", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel mot-clé Java permet l'héritage d'une classe ?");
                questionDAO.insertOption(q, "extends", true);
                questionDAO.insertOption(q, "implements", false);
                questionDAO.insertOption(q, "inherits", false);
                questionDAO.insertOption(q, "super", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle collection garantit l'unicité des éléments ?");
                questionDAO.insertOption(q, "Set", true);
                questionDAO.insertOption(q, "List", false);
                questionDAO.insertOption(q, "Map", false);
                questionDAO.insertOption(q, "Queue", false);
                inserted++;
            }

            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle annotation déclare une servlet avec une URL ?");
                questionDAO.insertOption(q, "@WebServlet", true);
                questionDAO.insertOption(q, "@Controller", false);
                questionDAO.insertOption(q, "@Service", false);
                questionDAO.insertOption(q, "@Entity", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Qu'est-ce qu'un POJO ?");
                questionDAO.insertOption(q, "Un objet Java simple sans dépendances framework", true);
                questionDAO.insertOption(q, "Un thread Java", false);
                questionDAO.insertOption(q, "Une requête SQL", false);
                questionDAO.insertOption(q, "Un servlet container", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.MULTIPLE, "Quelles collections préservent l'ordre d'insertion ?");
                questionDAO.insertOption(q, "ArrayList", true);
                questionDAO.insertOption(q, "LinkedHashSet", true);
                questionDAO.insertOption(q, "HashSet", false);
                questionDAO.insertOption(q, "TreeSet", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quelle est la méthode pour lire un paramètre de requête dans HttpServletRequest ?");
                questionDAO.insertOption(q, "getParameter", true);
                questionDAO.insertOption(q, "getAttribute", false);
                questionDAO.insertOption(q, "setAttribute", false);
                questionDAO.insertOption(q, "getHeaderNames", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel statut HTTP correspond à une redirection ?");
                questionDAO.insertOption(q, "302", true);
                questionDAO.insertOption(q, "200", false);
                questionDAO.insertOption(q, "404", false);
                questionDAO.insertOption(q, "500", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Que fait Maven avec le packaging 'war' ?");
                questionDAO.insertOption(q, "Génère une archive déployable sur Tomcat", true);
                questionDAO.insertOption(q, "Lance automatiquement MySQL", false);
                questionDAO.insertOption(q, "Compile sans dépendances", false);
                questionDAO.insertOption(q, "Crée une image Docker", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.MULTIPLE, "Quelles sont des bonnes pratiques sécurité web ?");
                questionDAO.insertOption(q, "Valider côté serveur", true);
                questionDAO.insertOption(q, "Échapper l'affichage (XSS)", true);
                questionDAO.insertOption(q, "Mettre les mots de passe en clair", false);
                questionDAO.insertOption(q, "Utiliser HTTPS", true);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "En Java, quel mot-clé permet de créer une constante ?");
                questionDAO.insertOption(q, "final", true);
                questionDAO.insertOption(q, "const", false);
                questionDAO.insertOption(q, "static", false);
                questionDAO.insertOption(q, "volatile", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Que signifie REST en API web ?");
                questionDAO.insertOption(q, "Un style d'architecture basé sur les ressources", true);
                questionDAO.insertOption(q, "Un protocole de chiffrement", false);
                questionDAO.insertOption(q, "Un langage SQL", false);
                questionDAO.insertOption(q, "Un serveur web", false);
                inserted++;
            }
            if (existing + inserted < QUESTION_LIMIT) {
                long q = questionDAO.insertQuestion(themeId, Question.Type.SINGLE, "Quel type Java utilise-t-on souvent pour éviter NullPointerException dans certains cas ?");
                questionDAO.insertOption(q, "Optional", true);
                questionDAO.insertOption(q, "NullSafe", false);
                questionDAO.insertOption(q, "Maybe", false);
                questionDAO.insertOption(q, "Void", false);
                inserted++;
            }
        }
    }
}
