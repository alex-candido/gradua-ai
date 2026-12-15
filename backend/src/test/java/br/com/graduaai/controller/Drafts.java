package br.com.graduaai.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.jayway.jsonpath.JsonPath;

import jakarta.servlet.http.Cookie;

// Monta um plano pelas rotas do rascunho, como o passo a passo faz.
record Drafts(MockMvc mvc) {
	static final String COURSE = "ufc-pici-ciencia-de-dados";

	ResultActions create(String curriculum, Cookie... cookies) throws Exception {
		return mvc.perform(with(post("/api/v1/public/drafts"), cookies).contentType(MediaType.APPLICATION_JSON)
				.content("{\"course\":\"%s\",\"curriculum\":\"%s\"}".formatted(COURSE, curriculum)));
	}

	ResultActions patch(UUID id, String json, Cookie... cookies) throws Exception {
		return mvc.perform(with(MockMvcRequestBuilders.patch("/api/v1/public/drafts/" + id), cookies)
				.contentType(MediaType.APPLICATION_JSON).content(json));
	}

	ResultActions save(UUID id, boolean replace, Cookie... cookies) throws Exception {
		return mvc.perform(with(post("/api/v1/me/drafts/" + id + "/save" + (replace ? "?replace=true" : "")), cookies));
	}

	private static MockHttpServletRequestBuilder with(MockHttpServletRequestBuilder request, Cookie... cookies) {
		request.with(csrf());
		return cookies.length == 0 ? request : request.cookie(cookies);
	}

	static UUID id(ResultActions result) throws Exception {
		return UUID.fromString(JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.id"));
	}

	static String answers(String entry, String done, String hours) {
		return "{\"entry\":\"%s\",\"history\":{\"done\":[%s],\"activityHours\":%s},\"preferences\":{\"maxHours\":256}}"
				.formatted(entry, done, hours);
	}

	// Cria logado, responde os passos e salva na conta.
	UUID saved(Cookie session, String entry, String done, String hours) throws Exception {
		var id = id(create("2024.1", session).andExpect(status().isCreated()));
		patch(id, answers(entry, done, hours), session).andExpect(status().isOk());
		save(id, false, session).andExpect(status().isOk());
		return id;
	}
}
