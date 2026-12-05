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
public class CancelCommande {

	private static final Logger log = LoggerFactory.getLogger(CancelCommande.class);

	private final CommandeRepository commandeRepository;

	public CancelCommande(CommandeRepository commandeRepository) {
		this.commandeRepository = commandeRepository;
	}

	@Transactional
	public Commande execute(UUID id) {
		Commande commande = commandeRepository.findById(id)
				.orElseThrow(() -> new CommandeNotFoundException(id));
		commande.annuler();
		Commande saved = commandeRepository.save(commande);
		log.info("Commande annulée id={}", id);
		return saved;
	}
}
