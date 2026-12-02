package mx.edu.utez.judicial.peritos.model;

import java.util.List;

public class ExpertSummary {

    private final int total;
    private final int active;
    private final int inactive;
    private final int certificationInReview;

    public ExpertSummary(int total, int active, int inactive, int certificationInReview) {
        this.total = total;
        this.active = active;
        this.inactive = inactive;
        this.certificationInReview = certificationInReview;
    }

    public static ExpertSummary of(List<Expert> experts) {
        int active = (int) experts.stream().filter(Expert::isActive).count();
        int inReview = (int) experts.stream()
            .filter(expert -> expert.getCertificationStatus() == CertificationStatus.IN_REVIEW)
            .count();
        return new ExpertSummary(experts.size(), active, experts.size() - active, inReview);
    }

    public int getTotal() {
        return total;
    }

    public int getActive() {
        return active;
    }

    public int getInactive() {
        return inactive;
    }

    public int getCertificationInReview() {
        return certificationInReview;
    }
}
