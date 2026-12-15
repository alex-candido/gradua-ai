package br.com.graduaai.service.support;

import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

// Escreve um calendário .ics (RFC 5545) com aulas que se repetem toda semana.
public final class IcsWriter {
	public record Event(String uid, int weekday, LocalTime startsAt, LocalTime endsAt, String summary, String location,
			String description) {
	}

	private static final DateTimeFormatter LOCAL = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
	private static final int LINE_OCTETS = 75;

	private IcsWriter() {
	}

	// Cada aula começa na primeira ocorrência do dia a partir de "from" e se repete até o fim do dia "until".
	public static String write(List<Event> events, LocalDate from, LocalDate until, ZoneId zone, LocalDateTime stamp) {
		var out = new StringBuilder();
		line(out, "BEGIN:VCALENDAR");
		line(out, "VERSION:2.0");
		line(out, "PRODID:-//Gradua Ai//Minha semana//PT");
		line(out, "CALSCALE:GREGORIAN");
		var untilUtc = until.atTime(23, 59, 59).atZone(zone).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
		for (var event : events) {
			var day = from.with(TemporalAdjusters.nextOrSame(DayOfWeek.of(event.weekday())));
			if (day.isAfter(until)) {
				continue;
			}
			line(out, "BEGIN:VEVENT");
			line(out, "UID:" + event.uid());
			line(out, "DTSTAMP:" + LOCAL.format(stamp) + "Z");
			line(out, "DTSTART;TZID=" + zone.getId() + ":" + LOCAL.format(day.atTime(event.startsAt())));
			line(out, "DTEND;TZID=" + zone.getId() + ":" + LOCAL.format(day.atTime(event.endsAt())));
			line(out, "RRULE:FREQ=WEEKLY;UNTIL=" + LOCAL.format(untilUtc) + "Z");
			line(out, "SUMMARY:" + escape(event.summary()));
			if (event.location() != null) {
				line(out, "LOCATION:" + escape(event.location()));
			}
			line(out, "DESCRIPTION:" + escape(event.description()));
			line(out, "END:VEVENT");
		}
		line(out, "END:VCALENDAR");
		return out.toString();
	}

	private static String escape(String text) {
		return text.replace("\\", "\\\\").replace(";", "\\;").replace(",", "\\,").replace("\n", "\\n");
	}

	// Linhas acima de 75 bytes continuam na seguinte, começando com espaço.
	private static void line(StringBuilder out, String text) {
		var current = new StringBuilder();
		int octets = 0;
		for (int i = 0; i < text.length(); i += Character.charCount(text.codePointAt(i))) {
			var chars = Character.toString(text.codePointAt(i));
			int size = chars.getBytes(StandardCharsets.UTF_8).length;
			if (octets + size > LINE_OCTETS) {
				out.append(current).append("\r\n ");
				current.setLength(0);
				octets = 1;
			}
			current.append(chars);
			octets += size;
		}
		out.append(current).append("\r\n");
	}
}
