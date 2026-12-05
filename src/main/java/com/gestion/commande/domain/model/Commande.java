package com.gestion.commande.domain.model;

import com.gestion.commande.domain.exception.InvalidCommandeException;
import com.gestion.commande.domain.exception.InvalidStatutTransitionException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class Commande {

	private static final int MAX_LIGNES = 100;

	private final UUID id;
	private final String clientId;
	private StatutCommande statut;
	private final List<LigneCommande> lignes;
	private final BigDecimal montantTotal;
	private final Instant creeeLe;
	private Instant confirmeeLe;
	private long version;

	private Commande(UUID id, String clientId, StatutCommande statut, List<LigneCommande> lignes,
			BigDecimal montantTotal, Instant creeeLe, Instant confirmeeLe, long version) {
		this.id = id;
		this.clientId = clientId;
		this.statut = statut;
		this.lignes = List.copyOf(lignes);
		this.montantTotal = montantTotal;
		this.creeeLe = creeeLe;
		this.confirmeeLe = confirmeeLe;
		this.version = version;
	}

	public static Commande creer(String clientId, List<LigneCommande> lignes) {
		String normalizedClient = normalizeClientId(clientId);
		List<LigneCommande> normalizedLignes = validateLignes(lignes);
		BigDecimal total = normalizedLignes.stream()
				.map(LigneCommande::getMontantLigne)
				.reduce(BigDecimal.ZERO, BigDecimal::add)
				.setScale(2, RoundingMode.HALF_UP);
		return new Commande(UUID.randomUUID(), normalizedClient, StatutCommande.CREATED, normalizedLignes, total,
				Instant.now(), null, 0L);
	}

	public static Commande rehydrate(UUID id, String clientId, StatutCommande statut, List<LigneCommande> lignes,
			BigDecimal montantTotal, Instant creeeLe, Instant confirmeeLe, long version) {
		return new Commande(id, clientId, statut, lignes, montantTotal, creeeLe, confirmeeLe, version);
	}

	public void confirmer() {
		if (statut != StatutCommande.CREATED) {
			throw new InvalidStatutTransitionException(
					"Seule une commande CREATED peut être confirmée (statut actuel: " + statut + ")");
		}
		this.statut = StatutCommande.CONFIRMED;
		this.confirmeeLe = Instant.now();
	}

	public void annuler() {
		if (statut != StatutCommande.CREATED) {
			throw new InvalidStatutTransitionException(
					"Seule une commande CREATED peut être annulée (statut actuel: " + statut + ")");
		}
		this.statut = StatutCommande.CANCELLED;
	}

	private static String normalizeClientId(String clientId) {
		if (clientId == null || clientId.isBlank()) {
			throw new InvalidCommandeException("L'identifiant client est obligatoire");
		}
		return clientId.trim();
	}

	private static List<LigneCommande> validateLignes(List<LigneCommande> lignes) {
		if (lignes == null || lignes.isEmpty()) {
			throw new InvalidCommandeException("Une commande doit contenir au moins une ligne");
		}
		if (lignes.size() > MAX_LIGNES) {
			throw new InvalidCommandeException("Une commande ne peut pas dépasser " + MAX_LIGNES + " lignes");
		}
		List<LigneCommande> copy = new ArrayList<>(lignes);
		for (LigneCommande ligne : copy) {
			Objects.requireNonNull(ligne, "Une ligne de commande ne peut pas être nulle");
		}
		return copy;
	}

	public UUID getId() {
		return id;
	}

	public String getClientId() {
		return clientId;
	}

	public StatutCommande getStatut() {
		return statut;
	}

	public List<LigneCommande> getLignes() {
		return Collections.unmodifiableList(lignes);
	}

	public BigDecimal getMontantTotal() {
		return montantTotal;
	}

	public Instant getCreeeLe() {
		return creeeLe;
	}

	public Instant getConfirmeeLe() {
		return confirmeeLe;
	}

	public long getVersion() {
		return version;
	}

	public void setVersion(long version) {
		this.version = version;
	}
}
