package com.gestion.commande.adapter.in.web;

import com.gestion.commande.adapter.in.web.dto.CommandeResponse;
import com.gestion.commande.adapter.in.web.dto.LigneResponse;
import com.gestion.commande.domain.model.Commande;

import java.util.List;

final class CommandeMapper {

	private CommandeMapper() {
	}

	static CommandeResponse toResponse(Commande commande) {
		List<LigneResponse> lignes = commande.getLignes().stream()
				.map(l -> new LigneResponse(l.getReferenceArticle(), l.getQuantite(), l.getPrixUnitaire(),
						l.getMontantLigne()))
				.toList();
		return new CommandeResponse(commande.getId(), commande.getClientId(), commande.getStatut(), lignes,
				commande.getMontantTotal(), commande.getCreeeLe(), commande.getConfirmeeLe());
	}
}
