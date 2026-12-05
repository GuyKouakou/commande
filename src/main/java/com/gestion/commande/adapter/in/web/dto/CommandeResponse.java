package com.gestion.commande.adapter.in.web.dto;

import com.gestion.commande.domain.model.StatutCommande;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CommandeResponse(
		UUID id,
		String clientId,
		StatutCommande statut,
		List<LigneResponse> lignes,
		BigDecimal montantTotal,
		Instant creeeLe,
		Instant confirmeeLe
) {
}
