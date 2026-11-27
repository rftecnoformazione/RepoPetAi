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
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "servizio")
public class Servizio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_servizio")
    private Long idServizio;

    @Column(name = "prezzo_servizio", precision = 12, scale = 2)
    private BigDecimal prezzoServizio;

    @Column(name = "note")
    private String note;

    @ManyToOne
    @JoinColumn(name = "id_ordine")
    private Ordine ordine;

    @ManyToOne
    @JoinColumn(name = "id_tipo_servizio")
    private TipoServizio tipoServizio;

    @OneToMany(mappedBy = "servizio")
    private List<Eroga> erogazioni;

    public List<Eroga> getErogazioni() {
        return erogazioni;
    }

    public Long getIdServizio() {
        return idServizio;
    }

    public BigDecimal getPrezzoServizio() {
        return prezzoServizio;
    }

    public void setPrezzoServizio(BigDecimal prezzoServizio) {
        this.prezzoServizio = prezzoServizio;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Ordine getOrdine() {
        return ordine;
    }

    public void setOrdine(Ordine ordine) {
        this.ordine = ordine;
    }

    public TipoServizio getTipoServizio() {
        return tipoServizio;
    }

    public void setTipoServizio(TipoServizio tipoServizio) {
        this.tipoServizio = tipoServizio;
    }
}
