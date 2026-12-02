package mx.edu.utez.judicial.peritos.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public class ExpertForm {

    public static final String REQUIRED = "Este campo es obligatorio.";
    public static final String INVALID_EMAIL = "Escriba un correo electrónico válido.";
    public static final String INVALID_OPTION = "Elija una opción de la lista.";
    public static final String INVALID_DATE = "Escriba una fecha válida.";

    public static final int MAX_NAME_LENGTH = 80;
    public static final int MAX_EMAIL_LENGTH = 150;
    public static final int MAX_PHONE_LENGTH = 20;
    public static final int MAX_LICENSE_LENGTH = 20;
    public static final int MAX_SPECIALTY_LENGTH = 150;

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private String firstName = "";
    private String lastName = "";
    private String email = "";
    private String phone = "";
    private String professionalLicense = "";
    private String specialty = "";
    private List<String> subjects = List.of();
    private String certificationStatus = "";
    private String certificationExpiry = "";

    public static ExpertForm of(Expert expert) {
        ExpertForm form = new ExpertForm();
        form.setFirstName(expert.getFirstName());
        form.setLastName(expert.getLastName());
        form.setEmail(expert.getEmail());
        form.setPhone(expert.getPhone());
        form.setProfessionalLicense(expert.getProfessionalLicense());
        form.setSpecialty(expert.getSpecialty());
        form.setSubjects(expert.getSubjects().stream().map(Subject::name).toList());
        form.setCertificationStatus(expert.getCertificationStatus() == null ? ""
            : expert.getCertificationStatus().name());
        form.setCertificationExpiry(expert.getCertificationExpiry() == null ? ""
            : expert.getCertificationExpiry().toString());
        return form;
    }

    public Map<String, String> validate() {
        Map<String, String> errors = new LinkedHashMap<>();
        required(errors, "firstName", firstName, MAX_NAME_LENGTH);
        required(errors, "lastName", lastName, MAX_NAME_LENGTH);
        required(errors, "email", email, MAX_EMAIL_LENGTH);
        if (!errors.containsKey("email") && !EMAIL.matcher(email).matches()) {
            errors.put("email", INVALID_EMAIL);
        }
        if (phone.length() > MAX_PHONE_LENGTH) {
            errors.put("phone", tooLong(MAX_PHONE_LENGTH));
        }
        required(errors, "professionalLicense", professionalLicense, MAX_LICENSE_LENGTH);
        required(errors, "specialty", specialty, MAX_SPECIALTY_LENGTH);
        if (subjects.isEmpty()) {
            errors.put("subjects", REQUIRED);
        } else if (subjects.stream().anyMatch(code -> !isSubject(code))) {
            errors.put("subjects", INVALID_OPTION);
        }
        if (!certificationStatus.isEmpty() && !isCertificationStatus(certificationStatus)) {
            errors.put("certificationStatus", INVALID_OPTION);
        }
        if (!certificationExpiry.isEmpty() && parseDate(certificationExpiry) == null) {
            errors.put("certificationExpiry", INVALID_DATE);
        }
        return errors;
    }

    public static long missingCount(Map<String, String> errors) {
        return errors.values().stream().filter(REQUIRED::equals).count();
    }

    public Expert toExpert(Long id, boolean active) {
        return new Expert(id, firstName, lastName, email, phone.isEmpty() ? null : phone, professionalLicense,
            specialty, subjects.stream().map(Subject::valueOf).toList(),
            certificationStatus.isEmpty() ? null : CertificationStatus.valueOf(certificationStatus),
            certificationExpiry.isEmpty() ? null : parseDate(certificationExpiry), active);
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = clean(firstName);
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = clean(lastName);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = clean(email).toLowerCase(Locale.ROOT);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = clean(phone);
    }

    public String getProfessionalLicense() {
        return professionalLicense;
    }

    public void setProfessionalLicense(String professionalLicense) {
        this.professionalLicense = clean(professionalLicense);
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = clean(specialty);
    }

    public List<String> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<String> subjects) {
        List<String> codes = new ArrayList<>();
        if (subjects != null) {
            for (String code : subjects) {
                String value = clean(code).toUpperCase(Locale.ROOT);
                if (!value.isEmpty() && !codes.contains(value)) {
                    codes.add(value);
                }
            }
        }
        this.subjects = List.copyOf(codes);
    }

    public String getCertificationStatus() {
        return certificationStatus;
    }

    public void setCertificationStatus(String certificationStatus) {
        this.certificationStatus = clean(certificationStatus).toUpperCase(Locale.ROOT);
    }

    public String getCertificationExpiry() {
        return certificationExpiry;
    }

    public void setCertificationExpiry(String certificationExpiry) {
        this.certificationExpiry = clean(certificationExpiry);
    }

    private static void required(Map<String, String> errors, String field, String value, int maxLength) {
        if (value.isEmpty()) {
            errors.put(field, REQUIRED);
        } else if (value.length() > maxLength) {
            errors.put(field, tooLong(maxLength));
        }
    }

    private static String tooLong(int maxLength) {
        return "Use como máximo " + maxLength + " caracteres.";
    }

    private static boolean isSubject(String code) {
        return Arrays.stream(Subject.values()).anyMatch(subject -> subject.name().equals(code));
    }

    private static boolean isCertificationStatus(String value) {
        return Arrays.stream(CertificationStatus.values()).anyMatch(status -> status.name().equals(value));
    }

    private static LocalDate parseDate(String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }
}
