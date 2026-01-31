<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Récapitulatif" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="row justify-content-center">
  <div class="col-lg-8">
    <c:if test="${not empty error}">
      <div class="alert alert-danger">${error}</div>
    </c:if>

    <div class="card shadow-sm">
      <div class="card-body p-4">
        <h3 class="mb-1">Inscription confirmée</h3>
        <p class="text-muted mb-4">Garde ce code, tu vas l'utiliser pour accéder au test.</p>

        <div class="row g-3">
          <div class="col-md-6">
            <div class="p-3 border border-secondary-subtle rounded">
              <div class="text-muted">Nom</div>
              <div class="fw-semibold"><c:out value="${candidat.nom}" /></div>
            </div>
          </div>
          <div class="col-md-6">
            <div class="p-3 border border-secondary-subtle rounded">
              <div class="text-muted">Prénom</div>
              <div class="fw-semibold"><c:out value="${candidat.prenom}" /></div>
            </div>
          </div>
          <div class="col-md-6">
            <div class="p-3 border border-secondary-subtle rounded">
              <div class="text-muted">École</div>
              <div class="fw-semibold"><c:out value="${candidat.ecole}" /></div>
            </div>
          </div>
          <div class="col-md-6">
            <div class="p-3 border border-secondary-subtle rounded">
              <div class="text-muted">Filière</div>
              <div class="fw-semibold"><c:out value="${candidat.filiere}" /></div>
            </div>
          </div>
          <div class="col-md-6">
            <div class="p-3 border border-secondary-subtle rounded">
              <div class="text-muted">Email</div>
              <div class="fw-semibold"><c:out value="${candidat.email}" /></div>
            </div>
          </div>
          <div class="col-md-6">
            <div class="p-3 border border-secondary-subtle rounded">
              <div class="text-muted">GSM</div>
              <div class="fw-semibold"><c:out value="${candidat.gsm}" /></div>
            </div>
          </div>
        </div>

        <hr class="my-4" />

        <div class="row g-3 align-items-stretch">
          <div class="col-md-6">
            <div class="p-3 border border-secondary-subtle rounded h-100">
              <div class="text-muted">Créneau</div>
              <div class="fw-semibold">
                <c:out value="${creneau.date}" /> | <c:out value="${creneau.heureDebut}" /> - <c:out value="${creneau.heureFin}" />
              </div>
            </div>
          </div>
          <div class="col-md-6">
            <div class="p-3 border border-secondary-subtle rounded h-100">
              <div class="text-muted">Code session</div>
              <div class="display-6 fw-bold text-primary"><c:out value="${sessionExam.codeSession}" /></div>
            </div>
          </div>
        </div>

        <div class="d-flex justify-content-end gap-2 mt-4">
          <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/">Accueil</a>
        </div>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
