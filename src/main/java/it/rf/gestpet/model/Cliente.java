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
@Table(name = "cliente")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Long idCliente;

    @Column(name = "nome_cliente", nullable = false)
    private String nomeCliente;

    @Column(name = "cognome_cliente", nullable = false)
    private String cognomeCliente;

    @Column(name = "codice_fiscale_cliente", nullable = false, unique = true, length = 16)
    private String codiceFiscaleCliente;

    @Column(name = "email_cliente", nullable = false)
    private String emailCliente;

    @Column(name = "password_cliente", nullable = false)
    private String passwordCliente;

    @OneToMany(mappedBy = "cliente")
    private List<Ordine> ordini;

    @OneToMany(mappedBy = "cliente")
    private List<Possiede> possessi;

    public List<Possiede> getPossessi() {
        return possessi;
    }

    public List<Ordine> getOrdini() {
        return ordini;
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public String getCognomeCliente() {
        return cognomeCliente;
    }

    public void setCognomeCliente(String cognomeCliente) {
        this.cognomeCliente = cognomeCliente;
    }

    public String getCodiceFiscaleCliente() {
        return codiceFiscaleCliente;
    }

    public void setCodiceFiscaleCliente(String codiceFiscaleCliente) {
        this.codiceFiscaleCliente = codiceFiscaleCliente;
    }

    public String getEmailCliente() {
        return emailCliente;
    }

    public void setEmailCliente(String emailCliente) {
        this.emailCliente = emailCliente;
    }

    public String getPasswordCliente() {
        return passwordCliente;
    }

    public void setPasswordCliente(String passwordCliente) {
        this.passwordCliente = passwordCliente;
    }
}
