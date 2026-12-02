package mx.edu.utez.judicial.oficialia.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import mx.edu.utez.judicial.common.api.ApiJson;
import mx.edu.utez.judicial.oficialia.exception.ServiceUnavailableException;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

class HttpHearingDeskClientTest {

    @Test
    void asksForTheDeskOfTheCourtThatHearsTheSubjectMatterWithTheKey() throws Exception {
        try (FakeService audiencias = new FakeService().answering(201,
                "{\"caseFileNumber\":\"2026/00431/12\",\"deskCode\":\"CUA-M2\",\"deskName\":\"Mesa 2\"}")) {
            HttpHearingDeskClient client =
                new HttpHearingDeskClient(new ServiceConnection("Audiencias", audiencias.url() + "/", "clave-1"));

            assertEquals("Mesa 2", client.assignDesk("2026/00431/12", "Familiar"));

            FakeService.Received request = audiencias.last();
            assertEquals("POST", request.method());
            assertEquals("/api/v1/desk-assignments", request.pathAndQuery());
            assertEquals("clave-1", request.header("X-Api-Key"));
            JsonNode body = ApiJson.MAPPER.readTree(request.body());
            assertEquals("2026/00431/12", body.path("caseFileNumber").asString());
            assertEquals("12", body.path("courtCode").asString());
            assertEquals("Familiar", body.path("subjectMatter").asString());
        }
    }

    @Test
    void takesTheDeskTheCaseFileAlreadyHadOnARetry() throws Exception {
        try (FakeService audiencias = new FakeService().answering(200, "{\"deskName\":\"Mesa 2\"}")) {
            HttpHearingDeskClient client =
                new HttpHearingDeskClient(new ServiceConnection("Audiencias", audiencias.url(), "clave-1"));

            assertEquals("Mesa 2", client.assignDesk("2026/00431/12", "Familiar"));
        }
    }

    @Test
    void leavesTheDeskPendingWhenAudienciasRefusesOrFails() throws Exception {
        for (int status : new int[] {401, 422, 500, 503}) {
            try (FakeService audiencias = new FakeService().answering(status,
                    "{\"error\":{\"code\":\"NO_DESK_FOR_SUBJECT_MATTER\",\"message\":\"x\",\"details\":[]}}")) {
                HttpHearingDeskClient client =
                    new HttpHearingDeskClient(new ServiceConnection("Audiencias", audiencias.url(), "clave-1"));

                ServiceUnavailableException e = assertThrows(ServiceUnavailableException.class,
                    () -> client.assignDesk("2026/00431/12", "Familiar"));
                assertTrue(e.getMessage().contains(String.valueOf(status)), e.getMessage());
            }
        }
    }

    @Test
    void leavesTheDeskPendingWhenTheAnswerHasNoDeskOrIsNotJson() throws Exception {
        for (String body : new String[] {"{}", "<html>proxy</html>"}) {
            try (FakeService audiencias = new FakeService().answering(200, body)) {
                HttpHearingDeskClient client =
                    new HttpHearingDeskClient(new ServiceConnection("Audiencias", audiencias.url(), null));

                assertThrows(ServiceUnavailableException.class, () -> client.assignDesk("2026/00431/12", "Civil"));
                assertNull(audiencias.last().header("X-Api-Key"));
            }
        }
    }

    @Test
    void leavesTheDeskPendingWhenAudienciasIsDownOrTooSlow() throws Exception {
        String url;
        try (FakeService audiencias = new FakeService()) {
            url = audiencias.url();
        }
        HttpHearingDeskClient down = new HttpHearingDeskClient(new ServiceConnection("Audiencias", url, "k"));
        assertThrows(ServiceUnavailableException.class, () -> down.assignDesk("2026/00431/12", "Civil"));

        try (FakeService audiencias = new FakeService().slowerThan(ServiceConnection.TIMEOUT.toMillis() + 1_000)) {
            HttpHearingDeskClient slow =
                new HttpHearingDeskClient(new ServiceConnection("Audiencias", audiencias.url(), "k"));
            assertThrows(ServiceUnavailableException.class, () -> slow.assignDesk("2026/00431/12", "Civil"));
        }
    }

    @Test
    void usesTheRealClientOnlyWhenTheUrlIsSet() {
        assertInstanceOf(SampleHearingDeskClient.class, HearingDeskClients.fromEnvironment(name -> null));
        assertInstanceOf(SampleHearingDeskClient.class,
            HearingDeskClients.fromEnvironment(Map.of("OFICIALIA_AUDIENCIAS_URL", " ")::get));
        assertInstanceOf(HttpHearingDeskClient.class, HearingDeskClients.fromEnvironment(Map.of(
            "OFICIALIA_AUDIENCIAS_URL", "https://audiencias.example", "OFICIALIA_AUDIENCIAS_API_KEY", "k")::get));
    }
}
