package com.gestion.commande.adapter.in.web;

import com.gestion.commande.application.CancelCommande;
import com.gestion.commande.application.ConfirmCommande;
import com.gestion.commande.application.CreateCommande;
import com.gestion.commande.application.GetCommande;
import com.gestion.commande.application.ListCommandes;
import com.gestion.commande.domain.model.Commande;
import com.gestion.commande.domain.model.LigneCommande;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CommandeController.class)
@Import(ApiExceptionHandler.class)
class CommandeControllerCreateTest {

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
	void create_retourne201() throws Exception {
		Commande commande = Commande.creer("CLI-42", List.of(LigneCommande.of("SKU-ABC", 2, new BigDecimal("19.99"))));
		when(createCommande.execute(anyString(), anyList())).thenReturn(commande);

		mockMvc.perform(post("/api/commandes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "clientId": "CLI-42",
								  "lignes": [
								    { "referenceArticle": "SKU-ABC", "quantite": 2, "prixUnitaire": 19.99 }
								  ]
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.clientId").value("CLI-42"))
				.andExpect(jsonPath("$.statut").value("CREATED"))
				.andExpect(jsonPath("$.montantTotal").value(39.98));
	}

	@Test
	void create_invalide_retourne400() throws Exception {
		mockMvc.perform(post("/api/commandes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{ "clientId": "", "lignes": [] }
								"""))
				.andExpect(status().isBadRequest());
	}
}
