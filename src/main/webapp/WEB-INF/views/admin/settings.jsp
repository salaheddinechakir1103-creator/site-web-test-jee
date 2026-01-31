<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin - Paramètres" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="d-flex justify-content-between align-items-center mb-4">
  <div>
    <h1 class="h3 mb-0">Settings</h1>
    <p class="text-muted mb-0">Configurer le nombre de questions et le temps par question.</p>
  </div>
</div>

<c:if test="${not empty error}">
  <div class="alert alert-danger">${error}</div>
</c:if>

<div class="row justify-content-center">
  <div class="col-lg-7">
    <div class="card shadow-sm">
      <div class="card-body p-4">
        <form method="post" action="${pageContext.request.contextPath}/admin/settings" class="row g-3">
          <div class="col-md-6">
            <label class="form-label">Nombre de questions</label>
            <input class="form-control" name="questionLimit" value="<c:out value='${questionLimit}'/>" required />
          </div>
          <div class="col-md-6">
            <label class="form-label">Temps par question (secondes)</label>
            <input class="form-control" name="questionSeconds" value="<c:out value='${questionSeconds}'/>" required />
          </div>

          <div class="col-12 d-flex justify-content-end mt-2">
            <button class="btn btn-primary" type="submit">Enregistrer</button>
          </div>
        </form>

        <div class="text-muted mt-3">
          Note: si la table <code>app_setting</code> n'existe pas encore dans la base, exécute <code>db/schema.sql</code>.
        </div>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
