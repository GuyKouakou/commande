package com.gestion.commande.application;

import com.gestion.commande.domain.exception.InvalidStatutTransitionException;
import com.gestion.commande.domain.model.Commande;
import com.gestion.commande.domain.model.LigneCommande;
import com.gestion.commande.domain.model.StatutCommande;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConfirmCommandeTest {

	private FakeCommandeRepository repository;
	private ConfirmCommande useCase;

	@BeforeEach
	void setUp() {
		repository = new FakeCommandeRepository();
		useCase = new ConfirmCommande(repository);
	}

	@Test
	void execute_confirme() {
		Commande existing = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		repository.save(existing);

		Commande confirmed = useCase.execute(existing.getId());
		assertThat(confirmed.getStatut()).isEqualTo(StatutCommande.CONFIRMED);
		assertThat(confirmed.getConfirmeeLe()).isNotNull();
	}

	@Test
	void execute_refuseSiDejaConfirmee() {
		Commande existing = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		existing.confirmer();
		repository.save(existing);

		assertThatThrownBy(() -> useCase.execute(existing.getId()))
				.isInstanceOf(InvalidStatutTransitionException.class);
	}
}
