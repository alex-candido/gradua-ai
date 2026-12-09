package br.com.graduaai.service.support;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import br.com.graduaai.model.CurricularComponent;
import br.com.graduaai.model.Curriculum;
import br.com.graduaai.model.CurriculumComponent;

public record ComponentNames(Map<String, String> byCode) {
	public static ComponentNames of(Curriculum curriculum) {
		return new ComponentNames(curriculum.getComponents().stream()
				.map(CurriculumComponent::getComponent)
				.collect(Collectors.toMap(CurricularComponent::getCode, CurricularComponent::getName)));
	}

	public List<String> namesOf(List<String> codes) {
		return codes.stream().map(code -> byCode.getOrDefault(code, code)).toList();
	}
}
