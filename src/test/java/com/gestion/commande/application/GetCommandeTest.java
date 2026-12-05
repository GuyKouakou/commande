package com.gestion.commande.application;

import com.gestion.commande.domain.exception.CommandeNotFoundException;
import com.gestion.commande.domain.model.Commande;
import com.gestion.commande.domain.model.LigneCommande;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GetCommandeTest {

	private FakeCommandeRepository repository;
	private GetCommande useCase;

	@BeforeEach
	void setUp() {
		repository = new FakeCommandeRepository();
		useCase = new GetCommande(repository);
	}

	@Test
	void execute_retourneCommande() {
		Commande existing = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		repository.save(existing);

		Commande found = useCase.execute(existing.getId());
		assertThat(found.getId()).isEqualTo(existing.getId());
	}

	@Test
	void execute_introuvable() {
		assertThatThrownBy(() -> useCase.execute(UUID.randomUUID()))
				.isInstanceOf(CommandeNotFoundException.class);
	}
}
