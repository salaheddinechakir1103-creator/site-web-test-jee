package ma.gestiontest.model;

public class AdminQuestionRow {

    private Long questionId;
    private String themeLibelle;
    private String type;
    private String enonce;
    private Integer optionCount;

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getThemeLibelle() {
        return themeLibelle;
    }

    public void setThemeLibelle(String themeLibelle) {
        this.themeLibelle = themeLibelle;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getEnonce() {
        return enonce;
    }

    public void setEnonce(String enonce) {
        this.enonce = enonce;
    }

    public Integer getOptionCount() {
        return optionCount;
    }

    public void setOptionCount(Integer optionCount) {
        this.optionCount = optionCount;
    }
}
