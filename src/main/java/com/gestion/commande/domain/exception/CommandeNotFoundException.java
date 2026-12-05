package com.gestion.commande.domain.exception;

import java.util.UUID;

public class CommandeNotFoundException extends RuntimeException {

	public CommandeNotFoundException(UUID id) {
		super("Commande introuvable: " + id);
	}
}
