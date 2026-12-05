package com.gestion.commande.application;

import com.gestion.commande.domain.model.Commande;
import com.gestion.commande.domain.model.LigneCommande;
import com.gestion.commande.domain.port.out.CommandeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CreateCommande {

	private static final Logger log = LoggerFactory.getLogger(CreateCommande.class);

	private final CommandeRepository commandeRepository;

	public CreateCommande(CommandeRepository commandeRepository) {
		this.commandeRepository = commandeRepository;
	}

	@Transactional
	public Commande execute(String clientId, List<LigneCommandeCommand> lignes) {
		List<LigneCommande> domainLignes = lignes.stream()
				.map(l -> LigneCommande.of(l.referenceArticle(), l.quantite(), l.prixUnitaire()))
				.toList();
		Commande commande = Commande.creer(clientId, domainLignes);
		Commande saved = commandeRepository.save(commande);
		log.info("Commande créée id={} clientId={} total={}", saved.getId(), saved.getClientId(),
				saved.getMontantTotal());
		return saved;
	}

	public record LigneCommandeCommand(String referenceArticle, int quantite, BigDecimal prixUnitaire) {
	}
}
