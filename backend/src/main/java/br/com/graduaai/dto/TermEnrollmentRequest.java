package br.com.graduaai.dto;

import java.util.List;

// As cadeiras em que a aluna se matriculou, ou skip = true para "Não vou cursar este semestre".
public record TermEnrollmentRequest(List<String> codes, Boolean skip) {
	public boolean skipped() {
		return Boolean.TRUE.equals(skip);
	}

	public List<String> codesOrEmpty() {
		return codes == null ? List.of() : codes;
	}
}
