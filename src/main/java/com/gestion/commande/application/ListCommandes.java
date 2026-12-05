package com.gestion.commande.application;

import com.gestion.commande.domain.model.Commande;
import com.gestion.commande.domain.port.out.CommandeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ListCommandes {

	private static final Logger log = LoggerFactory.getLogger(ListCommandes.class);

	private final CommandeRepository commandeRepository;

	public ListCommandes(CommandeRepository commandeRepository) {
		this.commandeRepository = commandeRepository;
	}

	@Transactional(readOnly = true)
	public List<Commande> execute(String clientId) {
		List<Commande> commandes = (clientId == null || clientId.isBlank())
				? commandeRepository.findAll()
				: commandeRepository.findByClientId(clientId.trim());
		log.debug("Liste commandes size={} clientIdFilter={}", commandes.size(), clientId);
		return commandes;
	}
}
