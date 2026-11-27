package it.rf.petcentermod.dto;

public class DipendenteResponse {

    private Long idDipendente;
    private String nomeDipendente;
    private String cognomeDipendente;
    private String userDipendente;
    private String cfDipendente;

    public DipendenteResponse() {
    }

    public DipendenteResponse(Long idDipendente,
            String nomeDipendente,
            String cognomeDipendente,
            String userDipendente,
            String cfDipendente) {

        this.idDipendente = idDipendente;
        this.nomeDipendente = nomeDipendente;
        this.cognomeDipendente = cognomeDipendente;
        this.userDipendente = userDipendente;
        this.cfDipendente = cfDipendente;
    }

    public Long getIdDipendente() {
        return idDipendente;
    }

    public void setIdDipendente(Long idDipendente) {
        this.idDipendente = idDipendente;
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

    public String getCfDipendente() {
        return cfDipendente;
    }

    public void setCfDipendente(String cfDipendente) {
        this.cfDipendente = cfDipendente;
    }
}