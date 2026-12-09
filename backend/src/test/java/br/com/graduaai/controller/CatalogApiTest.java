package br.com.graduaai.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

import br.com.graduaai.TestcontainersConfiguration;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class CatalogApiTest {
	private static final String COURSE = "/api/v1/courses/ufc-pici-ciencia-de-dados";

	@LocalServerPort
	int port;

	private HttpResponse<String> get(String path) throws Exception {
		var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build();
		return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
	}

	@Test
	void shouldListAndShowInstitutions() throws Exception {
		assertThat(get("/api/v1/institutions?q=ufc").body()).contains("\"acronym\":\"UFC\"");
		assertThat(get("/api/v1/institutions/ufc").statusCode()).isEqualTo(200);
	}

	@Test
	void shouldAnswerNotFoundAsProblemDetail() throws Exception {
		var response = get("/api/v1/institutions/nao-existe");
		assertThat(response.statusCode()).isEqualTo(404);
		assertThat(response.body()).contains("\"code\":\"institution.not-found\"");
		assertThat(get("/api/v1/courses/nao-existe").body()).contains("\"code\":\"course.not-found\"");
	}

	@Test
	void shouldFindCoursesIgnoringAccents() throws Exception {
		assertThat(get("/api/v1/courses?q=ciencia").body()).contains("ufc-pici-ciencia-de-dados");
	}

	@Test
	void shouldShowTheCurrentCurriculumOrTheOneAsked() throws Exception {
		assertThat(get(COURSE).body()).contains("\"code\":\"2024.1\"");
		assertThat(get(COURSE + "?curriculum=2024.1").statusCode()).isEqualTo(200);
		assertThat(get(COURSE + "?curriculum=1900.1").statusCode()).isEqualTo(404);
	}

	@Test
	void shouldCheckAndPlan() throws Exception {
		assertThat(get(COURSE + "/check?done=CK0001").statusCode()).isEqualTo(200);
		assertThat(get(COURSE + "/plan?done=CK0001&hours=320").statusCode()).isEqualTo(200);
	}
}
