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
@Table(name = "pet")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pet")
    private Long idPet;

    @Column(name = "nome_pet")
    private String nomePet;

    @Column(name = "peso_pet")
    private BigDecimal pesoPet;

    @Column(name = "numero_chip", unique = true)
    private String numeroChip;

    @OneToMany(mappedBy = "pet")
    private List<Possiede> possessi;

    @OneToMany(mappedBy = "pet")
    private List<Ordine> ordini;

    public Long getIdPet() {
        return idPet;
    }

    public String getNomePet() {
        return nomePet;
    }

    public void setNomePet(String nomePet) {
        this.nomePet = nomePet;
    }

    public BigDecimal getPesoPet() {
        return pesoPet;
    }

    public void setPesoPet(BigDecimal pesoPet) {
        this.pesoPet = pesoPet;
    }

    public String getNumeroChip() {
        return numeroChip;
    }

    public void setNumeroChip(String numeroChip) {
        this.numeroChip = numeroChip;
    }

    public List<Possiede> getPossessi() {
        return possessi;
    }

    public List<Ordine> getOrdini() {
        return ordini;
    }
}
