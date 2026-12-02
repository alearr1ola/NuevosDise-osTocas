package mx.edu.utez.judicial.peritos.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mx.edu.utez.judicial.peritos.dao.SpecialtyCatalog;
import mx.edu.utez.judicial.peritos.exception.NotFoundException;
import mx.edu.utez.judicial.peritos.model.CertificationStatus;
import mx.edu.utez.judicial.peritos.model.ExpertForm;
import mx.edu.utez.judicial.peritos.model.Subject;
import mx.edu.utez.judicial.peritos.service.ExpertDocumentService;
import mx.edu.utez.judicial.peritos.service.ExpertService;

@WebServlet({"/experts/new", "/experts/edit"})
@MultipartConfig(maxFileSize = 11L * 1024 * 1024, maxRequestSize = 60L * 1024 * 1024)
public class ExpertFormServlet extends HttpServlet {

    public static final String FLASH_REGISTERED = "expertRegistered";
    public static final String FLASH_UPDATED = "expertUpdated";

    private static final String VIEW = "/WEB-INF/views/experts/form.jsp";
    private static final String LIST = "/experts";

    private record Upload(String fileName, byte[] data) {
    }

    private final ExpertService expertService = new ExpertService();
    private final ExpertDocumentService documentService = new ExpertDocumentService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = editedId(request);
        ExpertForm form = new ExpertForm();
        if (id != null) {
            try {
                form = ExpertForm.of(expertService.get(id));
            } catch (NotFoundException e) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
                return;
            }
        } else {
            form.setCertificationStatus(CertificationStatus.VALID.name());
        }
        show(request, response, id, form, Map.of());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = editedId(request);
        ExpertForm form = new ExpertForm();
        form.setFirstName(request.getParameter("firstName"));
        form.setLastName(request.getParameter("lastName"));
        form.setEmail(request.getParameter("email"));
        form.setPhone(request.getParameter("phone"));
        form.setProfessionalLicense(request.getParameter("professionalLicense"));
        form.setSpecialty(request.getParameter("specialty"));
        String[] subjects = request.getParameterValues("subjects");
        form.setSubjects(subjects == null ? List.of() : Arrays.asList(subjects));
        form.setCertificationStatus(request.getParameter("certificationStatus"));
        form.setCertificationExpiry(request.getParameter("certificationExpiry"));

        List<Upload> uploads = readUploads(request);
        Map<String, String> errors = new LinkedHashMap<>();
        try {
            errors.putAll(expertService.validate(form, id));
        } catch (NotFoundException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
            return;
        }
        for (Upload upload : uploads) {
            String problem = documentService.problemWith(upload.fileName(), upload.data());
            if (problem != null) {
                errors.putIfAbsent("documents", upload.fileName() + ": " + problem);
            }
        }
        if (!errors.isEmpty()) {
            show(request, response, id, form, errors);
            return;
        }

        ExpertService.Saving saving;
        try {
            saving = id == null ? expertService.register(form) : expertService.update(id, form);
        } catch (NotFoundException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
            return;
        }
        if (!saving.isSaved()) {
            show(request, response, id, form, saving.errors());
            return;
        }
        for (Upload upload : uploads) {
            try (InputStream content = new ByteArrayInputStream(upload.data())) {
                documentService.upload(saving.expert().getId(), upload.fileName(), content);
            }
        }
        request.getSession().setAttribute(id == null ? FLASH_REGISTERED : FLASH_UPDATED,
            saving.expert().getFullName());
        response.sendRedirect(request.getContextPath() + LIST);
    }

    private static List<Upload> readUploads(HttpServletRequest request) throws IOException, ServletException {
        List<Upload> uploads = new ArrayList<>();
        for (Part part : request.getParts()) {
            if ("documents".equals(part.getName()) && part.getSize() > 0) {
                try (InputStream content = part.getInputStream()) {
                    uploads.add(new Upload(part.getSubmittedFileName(),
                        content.readNBytes((int) ExpertDocumentService.MAX_BYTES + 1)));
                }
            }
        }
        return uploads;
    }

    private static Long editedId(HttpServletRequest request) {
        if (!request.getServletPath().endsWith("/edit")) {
            return null;
        }
        try {
            return Long.valueOf(request.getParameter("id"));
        } catch (NumberFormatException e) {
            return -1L;
        }
    }

    private static void show(HttpServletRequest request, HttpServletResponse response, Long id, ExpertForm form,
                             Map<String, String> errors) throws ServletException, IOException {
        request.setAttribute("expertId", id);
        request.setAttribute("form", form);
        request.setAttribute("errors", errors);
        request.setAttribute("missingCount", ExpertForm.missingCount(errors));
        request.setAttribute("subjectOptions", Subject.values());
        request.setAttribute("certificationOptions", CertificationStatus.values());
        request.setAttribute("specialtyBranches", SpecialtyCatalog.getInstance().findAll());
        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
