package com.webapp.calendarioCondiviso.invito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.webapp.calendarioCondiviso.TokenUtils;
import com.webapp.calendarioCondiviso.auth.jwt.JwtService;
import com.webapp.calendarioCondiviso.exception.ExpiredTokenException;
import com.webapp.calendarioCondiviso.exception.InvitoNotFoundException;
import com.webapp.calendarioCondiviso.exception.OrganizzazioneNotFoundException;
import com.webapp.calendarioCondiviso.invito.dto.InvitoCreateDTO;
import com.webapp.calendarioCondiviso.invito.dto.InvitoResponseDTO;
import com.webapp.calendarioCondiviso.organizzazione.Organizzazione;
import com.webapp.calendarioCondiviso.organizzazione.OrganizzazioneRepository;

@Service
public class InvitoServiceImpl implements InvitoService{
	
	@Autowired
	OrganizzazioneRepository organizzazioneRepository;
	
	@Autowired
	InvitoMapper invitoMapper;
	
	@Autowired
	InvitoRepository invitoRepository;
	
	@Autowired
	JwtService jwtService;

	@Override
	public UUID inserisciInvito(String authorization) {
		
		String jwt = authorization.substring(7);
		
		try {
			
			final UUID uuidOrg = UUID.fromString(jwtService.estraiUUID(jwt));
			
			InvitoCreateDTO createDto = new InvitoCreateDTO(uuidOrg);
			
			Organizzazione organizzazione = organizzazioneRepository.findById(uuidOrg)
					.orElseThrow(() -> new OrganizzazioneNotFoundException("Organizzazione non trovata"));
			
			Invito invito = invitoMapper.toEntity(createDto);
			
			invito.setOrganizzazione(organizzazione);
			
			invito.setTimeGenerato(ZonedDateTime.now(ZoneId.of("Europe/Rome")));
			
			invito.setScadenzaToken(TokenUtils.generaScadenzaTokenInvito());
			
			invitoRepository.save(invito);
			
			InvitoResponseDTO responseDto = invitoMapper.toDto(invito);
			
			return responseDto.getIdToken();
			
			
			
			
		} catch (IllegalArgumentException ex) {
			
			throw new IllegalArgumentException(ex);
			
		}
		
	}

	@Override
	public InvitoResponseDTO verificaToken(UUID uuid) {

		Invito invito = invitoRepository.findById(uuid)
				.orElseThrow(()-> new InvitoNotFoundException("Invito non trovato!"));
		
		if (invito.getScadenzaToken().isBefore(ZonedDateTime.now(ZoneId.of("Europe/Rome")))) {
			
			throw new ExpiredTokenException ("Invito"+uuid.toString()+" scaduto!");
		}
		
		return invitoMapper.toDto(invito);
	}

	@Override
	public void eliminaInvito(UUID uuid) {

		Invito invito = invitoRepository.findById(uuid)
				.orElseThrow(()-> new InvitoNotFoundException ("Invito non trovato!"));
		
		invitoRepository.delete(invito);
		
	}

}
