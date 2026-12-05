package com.gestion.commande.application;

import com.gestion.commande.domain.exception.InvalidCommandeException;
import com.gestion.commande.domain.model.Commande;
import com.gestion.commande.domain.model.StatutCommande;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CreateCommandeTest {

	private FakeCommandeRepository repository;
	private CreateCommande useCase;

	@BeforeEach
	void setUp() {
		repository = new FakeCommandeRepository();
		useCase = new CreateCommande(repository);
	}

	@Test
	void execute_persisteCommandeCreated() {
		Commande commande = useCase.execute("CLI-1", List.of(
				new CreateCommande.LigneCommandeCommand("SKU", 2, new BigDecimal("10.00"))));

		assertThat(commande.getStatut()).isEqualTo(StatutCommande.CREATED);
		assertThat(commande.getMontantTotal()).isEqualByComparingTo("20.00");
		assertThat(repository.findById(commande.getId())).isPresent();
	}

	@Test
	void execute_refuseClientInvalide() {
		assertThatThrownBy(() -> useCase.execute("", List.of(
				new CreateCommande.LigneCommandeCommand("SKU", 1, BigDecimal.ONE))))
				.isInstanceOf(InvalidCommandeException.class);
		assertThat(repository.findAll()).isEmpty();
	}
}
