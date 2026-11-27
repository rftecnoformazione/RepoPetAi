package it.rf.gestpet.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;

@Entity
@Table(name = "eroga", uniqueConstraints = @UniqueConstraint(name = "uk_eroga_operatore_data_fascia",
        columnNames = {"id_dipendente", "data_erogazione", "id_fascia"}))
public class Eroga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_erogazione")
    private Long idErogazione;

    @Column(name = "data_erogazione")
    private LocalDate dataErogazione;

    @Column(name = "note")
    private String note;

    @Column(name = "erogato", nullable = false)
    private boolean erogato;

    @ManyToOne
    @JoinColumn(name = "id_servizio")
    private Servizio servizio;

    @ManyToOne
    @JoinColumn(name = "id_dipendente")
    private Dipendente dipendente;

    @ManyToOne
    @JoinColumn(name = "id_fascia")
    private Fascia fascia;

    public Long getIdErogazione() {
        return idErogazione;
    }

    public LocalDate getDataErogazione() {
        return dataErogazione;
    }

    public void setDataErogazione(LocalDate dataErogazione) {
        this.dataErogazione = dataErogazione;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public boolean isErogato() {
        return erogato;
    }

    public void setErogato(boolean erogato) {
        this.erogato = erogato;
    }

    public Servizio getServizio() {
        return servizio;
    }

    public void setServizio(Servizio servizio) {
        this.servizio = servizio;
    }

    public Dipendente getDipendente() {
        return dipendente;
    }

    public void setDipendente(Dipendente dipendente) {
        this.dipendente = dipendente;
    }

    public Fascia getFascia() {
        return fascia;
    }

    public void setFascia(Fascia fascia) {
        this.fascia = fascia;
    }
}
