package mx.edu.utez.judicial.oficialia.client;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mx.edu.utez.judicial.oficialia.exception.ServiceUnavailableException;
import mx.edu.utez.judicial.oficialia.model.CaseFile;
import mx.edu.utez.judicial.oficialia.model.Chamber;
import tools.jackson.databind.JsonNode;

/**
 * Talks to the Tocas system as contracts/tocas.yaml says (DFR 3.7, #124): the chambers for a case file, nearest
 * first, and the delivery of the case file with an operation key, so a retry never opens two appeals.
 */
public class HttpChamberClient implements ChamberClient {

    private final ServiceConnection tocas;

    public HttpChamberClient(ServiceConnection tocas) {
        this.tocas = tocas;
    }

    @Override
    public List<Chamber> chambersFor(CaseFile caseFile) {
        JsonNode data = tocas.get("/api/v1/chambers?courtCode=" + encode(caseFile.getCourtCode())
            + "&caseFileNumber=" + encode(caseFile.getNumber())).path("data");
        if (!data.isArray()) {
            throw new ServiceUnavailableException("The Tocas system answered without the chambers");
        }
        List<Chamber> chambers = new ArrayList<>();
        for (JsonNode node : data) {
            chambers.add(new Chamber(node.path("code").asString(""), node.path("name").asString(""),
                node.path("seat").asString(""), node.path("forewarned").asBoolean(false)));
        }
        // The forewarned chamber must hear the case file again, so no other is offered even if Tocas sent more
        List<Chamber> forewarned = chambers.stream().filter(Chamber::isForewarned).toList();
        return forewarned.isEmpty() ? chambers : forewarned;
    }

    @Override
    public void deliver(CaseFile caseFile, Chamber chamber, String operationKey) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("caseFileNumber", caseFile.getNumber());
        body.put("courtCode", caseFile.getCourtCode());
        body.put("subjectMatter", caseFile.getMatter());
        body.put("chamberCode", chamber.getCode());
        tocas.post("/api/v1/appeals", body, Map.of("Idempotency-Key", operationKey));
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
