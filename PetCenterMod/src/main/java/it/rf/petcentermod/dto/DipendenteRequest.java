package it.rf.petcentermod.dto;

public class DipendenteRequest {

    private String nomeDipendente ;
    private String cognomeDipendente;
    private String userDipendente;
    private String pswDipendente;
    private String cfDipendente;

    public DipendenteRequest() {
    }

    public DipendenteRequest(String nomeDipendente,
            String cognomeDipendente,
            String userDipendente,
            String pswDipendente,
            String cfDipendente) {

        this.nomeDipendente = nomeDipendente;
        this.cognomeDipendente = cognomeDipendente;
        this.userDipendente = userDipendente;
        this.pswDipendente = pswDipendente;
        this.cfDipendente = cfDipendente;
    }

    public String getNomeDipendente() {
        return nomeDipendente;
    }

    public void setNomeDipendente(String nomeDipendente) {
        this.nomeDipendente = nomeDipendente;
    }

    public String getCognomeDipendente() {
        return cognomeDipendente;
    }

    public void setCognomeDipendente(String cognomeDipendente) {
        this.cognomeDipendente = cognomeDipendente;
    }

    public String getUserDipendente() {
        return userDipendente;
    }

    public void setUserDipendente(String userDipendente) {
        this.userDipendente = userDipendente;
    }

    public String getPswDipendente() {
        return pswDipendente;
    }

    public void setPswDipendente(String pswDipendente) {
        this.pswDipendente = pswDipendente;
    }

    public String getCfDipendente() {
        return cfDipendente;
    }

    public void setCfDipendente(String cfDipendente) {
        this.cfDipendente = cfDipendente;
    }
}