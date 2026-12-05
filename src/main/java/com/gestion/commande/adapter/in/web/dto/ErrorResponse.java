package com.gestion.commande.adapter.in.web.dto;

import java.util.List;

public record ErrorResponse(
		String message,
		String code,
		List<String> details
) {
	public static ErrorResponse of(String message, String code) {
		return new ErrorResponse(message, code, List.of());
	}

	public static ErrorResponse of(String message, String code, List<String> details) {
		return new ErrorResponse(message, code, details);
	}
}
