package br.com.graduaai.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.graduaai.model.ClassShift;
import br.com.graduaai.model.ClassSlot;
import br.com.graduaai.repository.ClassSlotRepository;
import br.com.graduaai.repository.InstitutionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// Grava o quadro de horários do class-slots.csv para as instituições que ainda não têm um.
// Roda depois da importação do catálogo, que é quem cria as instituições.
@Slf4j
@Component
@Order(20)
@RequiredArgsConstructor
public class ClassSlotSeeder implements ApplicationRunner {
	private final InstitutionRepository institutions;
	private final ClassSlotRepository slots;

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		lines().stream().map(line -> line.split(","))
				.collect(Collectors.groupingBy(cells -> cells[0]))
				.forEach((slug, rows) -> institutions.findBySlug(slug).ifPresent(institution -> {
					if (slots.existsByInstitution(institution)) {
						return;
					}
					rows.forEach(cells -> slots.save(new ClassSlot(institution, shift(cells[1]), Integer.parseInt(cells[2]),
							LocalTime.parse(cells[3]), LocalTime.parse(cells[4]))));
					log.info("Quadro de horários gravado para {} ({} horários)", slug, rows.size());
				}));
	}

	private static ClassShift shift(String letter) {
		return Arrays.stream(ClassShift.values()).filter(s -> s.getLetter().equals(letter)).findFirst()
				.orElseThrow(() -> new IllegalStateException("Turno desconhecido no class-slots.csv: " + letter));
	}

	private static List<String> lines() {
		try {
			var text = new ClassPathResource("class-slots.csv").getContentAsString(StandardCharsets.UTF_8);
			return text.lines().map(String::strip).filter(l -> !l.isEmpty() && !l.startsWith("#")).toList();
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
