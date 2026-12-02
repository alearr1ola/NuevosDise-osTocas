package mx.edu.utez.judicial.oficialia.model;

import mx.edu.utez.judicial.oficialia.util.CatalogNames;

/**
 * What the list of demand requests is filtered by (DFR 3.2): the folio, the plaintiff and the defendant by
 * name, RFC or CURP, the subject matter and the status. Every filter left empty lets every request through, and the text is compared without
 * caring about upper case or accents.
 */
public class DemandRequestFilter {

    private String folio = "";
    private String plaintiff = "";
    private String defendant = "";
    private String matter = "";
    private RequestStatus status;

    /** Whether the request passes every filter that was filled in. */
    public boolean matches(DemandRequest request) {
        return contains(request.getFolio(), folio)
            && partyMatches(request.getPlaintiff(), plaintiff)
            && partyMatches(request.getDefendant(), defendant)
            && (matter.isEmpty() || CatalogNames.sameName(request.getMatter(), matter))
            && (status == null || request.getStatus() == status);
    }

    /** Whether any filter was filled in, to tell an empty court from a search without results. */
    public boolean isFiltered() {
        return !folio.isEmpty() || !plaintiff.isEmpty() || !defendant.isEmpty() || !matter.isEmpty()
            || status != null;
    }

    private static boolean partyMatches(Party party, String text) {
        if (text.isEmpty()) {
            return true;
        }
        return party.isIdentified() && (contains(party.getName(), text) || contains(party.getPersonId(), text));
    }

    private static boolean contains(String value, String text) {
        return text.isEmpty() || CatalogNames.key(value).contains(CatalogNames.key(text));
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = clean(folio);
    }

    public String getPlaintiff() {
        return plaintiff;
    }

    public void setPlaintiff(String plaintiff) {
        this.plaintiff = clean(plaintiff);
    }

    public String getDefendant() {
        return defendant;
    }

    public void setDefendant(String defendant) {
        this.defendant = clean(defendant);
    }

    public String getMatter() {
        return matter;
    }

    public void setMatter(String matter) {
        this.matter = clean(matter);
    }

    public RequestStatus getStatus() {
        return status;
    }

    /** The status by its name; an empty or unknown one lets every status through. */
    public void setStatus(String status) {
        this.status = null;
        for (RequestStatus value : RequestStatus.values()) {
            if (value.name().equals(clean(status))) {
                this.status = value;
            }
        }
    }

    /** The name of the chosen status, or empty, for the select of the page. */
    public String getStatusName() {
        return status == null ? "" : status.name();
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }
}
