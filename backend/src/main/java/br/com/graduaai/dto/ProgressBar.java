package br.com.graduaai.dto;

public record ProgressBar(String label, int doneHours, int requiredHours) {
	public int countedHours() {
		return Math.min(doneHours, requiredHours);
	}
}
