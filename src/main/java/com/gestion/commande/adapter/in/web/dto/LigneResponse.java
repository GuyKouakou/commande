package com.gestion.commande.adapter.in.web.dto;

import java.math.BigDecimal;

public record LigneResponse(
		String referenceArticle,
		int quantite,
		BigDecimal prixUnitaire,
		BigDecimal montantLigne
) {
}
