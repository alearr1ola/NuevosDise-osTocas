package mx.edu.utez.judicial.peritos.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ExpertFormTest {

    @Test
    void anEmptyFormMissesTheSixRequiredFields() {
        Map<String, String> errors = new ExpertForm().validate();

        assertEquals(List.of("firstName", "lastName", "email", "professionalLicense", "specialty", "subjects"),
            List.copyOf(errors.keySet()));
        assertEquals(6, ExpertForm.missingCount(errors));
    }

    @Test
    void aCompleteFormHasNoErrors() {
        assertTrue(validForm().validate().isEmpty());
    }

    @Test
    void cleansTheTypedValues() {
        ExpertForm form = validForm();
        form.setFirstName("  Ana   Maria ");
        form.setEmail(" ANA@Peritos.MX ");
        form.setSubjects(List.of("civ", " fam ", "CIV", ""));

        assertEquals("Ana Maria", form.getFirstName());
        assertEquals("ana@peritos.mx", form.getEmail());
        assertEquals(List.of("CIV", "FAM"), form.getSubjects());
    }

    @Test
    void rejectsAnInvalidEmail() {
        ExpertForm form = validForm();
        form.setEmail("ana.peritos.mx");

        assertEquals(Map.of("email", ExpertForm.INVALID_EMAIL), form.validate());
    }

    @Test
    void rejectsUnknownOptionsAndDates() {
        ExpertForm form = validForm();
        form.setSubjects(List.of("CIV", "LAB"));
        form.setCertificationStatus("PENDING");
        form.setCertificationExpiry("31/02/2027");

        assertEquals(Map.of("subjects", ExpertForm.INVALID_OPTION,
            "certificationStatus", ExpertForm.INVALID_OPTION,
            "certificationExpiry", ExpertForm.INVALID_DATE), form.validate());
    }

    @Test
    void rejectsValuesLongerThanTheColumns() {
        ExpertForm form = validForm();
        form.setProfessionalLicense("1".repeat(ExpertForm.MAX_LICENSE_LENGTH + 1));

        assertEquals(1, form.validate().size());
        assertEquals(0, ExpertForm.missingCount(form.validate()));
    }

    @Test
    void buildsTheExpertWithOptionalFieldsEmpty() {
        ExpertForm form = validForm();
        form.setCertificationStatus("");
        form.setCertificationExpiry("");

        Expert expert = form.toExpert(null, true);
        assertNull(expert.getPhone());
        assertNull(expert.getCertificationStatus());
        assertNull(expert.getCertificationExpiry());
        assertEquals(List.of(Subject.CIV, Subject.FAM), expert.getSubjects());
    }

    @Test
    void startsWithTheValuesOfAnExpert() {
        Expert expert = validForm().toExpert(7L, true);

        ExpertForm form = ExpertForm.of(expert);
        assertEquals("VALID", form.getCertificationStatus());
        assertEquals("2027-01-31", form.getCertificationExpiry());
        assertEquals(List.of("CIV", "FAM"), form.getSubjects());
    }

    private static ExpertForm validForm() {
        ExpertForm form = new ExpertForm();
        form.setFirstName("Ana");
        form.setLastName("Lopez Ruiz");
        form.setEmail("ana@peritos.mx");
        form.setProfessionalLicense("1234567");
        form.setSpecialty("Contabilidad");
        form.setSubjects(List.of("CIV", "FAM"));
        form.setCertificationStatus("VALID");
        form.setCertificationExpiry(LocalDate.of(2027, 1, 31).toString());
        return form;
    }
}
