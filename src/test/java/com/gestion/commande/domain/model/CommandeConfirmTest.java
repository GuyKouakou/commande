package com.gestion.commande.domain.model;

import com.gestion.commande.domain.exception.InvalidStatutTransitionException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommandeConfirmTest {

	@Test
	void confirmer_depuisCreated() {
		Commande commande = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		commande.confirmer();
		assertThat(commande.getStatut()).isEqualTo(StatutCommande.CONFIRMED);
		assertThat(commande.getConfirmeeLe()).isNotNull();
	}

	@Test
	void confirmer_refuseSiDejaConfirmee() {
		Commande commande = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		commande.confirmer();
		assertThatThrownBy(commande::confirmer).isInstanceOf(InvalidStatutTransitionException.class);
	}

	@Test
	void confirmer_refuseSiAnnulee() {
		Commande commande = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		commande.annuler();
		assertThatThrownBy(commande::confirmer).isInstanceOf(InvalidStatutTransitionException.class);
	}
}
