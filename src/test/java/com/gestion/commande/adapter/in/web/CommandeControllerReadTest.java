package com.gestion.commande.adapter.in.web;

import com.gestion.commande.application.CancelCommande;
import com.gestion.commande.application.ConfirmCommande;
import com.gestion.commande.application.CreateCommande;
import com.gestion.commande.application.GetCommande;
import com.gestion.commande.application.ListCommandes;
import com.gestion.commande.domain.exception.CommandeNotFoundException;
import com.gestion.commande.domain.model.Commande;
import com.gestion.commande.domain.model.LigneCommande;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CommandeController.class)
@Import(ApiExceptionHandler.class)
class CommandeControllerReadTest {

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
	void get_retourne200() throws Exception {
		Commande commande = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		when(getCommande.execute(commande.getId())).thenReturn(commande);

		mockMvc.perform(get("/api/commandes/{id}", commande.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(commande.getId().toString()));
	}

	@Test
	void get_introuvable_retourne404() throws Exception {
		UUID id = UUID.randomUUID();
		when(getCommande.execute(id)).thenThrow(new CommandeNotFoundException(id));

		mockMvc.perform(get("/api/commandes/{id}", id))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));
	}

	@Test
	void list_retourneTableau() throws Exception {
		Commande commande = Commande.creer("CLI", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		when(listCommandes.execute(isNull())).thenReturn(List.of(commande));

		mockMvc.perform(get("/api/commandes"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].clientId").value("CLI"));
	}

	@Test
	void list_filtreClient() throws Exception {
		Commande commande = Commande.creer("CLI-42", List.of(LigneCommande.of("A", 1, BigDecimal.TEN)));
		when(listCommandes.execute("CLI-42")).thenReturn(List.of(commande));

		mockMvc.perform(get("/api/commandes").param("clientId", "CLI-42"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].clientId").value("CLI-42"));
	}
}
