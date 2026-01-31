<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Choix créneau" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="row justify-content-center">
  <div class="col-lg-9">
    <div class="d-flex align-items-center justify-content-between mb-3">
      <div>
        <h3 class="mb-1">Choisir un créneau</h3>
        <p class="text-muted mb-0">Sélectionne une date et une plage horaire.</p>
      </div>
      <span class="badge bg-primary-subtle text-primary border border-primary-subtle">Candidat: <c:out value="${candidat.nom}" /> <c:out value="${candidat.prenom}" /></span>
    </div>

    <c:if test="${not empty error}">
      <div class="alert alert-danger">${error}</div>
    </c:if>

    <div class="card shadow-sm">
      <div class="card-body p-4">
        <form method="post" action="${pageContext.request.contextPath}/candidat/creneaux" class="row g-3">
          <div class="col-md-6">
            <label class="form-label">Début</label>
            <input class="form-control" type="datetime-local" name="startAt" required />
          </div>

          <div class="col-md-6">
            <label class="form-label">Fin</label>
            <input class="form-control" type="datetime-local" name="endAt" required />
          </div>

          <div class="col-12 d-flex gap-2 justify-content-end mt-2">
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/candidat/signup">Retour</a>
            <button class="btn btn-primary" type="submit">Confirmer</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
