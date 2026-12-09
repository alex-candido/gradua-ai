package br.com.graduaai.dto;

import java.util.List;

public record TranscriptCheck(ProgressReport progress, List<CoherenceAlert> alerts) {
}
