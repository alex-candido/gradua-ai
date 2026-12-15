package br.com.graduaai.service.support;

import java.time.LocalDate;

public record Semester(int year, int half) implements Comparable<Semester> {
	public static Semester after(LocalDate today) {
		boolean firstHalf = today.getMonthValue() <= 6;

		return firstHalf
				? new Semester(today.getYear(), 2)
				: new Semester(today.getYear() + 1, 1);
	}

	public static Semester parse(String code) {
		var parts = code.split("\\.");
		return new Semester(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
	}

	public String labelOf(int term) {
		return plus(term - 1).code();
	}

	public Semester plus(int terms) {
		int index = year * 2 + half - 1 + terms;

		return new Semester(Math.floorDiv(index, 2), Math.floorMod(index, 2) + 1);
	}

	public String code() {
		return year + "." + half;
	}

	public boolean isAfter(Semester other) {
		return compareTo(other) > 0;
	}

	@Override
	public int compareTo(Semester other) {
		return year != other.year ? Integer.compare(year, other.year) : Integer.compare(half, other.half);
	}
}
