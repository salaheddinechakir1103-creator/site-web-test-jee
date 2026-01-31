<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Inscription candidat" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="row justify-content-center">
  <div class="col-lg-7">
    <div class="card shadow-sm">
      <div class="card-body p-4">
        <h3 class="mb-1">Inscription</h3>
        <p class="text-muted mb-4">Remplis tes informations pour obtenir un code session.</p>

        <c:if test="${not empty error}">
          <div class="alert alert-danger">${error}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/candidat/signup" class="row g-3">
          <div class="col-md-6">
            <label class="form-label">Nom *</label>
            <input class="form-control" name="nom" required />
          </div>
          <div class="col-md-6">
            <label class="form-label">Prénom *</label>
            <input class="form-control" name="prenom" required />
          </div>
          <div class="col-md-6">
            <label class="form-label">École *</label>
            <input class="form-control" name="ecole" required />
          </div>
          <div class="col-md-6">
            <label class="form-label">Filière</label>
            <input class="form-control" name="filiere" />
          </div>
          <div class="col-md-6">
            <label class="form-label">Email *</label>
            <input class="form-control" type="email" name="email" required />
          </div>
          <div class="col-md-6">
            <label class="form-label">GSM *</label>
            <input class="form-control" name="gsm" required />
          </div>

          <div class="col-12 d-flex gap-2 justify-content-end mt-2">
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/">Annuler</a>
            <button class="btn btn-primary" type="submit">Continuer</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
