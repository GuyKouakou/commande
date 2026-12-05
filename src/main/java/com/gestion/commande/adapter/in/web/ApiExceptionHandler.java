package com.gestion.commande.adapter.in.web;

import com.gestion.commande.adapter.in.web.dto.ErrorResponse;
import com.gestion.commande.domain.exception.CommandeNotFoundException;
import com.gestion.commande.domain.exception.InvalidCommandeException;
import com.gestion.commande.domain.exception.InvalidStatutTransitionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(InvalidCommandeException.class)
	public ResponseEntity<ErrorResponse> handleInvalidCommande(InvalidCommandeException ex) {
		return ResponseEntity.badRequest().body(ErrorResponse.of(ex.getMessage(), "VALIDATION"));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
		return ResponseEntity.badRequest().body(ErrorResponse.of(ex.getMessage(), "VALIDATION"));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleBeanValidation(MethodArgumentNotValidException ex) {
		List<String> details = ex.getBindingResult().getFieldErrors().stream()
				.map(err -> err.getField() + ": " + err.getDefaultMessage())
				.toList();
		return ResponseEntity.badRequest()
				.body(ErrorResponse.of("Données invalides", "VALIDATION", details));
	}

	@ExceptionHandler(CommandeNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(CommandeNotFoundException ex) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse.of(ex.getMessage(), "NOT_FOUND"));
	}

	@ExceptionHandler(InvalidStatutTransitionException.class)
	public ResponseEntity<ErrorResponse> handleConflict(InvalidStatutTransitionException ex) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of(ex.getMessage(), "CONFLICT"));
	}
}
