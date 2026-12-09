package br.com.graduaai.service.support;

import java.time.LocalDate;

public record Semester(int year, int half) {
	public static Semester after(LocalDate today) {
		boolean firstHalf = today.getMonthValue() <= 6;

		return firstHalf
				? new Semester(today.getYear(), 2)
				: new Semester(today.getYear() + 1, 1);
	}

	public String labelOf(int term) {
		int index = half - 1 + term - 1;

		return (year + index / 2) + "." + (index % 2 + 1);
	}
}
