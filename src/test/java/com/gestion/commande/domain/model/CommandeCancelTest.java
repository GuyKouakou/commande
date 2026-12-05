package com.gestion.commande.domain.model;

import com.gestion.commande.domain.exception.InvalidStatutTransitionException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommandeCancelTest {

	@Test
	void annuler_depuisCreated() {
		Commande commande = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		commande.annuler();
		assertThat(commande.getStatut()).isEqualTo(StatutCommande.CANCELLED);
	}

	@Test
	void annuler_refuseSiConfirmee() {
		Commande commande = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		commande.confirmer();
		assertThatThrownBy(commande::annuler).isInstanceOf(InvalidStatutTransitionException.class);
	}

	@Test
	void annuler_refuseSiDejaAnnulee() {
		Commande commande = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		commande.annuler();
		assertThatThrownBy(commande::annuler).isInstanceOf(InvalidStatutTransitionException.class);
	}
}
