package it.rf.gestpet.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "tipo_servizio")
public class TipoServizio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_servizio")
    private Long idTipoServizio;

    @Column(name = "nome_servizio")
    private String nomeServizio;

    @Column(name = "durata_minuti")
    private int durataMinuti;

    @Column(name = "prezzo_servizio", precision = 12, scale = 2)
    private BigDecimal prezzoServizio;

    @OneToMany(mappedBy = "tipoServizio")
    private List<Servizio> servizi;

    public Long getIdTipoServizio() {
        return idTipoServizio;
    }

    public String getNomeServizio() {
        return nomeServizio;
    }

    public void setNomeServizio(String nomeServizio) {
        this.nomeServizio = nomeServizio;
    }

    public int getDurataMinuti() {
        return durataMinuti;
    }

    public void setDurataMinuti(int durataMinuti) {
        this.durataMinuti = durataMinuti;
    }

    public BigDecimal getPrezzoServizio() {
        return prezzoServizio;
    }

    public void setPrezzoServizio(BigDecimal prezzoServizio) {
        this.prezzoServizio = prezzoServizio;
    }

    public List<Servizio> getServizi() {
        return servizi;
    }
}
