package com.gestion.commande.application;

import com.gestion.commande.domain.model.Commande;
import com.gestion.commande.domain.model.LigneCommande;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ListCommandesTest {

	private FakeCommandeRepository repository;
	private ListCommandes useCase;

	@BeforeEach
	void setUp() {
		repository = new FakeCommandeRepository();
		useCase = new ListCommandes(repository);
		repository.save(Commande.creer("A", List.of(LigneCommande.of("X", 1, BigDecimal.ONE))));
		repository.save(Commande.creer("B", List.of(LigneCommande.of("Y", 1, BigDecimal.ONE))));
		repository.save(Commande.creer("A", List.of(LigneCommande.of("Z", 1, BigDecimal.ONE))));
	}

	@Test
	void execute_sansFiltre_retourneTout() {
		assertThat(useCase.execute(null)).hasSize(3);
	}

	@Test
	void execute_avecFiltreClient() {
		assertThat(useCase.execute("A")).hasSize(2);
		assertThat(useCase.execute("A")).allMatch(c -> c.getClientId().equals("A"));
	}
}
