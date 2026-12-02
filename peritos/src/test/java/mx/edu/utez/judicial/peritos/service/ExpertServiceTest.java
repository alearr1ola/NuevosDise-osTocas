package mx.edu.utez.judicial.peritos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import mx.edu.utez.judicial.peritos.dao.InMemoryExpertDao;
import mx.edu.utez.judicial.peritos.dao.SpecialtyCatalog;
import mx.edu.utez.judicial.peritos.model.Expert;
import mx.edu.utez.judicial.peritos.model.ExpertForm;
import org.junit.jupiter.api.Test;

class ExpertServiceTest {

    private final InMemoryExpertDao dao = new InMemoryExpertDao();
    private final ExpertService service = new ExpertService(dao, SpecialtyCatalog.getInstance());

    @Test
    void registersTheExpertAsActive() {
        ExpertService.Saving saving = service.register(form("ana@peritos.mx", "1234567"));

        assertTrue(saving.isSaved());
        Expert saved = dao.findById(saving.expert().getId()).orElseThrow();
        assertTrue(saved.isActive());
        assertEquals("Arquitectura", saved.getSpecialty());
    }

    @Test
    void doesNotSaveAnIncompleteForm() {
        ExpertService.Saving saving = service.register(new ExpertForm());

        assertFalse(saving.isSaved());
        assertEquals(6, ExpertForm.missingCount(saving.errors()));
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void rejectsASpecialtyOutsideTheCatalog() {
        ExpertForm form = form("ana@peritos.mx", "1234567");
        form.setSpecialty("Astrologia");

        assertEquals(Map.of("specialty", ExpertService.UNKNOWN_SPECIALTY), service.register(form).errors());
    }

    @Test
    void rejectsARepeatedEmailOrLicense() {
        service.register(form("ana@peritos.mx", "1234567"));

        assertEquals(Map.of("email", ExpertService.EMAIL_TAKEN),
            service.register(form("ANA@peritos.mx", "7654321")).errors());
        assertEquals(Map.of("professionalLicense", ExpertService.LICENSE_TAKEN),
            service.register(form("luis@peritos.mx", "1234567")).errors());
        assertEquals(1, dao.findAll().size());
    }

    static ExpertForm form(String email, String license) {
        ExpertForm form = new ExpertForm();
        form.setFirstName("Ana");
        form.setLastName("Lopez Ruiz");
        form.setEmail(email);
        form.setProfessionalLicense(license);
        form.setSpecialty("Arquitectura");
        form.setSubjects(List.of("CIV"));
        return form;
    }
}
