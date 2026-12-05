package com.gestion.commande.adapter.in.web;

import com.gestion.commande.adapter.in.web.dto.CommandeResponse;
import com.gestion.commande.adapter.in.web.dto.CreateCommandeRequest;
import com.gestion.commande.application.CancelCommande;
import com.gestion.commande.application.ConfirmCommande;
import com.gestion.commande.application.CreateCommande;
import com.gestion.commande.application.GetCommande;
import com.gestion.commande.application.ListCommandes;
import com.gestion.commande.domain.model.Commande;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

	private static final Logger log = LoggerFactory.getLogger(CommandeController.class);

	private final CreateCommande createCommande;
	private final GetCommande getCommande;
	private final ListCommandes listCommandes;
	private final ConfirmCommande confirmCommande;
	private final CancelCommande cancelCommande;

	public CommandeController(CreateCommande createCommande, GetCommande getCommande, ListCommandes listCommandes,
			ConfirmCommande confirmCommande, CancelCommande cancelCommande) {
		this.createCommande = createCommande;
		this.getCommande = getCommande;
		this.listCommandes = listCommandes;
		this.confirmCommande = confirmCommande;
		this.cancelCommande = cancelCommande;
	}

	@PostMapping
	public ResponseEntity<CommandeResponse> create(@Valid @RequestBody CreateCommandeRequest request) {
		log.info("POST /api/commandes clientId={}", request.clientId());
		List<CreateCommande.LigneCommandeCommand> lignes = request.lignes().stream()
				.map(l -> new CreateCommande.LigneCommandeCommand(l.referenceArticle(), l.quantite(), l.prixUnitaire()))
				.toList();
		Commande created = createCommande.execute(request.clientId(), lignes);
		return ResponseEntity.status(HttpStatus.CREATED).body(CommandeMapper.toResponse(created));
	}

	@GetMapping("/{id}")
	public CommandeResponse get(@PathVariable UUID id) {
		log.info("GET /api/commandes/{}", id);
		return CommandeMapper.toResponse(getCommande.execute(id));
	}

	@GetMapping
	public List<CommandeResponse> list(@RequestParam(required = false) String clientId) {
		log.info("GET /api/commandes clientId={}", clientId);
		return listCommandes.execute(clientId).stream().map(CommandeMapper::toResponse).toList();
	}

	@PostMapping("/{id}/confirmations")
	public CommandeResponse confirm(@PathVariable UUID id) {
		log.info("POST /api/commandes/{}/confirmations", id);
		return CommandeMapper.toResponse(confirmCommande.execute(id));
	}

	@PostMapping("/{id}/annulations")
	public CommandeResponse cancel(@PathVariable UUID id) {
		log.info("POST /api/commandes/{}/annulations", id);
		return CommandeMapper.toResponse(cancelCommande.execute(id));
	}
}
