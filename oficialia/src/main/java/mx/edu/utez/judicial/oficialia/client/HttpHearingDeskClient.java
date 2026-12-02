package mx.edu.utez.judicial.oficialia.client;

import java.util.LinkedHashMap;
import java.util.Map;
import mx.edu.utez.judicial.oficialia.exception.ServiceUnavailableException;

/**
 * Asks the Audiencias system for the desk of a new case file, as contracts/audiencias.yaml says (DFR 3.5, #123).
 * Audiencias picks one of the court's desks that hear the subject matter. Asking again for the same case file
 * gives the same desk, so the retries of the pending desks never assign two.
 */
public class HttpHearingDeskClient implements HearingDeskClient {

    private final ServiceConnection audiencias;

    public HttpHearingDeskClient(ServiceConnection audiencias) {
        this.audiencias = audiencias;
    }

    @Override
    public String assignDesk(String caseFileNumber, String matter) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("caseFileNumber", caseFileNumber);
        body.put("courtCode", courtCode(caseFileNumber));
        body.put("subjectMatter", matter);
        String desk = audiencias.post("/api/v1/desk-assignments", body, Map.of()).path("deskName").asString("");
        if (desk.isBlank()) {
            throw new ServiceUnavailableException("The Audiencias system answered without a desk");
        }
        return desk;
    }

    /** The JJ part of a case file number YYYY/NNNNN/JJ. */
    static String courtCode(String caseFileNumber) {
        return caseFileNumber.substring(caseFileNumber.lastIndexOf('/') + 1);
    }
}
