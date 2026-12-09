package br.com.graduaai.dto;

import br.com.graduaai.model.Curriculum;

public record CurriculumRef(String code, String slug, boolean current) {
	public static CurriculumRef of(Curriculum c) {
		return new CurriculumRef(c.getCode(), c.getPublicSlug(), c.isCurrent());
	}
}
