package com.gestion.commande.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class LigneCommande {

	private final String referenceArticle;
	private final int quantite;
	private final BigDecimal prixUnitaire;
	private final BigDecimal montantLigne;

	private LigneCommande(String referenceArticle, int quantite, BigDecimal prixUnitaire) {
		this.referenceArticle = referenceArticle;
		this.quantite = quantite;
		this.prixUnitaire = prixUnitaire.setScale(2, RoundingMode.HALF_UP);
		this.montantLigne = this.prixUnitaire.multiply(BigDecimal.valueOf(quantite)).setScale(2, RoundingMode.HALF_UP);
	}

	public static LigneCommande of(String referenceArticle, int quantite, BigDecimal prixUnitaire) {
		if (referenceArticle == null || referenceArticle.isBlank()) {
			throw new IllegalArgumentException("La référence article est obligatoire");
		}
		if (quantite <= 0) {
			throw new IllegalArgumentException("La quantité doit être strictement positive");
		}
		if (prixUnitaire == null || prixUnitaire.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException("Le prix unitaire doit être supérieur ou égal à zéro");
		}
		return new LigneCommande(referenceArticle.trim(), quantite, prixUnitaire);
	}

	public String getReferenceArticle() {
		return referenceArticle;
	}

	public int getQuantite() {
		return quantite;
	}

	public BigDecimal getPrixUnitaire() {
		return prixUnitaire;
	}

	public BigDecimal getMontantLigne() {
		return montantLigne;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof LigneCommande that)) {
			return false;
		}
		return quantite == that.quantite
				&& Objects.equals(referenceArticle, that.referenceArticle)
				&& Objects.equals(prixUnitaire, that.prixUnitaire);
	}

	@Override
	public int hashCode() {
		return Objects.hash(referenceArticle, quantite, prixUnitaire);
	}
}
