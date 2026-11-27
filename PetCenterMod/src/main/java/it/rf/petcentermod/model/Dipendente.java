package it.rf.petcentermod.model;

import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="dipendente")
public class Dipendente {
	
	
	@Id
	@Column
	@GeneratedValue(strategy =GenerationType.IDENTITY)
	private Long idDipendente;
	
	@Column
	private String nomeDipendente;
	
	@Column
	private String cognomeDipendente;
	
	@Column(unique = true)
	private String userDipendente;
	
	@Column
	private String pswDipendente;
	
	
	
	@Column(unique = true)
	private String cfDipendente;
	
	
	public Dipendente() {
		// TODO Auto-generated constructor stub
	}




	public Dipendente(Long idDipendente, String nomeDipendente, String cognomeDipendente, String userDipendente,
			String pswDipendente, String cfDipendente) {
		super();
		this.idDipendente = idDipendente;
		this.nomeDipendente = nomeDipendente;
		this.cognomeDipendente = cognomeDipendente;
		this.userDipendente = userDipendente;
		this.pswDipendente = pswDipendente;
		this.cfDipendente = cfDipendente;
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


	public String getCfDipendente() {
		return cfDipendente;
	}


	public void setCfDipendente(String cfDipendente) {
		this.cfDipendente = cfDipendente;
	}
	


}
