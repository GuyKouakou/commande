package com.gestion.commande.adapter.in.web;

import com.gestion.commande.application.CancelCommande;
import com.gestion.commande.application.ConfirmCommande;
import com.gestion.commande.application.CreateCommande;
import com.gestion.commande.application.GetCommande;
import com.gestion.commande.application.ListCommandes;
import com.gestion.commande.domain.exception.InvalidStatutTransitionException;
import com.gestion.commande.domain.model.Commande;
import com.gestion.commande.domain.model.LigneCommande;
import com.gestion.commande.domain.model.StatutCommande;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CommandeController.class)
@Import(ApiExceptionHandler.class)
class CommandeControllerConfirmTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CreateCommande createCommande;
	@MockitoBean
	private GetCommande getCommande;
	@MockitoBean
	private ListCommandes listCommandes;
	@MockitoBean
	private ConfirmCommande confirmCommande;
	@MockitoBean
	private CancelCommande cancelCommande;

	@Test
	void confirm_retourne200() throws Exception {
		Commande commande = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		commande.confirmer();
		when(confirmCommande.execute(commande.getId())).thenReturn(commande);

		mockMvc.perform(post("/api/commandes/{id}/confirmations", commande.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.statut").value(StatutCommande.CONFIRMED.name()));
	}

	@Test
	void confirm_conflit_retourne409() throws Exception {
		UUID id = UUID.randomUUID();
		when(confirmCommande.execute(id)).thenThrow(new InvalidStatutTransitionException("interdit"));

		mockMvc.perform(post("/api/commandes/{id}/confirmations", id))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("CONFLICT"));
	}
}
