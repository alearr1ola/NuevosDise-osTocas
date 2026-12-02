<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="editing" value="${not empty expertId}" />
<c:set var="pageTitle" value="${editing ? 'Editar perito' : 'Registrar perito'}" />
<c:set var="crumbParent" value="Peritos" />
<c:set var="crumbParentUrl" value="/experts" />
<c:set var="activeNav" value="experts" />
<c:set var="pageScript" value="expert-form.js" />
<%@ include file="/WEB-INF/views/layout/head.jspf" %>
<%@ include file="/WEB-INF/views/layout/app-start.jspf" %>

<header class="page-head is-form">
  <div class="page-head-main">
    <a class="back-link" href="${ctx}/experts"><i class="bi bi-arrow-left"></i> Volver a Peritos</a>
    <h1 class="page-title"><c:out value="${pageTitle}" /></h1>
    <p class="page-subtitle">
      <c:choose>
        <c:when test="${missingCount > 0}">
          Revise los campos marcados en rojo: faltan ${missingCount}${missingCount == 1 ? ' dato obligatorio' : ' datos obligatorios'}.
        </c:when>
        <c:when test="${not empty errors}">Revise los campos marcados en rojo.</c:when>
        <c:otherwise>Llene los datos del perito. Los campos marcados con * son obligatorios.</c:otherwise>
      </c:choose>
    </p>
  </div>
  <div class="page-head-side">
    <a class="btn btn-secondary" href="${ctx}/experts">Cancelar</a>
    <button type="submit" form="expertForm" class="btn btn-primary">Guardar perito</button>
  </div>
</header>

<form id="expertForm" method="post" enctype="multipart/form-data" novalidate
      action="${ctx}${editing ? '/experts/edit?id='.concat(expertId) : '/experts/new'}">
  <section class="section-card">
    <div class="section-card-body">
      <h2 class="section-card-title">Datos generales</h2>
      <div class="row g-3">
        <div class="col-lg-4">
          <label for="firstName" class="form-label ${not empty errors.firstName ? 'is-invalid' : ''}">Nombre(s) *</label>
          <input id="firstName" name="firstName" class="form-control ${not empty errors.firstName ? 'is-invalid' : ''}"
                 value="<c:out value='${form.firstName}' />" placeholder="Ej. Ana" maxlength="80">
          <div class="invalid-feedback"><c:out value="${errors.firstName}" /></div>
        </div>
        <div class="col-lg-4">
          <label for="lastName" class="form-label ${not empty errors.lastName ? 'is-invalid' : ''}">Apellidos *</label>
          <input id="lastName" name="lastName" class="form-control ${not empty errors.lastName ? 'is-invalid' : ''}"
                 value="<c:out value='${form.lastName}' />" placeholder="Ej. López Ruiz" maxlength="80">
          <div class="invalid-feedback"><c:out value="${errors.lastName}" /></div>
        </div>
        <div class="col-lg-4">
          <label for="email" class="form-label ${not empty errors.email ? 'is-invalid' : ''}">Correo electrónico *</label>
          <input id="email" name="email" type="email" class="form-control ${not empty errors.email ? 'is-invalid' : ''}"
                 value="<c:out value='${form.email}' />" placeholder="correo@ejemplo.com" maxlength="150">
          <div class="invalid-feedback"><c:out value="${errors.email}" /></div>
        </div>
        <div class="col-lg-4">
          <label for="phone" class="form-label ${not empty errors.phone ? 'is-invalid' : ''}">Teléfono</label>
          <input id="phone" name="phone" type="tel" class="form-control ${not empty errors.phone ? 'is-invalid' : ''}"
                 value="<c:out value='${form.phone}' />" placeholder="777 000 0000" maxlength="20">
          <div class="invalid-feedback"><c:out value="${errors.phone}" /></div>
        </div>
        <div class="col-lg-4">
          <label for="professionalLicense" class="form-label ${not empty errors.professionalLicense ? 'is-invalid' : ''}">Cédula profesional *</label>
          <input id="professionalLicense" name="professionalLicense"
                 class="form-control ${not empty errors.professionalLicense ? 'is-invalid' : ''}"
                 value="<c:out value='${form.professionalLicense}' />" placeholder="Número de cédula" maxlength="20">
          <div class="invalid-feedback"><c:out value="${errors.professionalLicense}" /></div>
        </div>
        <div class="col-lg-4">
          <label for="specialty" class="form-label ${not empty errors.specialty ? 'is-invalid' : ''}">Especialidad *</label>
          <select id="specialty" name="specialty" class="form-select ${not empty errors.specialty ? 'is-invalid' : ''}">
            <option value="" ${empty form.specialty ? 'selected' : ''}>Ej. Contabilidad</option>
            <c:forEach var="branch" items="${specialtyBranches}">
              <optgroup label="<c:out value='${branch.name}' />">
                <c:forEach var="specialty" items="${branch.specialties}">
                  <option value="<c:out value='${specialty}' />" ${specialty == form.specialty ? 'selected' : ''}><c:out value="${specialty}" /></option>
                </c:forEach>
              </optgroup>
            </c:forEach>
          </select>
          <div class="invalid-feedback"><c:out value="${errors.specialty}" /></div>
        </div>
      </div>

      <h2 class="section-card-title mt-4">Materias y certificación</h2>
      <div class="row g-3">
        <div class="col-lg-4">
          <span id="subjectsLabel" class="form-label d-block ${not empty errors.subjects ? 'is-invalid' : ''}">Materias que atiende *</span>
          <div class="dropdown subject-picker">
            <button id="subjectsButton" type="button" aria-labelledby="subjectsLabel"
                    class="form-select text-start ${not empty errors.subjects ? 'is-invalid' : ''}"
                    data-bs-toggle="dropdown" data-bs-auto-close="outside" aria-expanded="false"
                    data-placeholder="Selecciona una o varias">Selecciona una o varias</button>
            <ul class="dropdown-menu w-100">
              <c:forEach var="subject" items="${subjectOptions}">
                <c:set var="checked" value="false" />
                <c:forEach var="code" items="${form.subjects}">
                  <c:if test="${code == subject.code}"><c:set var="checked" value="true" /></c:if>
                </c:forEach>
                <li>
                  <label class="dropdown-item d-flex align-items-center gap-2">
                    <input class="form-check-input mt-0" type="checkbox" name="subjects" value="${subject.code}"
                           data-label="${subject.label}" ${checked ? 'checked' : ''}>
                    <c:out value="${subject.label}" />
                  </label>
                </li>
              </c:forEach>
            </ul>
          </div>
          <div class="invalid-feedback ${not empty errors.subjects ? 'd-block' : ''}"><c:out value="${errors.subjects}" /></div>
        </div>
        <div class="col-lg-4">
          <label for="certificationStatus" class="form-label ${not empty errors.certificationStatus ? 'is-invalid' : ''}">Certificación</label>
          <select id="certificationStatus" name="certificationStatus"
                  class="form-select ${not empty errors.certificationStatus ? 'is-invalid' : ''}">
            <c:forEach var="status" items="${certificationOptions}">
              <option value="${status.code}" ${status.code == form.certificationStatus ? 'selected' : ''}><c:out value="${status.label}" /></option>
            </c:forEach>
          </select>
          <div class="invalid-feedback"><c:out value="${errors.certificationStatus}" /></div>
        </div>
        <div class="col-lg-4">
          <label for="certificationExpiry" class="form-label ${not empty errors.certificationExpiry ? 'is-invalid' : ''}">Vigencia de certificación</label>
          <input id="certificationExpiry" name="certificationExpiry" type="date"
                 class="form-control ${not empty errors.certificationExpiry ? 'is-invalid' : ''}"
                 value="<c:out value='${form.certificationExpiry}' />">
          <div class="invalid-feedback"><c:out value="${errors.certificationExpiry}" /></div>
        </div>
      </div>
    </div>
  </section>

  <section class="section-card">
    <div class="section-card-body">
      <h2 class="section-card-title">Documentos</h2>
      <p class="section-card-text">Adjunte la cédula y la certificación en PDF.</p>
      <label class="upload-zone ${not empty errors.documents ? 'is-invalid' : ''}" for="documents">
        <i class="bi bi-upload" aria-hidden="true"></i>
        <strong>Arrastre o seleccione archivos</strong>
        <span>PDF &middot; máximo 10 MB</span>
        <input id="documents" name="documents" type="file" accept=".pdf,application/pdf" multiple class="visually-hidden">
      </label>
      <ul id="selectedDocuments" class="upload-list"></ul>
      <div class="invalid-feedback ${not empty errors.documents ? 'd-block' : ''}"><c:out value="${errors.documents}" /></div>
    </div>
  </section>
</form>

<%@ include file="/WEB-INF/views/layout/app-end.jspf" %>
