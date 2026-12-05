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

class CancelCommandeTest {

	private FakeCommandeRepository repository;
	private CancelCommande useCase;

	@BeforeEach
	void setUp() {
		repository = new FakeCommandeRepository();
		useCase = new CancelCommande(repository);
	}

	@Test
	void execute_annule() {
		Commande existing = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		repository.save(existing);

		Commande cancelled = useCase.execute(existing.getId());
		assertThat(cancelled.getStatut()).isEqualTo(StatutCommande.CANCELLED);
	}

	@Test
	void execute_refuseSiConfirmee() {
		Commande existing = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		existing.confirmer();
		repository.save(existing);

		assertThatThrownBy(() -> useCase.execute(existing.getId()))
				.isInstanceOf(InvalidStatutTransitionException.class);
	}
}
