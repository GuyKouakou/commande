package com.gestion.commande.domain.model;

import com.gestion.commande.domain.exception.InvalidCommandeException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommandeTest {

	@Test
	void creer_calculeTotal_etStatutCreated() {
		Commande commande = Commande.creer("CLI-42", List.of(
				LigneCommande.of("SKU-ABC", 2, new BigDecimal("19.99"))));

		assertThat(commande.getClientId()).isEqualTo("CLI-42");
		assertThat(commande.getStatut()).isEqualTo(StatutCommande.CREATED);
		assertThat(commande.getMontantTotal()).isEqualByComparingTo("39.98");
		assertThat(commande.getId()).isNotNull();
		assertThat(commande.getLignes()).hasSize(1);
		assertThat(commande.getConfirmeeLe()).isNull();
	}

	@Test
	void creer_refuseClientBlank() {
		assertThatThrownBy(() -> Commande.creer("  ", List.of(LigneCommande.of("A", 1, BigDecimal.ONE))))
				.isInstanceOf(InvalidCommandeException.class);
	}

	@Test
	void creer_refuseSansLigne() {
		assertThatThrownBy(() -> Commande.creer("CLI", List.of()))
				.isInstanceOf(InvalidCommandeException.class);
	}

	@Test
	void ligne_refuseQuantiteInvalide() {
		assertThatThrownBy(() -> LigneCommande.of("A", 0, BigDecimal.ONE))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void ligne_refusePrixNegatif() {
		assertThatThrownBy(() -> LigneCommande.of("A", 1, new BigDecimal("-1")))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
