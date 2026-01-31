package ma.gestiontest.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class AdminResultRow {

    private Long resultatId;
    private String codeSession;
    private String candidatNom;
    private String candidatPrenom;
    private String candidatEcole;
    private String themeLibelle;
    private Integer score;
    private Integer nbCorrect;
    private Integer nbTotal;
    private LocalDateTime dateResultat;
    private LocalDate dateExam;
    private LocalTime heureDebut;
    private LocalTime heureFin;

    public Long getResultatId() {
        return resultatId;
    }

    public void setResultatId(Long resultatId) {
        this.resultatId = resultatId;
    }

    public String getCodeSession() {
        return codeSession;
    }

    public void setCodeSession(String codeSession) {
        this.codeSession = codeSession;
    }

    public String getCandidatNom() {
        return candidatNom;
    }

    public void setCandidatNom(String candidatNom) {
        this.candidatNom = candidatNom;
    }

    public String getCandidatPrenom() {
        return candidatPrenom;
    }

    public void setCandidatPrenom(String candidatPrenom) {
        this.candidatPrenom = candidatPrenom;
    }

    public String getCandidatEcole() {
        return candidatEcole;
    }

    public void setCandidatEcole(String candidatEcole) {
        this.candidatEcole = candidatEcole;
    }

    public String getThemeLibelle() {
        return themeLibelle;
    }

    public void setThemeLibelle(String themeLibelle) {
        this.themeLibelle = themeLibelle;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getNbCorrect() {
        return nbCorrect;
    }

    public void setNbCorrect(Integer nbCorrect) {
        this.nbCorrect = nbCorrect;
    }

    public Integer getNbTotal() {
        return nbTotal;
    }

    public void setNbTotal(Integer nbTotal) {
        this.nbTotal = nbTotal;
    }

    public LocalDateTime getDateResultat() {
        return dateResultat;
    }

    public void setDateResultat(LocalDateTime dateResultat) {
        this.dateResultat = dateResultat;
    }

    public LocalDate getDateExam() {
        return dateExam;
    }

    public void setDateExam(LocalDate dateExam) {
        this.dateExam = dateExam;
    }

    public LocalTime getHeureDebut() {
        return heureDebut;
    }

    public void setHeureDebut(LocalTime heureDebut) {
        this.heureDebut = heureDebut;
    }

    public LocalTime getHeureFin() {
        return heureFin;
    }

    public void setHeureFin(LocalTime heureFin) {
        this.heureFin = heureFin;
    }
}
