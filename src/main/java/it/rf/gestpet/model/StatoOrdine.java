package it.rf.gestpet.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;

@Entity
@Table(name = "stato_ordine")
public class StatoOrdine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_stato_ordine")
    private Long idStatoOrdine;

    @Column(name = "nome_stato_ordine")
    private String nomeStatoOrdine;

    @Column(name = "descrizione_stato_ordine")
    private String descrizioneStatoOrdine;

    @OneToMany(mappedBy = "statoOrdine")
    private List<Ordine> ordini;

    public Long getIdStatoOrdine() {
        return idStatoOrdine;
    }

    public String getNomeStatoOrdine() {
        return nomeStatoOrdine;
    }

    public void setNomeStatoOrdine(String nomeStatoOrdine) {
        this.nomeStatoOrdine = nomeStatoOrdine;
    }

    public String getDescrizioneStatoOrdine() {
        return descrizioneStatoOrdine;
    }

    public void setDescrizioneStatoOrdine(String descrizioneStatoOrdine) {
        this.descrizioneStatoOrdine = descrizioneStatoOrdine;
    }

    public List<Ordine> getOrdini() {
        return ordini;
    }
}
