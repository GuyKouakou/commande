package com.gestion.commande.application;

import com.gestion.commande.domain.exception.CommandeNotFoundException;
import com.gestion.commande.domain.model.Commande;
import com.gestion.commande.domain.port.out.CommandeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetCommande {

	private static final Logger log = LoggerFactory.getLogger(GetCommande.class);

	private final CommandeRepository commandeRepository;

	public GetCommande(CommandeRepository commandeRepository) {
		this.commandeRepository = commandeRepository;
	}

	@Transactional(readOnly = true)
	public Commande execute(UUID id) {
		Commande commande = commandeRepository.findById(id)
				.orElseThrow(() -> new CommandeNotFoundException(id));
		log.debug("Commande consultée id={}", id);
		return commande;
	}
}
