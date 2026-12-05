package com.gestion.commande.domain.exception;

public class InvalidStatutTransitionException extends RuntimeException {

	public InvalidStatutTransitionException(String message) {
		super(message);
	}
}
