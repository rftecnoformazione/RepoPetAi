package it.rf.petcentermod.controller;

import java.sql.SQLIntegrityConstraintViolationException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import it.rf.petcentermod.dto.DipendenteRequest;
import it.rf.petcentermod.dto.DipendenteResponse;
import it.rf.petcentermod.service.DipendenteService;

@RestController
@RequestMapping("operatore")
public class DipendenteController {

	
	@Autowired
	private DipendenteService dipServ;
	
	@PostMapping("salvaOperatore")
	public ResponseEntity<DipendenteResponse>salvaOperatore(DipendenteRequest dip)
	{
		
		try {
			DipendenteResponse d= this.dipServ.salvaDipendente(dip);
			return ResponseEntity.ok(d);
			
		} catch (SQLIntegrityConstraintViolationException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			
			if(e.getMessage().contains("Duplicate"))
			{
				return ResponseEntity.status(409).body(dip);
			}
		}
		
	
		
	}
	
	
}
