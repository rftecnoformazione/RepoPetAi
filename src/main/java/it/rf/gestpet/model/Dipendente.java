package it.rf.gestpet.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;

@Entity
@Table(name = "dipendente")
public class Dipendente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_dipendente")
    private Long idDipendente;

    @Column(name = "nome_dipendente")
    private String nomeDipendente;

    @Column(name = "cognome_dipendente")
    private String cognomeDipendente;

    @Column(name = "codice_fiscale_dipendente")
    private String codiceFiscaleDipendente;

    @Column(name = "user_dipendente")
    private String userDipendente;

    @Column(name = "password_dipendente")
    private String passwordDipendente;

    @Column(name = "disponibilita", nullable = false)
    private boolean disponibilita;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    private CategoriaDipendente categoria;

    @OneToMany(mappedBy = "dipendente")
    private List<Eroga> erogazioni;

    public CategoriaDipendente getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaDipendente categoria) {
        this.categoria = categoria;
    }

    public Long getIdDipendente() {
        return idDipendente;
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

    public String getCodiceFiscaleDipendente() {
        return codiceFiscaleDipendente;
    }

    public void setCodiceFiscaleDipendente(String codiceFiscaleDipendente) {
        this.codiceFiscaleDipendente = codiceFiscaleDipendente;
    }

    public String getUserDipendente() {
        return userDipendente;
    }

    public void setUserDipendente(String userDipendente) {
        this.userDipendente = userDipendente;
    }

    public String getPasswordDipendente() {
        return passwordDipendente;
    }

    public void setPasswordDipendente(String passwordDipendente) {
        this.passwordDipendente = passwordDipendente;
    }

    public boolean isDisponibilita() {
        return disponibilita;
    }

    public void setDisponibilita(boolean disponibilita) {
        this.disponibilita = disponibilita;
    }

    public List<Eroga> getErogazioni() {
        return erogazioni;
    }
}
