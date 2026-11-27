package it.rf.gestpet.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "fascia")
public class Fascia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_fascia")
    private Long idFascia;

    @Column(name = "durata_fascia_min")
    private int durataFasciaMin;

    @Column(name = "ora_inizio")
    private LocalTime oraInizio;

    @Column(name = "ora_fine")
    private LocalTime oraFine;

    @OneToMany(mappedBy = "fascia")
    private List<Eroga> erogazioni;

    public Long getIdFascia() {
        return idFascia;
    }

    public int getDurataFasciaMin() {
        return durataFasciaMin;
    }

    public void setDurataFasciaMin(int durataFasciaMin) {
        this.durataFasciaMin = durataFasciaMin;
    }

    public LocalTime getOraInizio() {
        return oraInizio;
    }

    public void setOraInizio(LocalTime oraInizio) {
        this.oraInizio = oraInizio;
    }

    public LocalTime getOraFine() {
        return oraFine;
    }

    public void setOraFine(LocalTime oraFine) {
        this.oraFine = oraFine;
    }

    public List<Eroga> getErogazioni() {
        return erogazioni;
    }
}
