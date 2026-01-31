<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Choix du test" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="row justify-content-center">
  <div class="col-lg-8">
    <div class="d-flex align-items-center justify-content-between mb-3">
      <div>
        <h3 class="mb-1">Choisir le type de test</h3>
        <p class="text-muted mb-0">Ex: Développement, SQL, Réseaux…</p>
      </div>
      <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/logout">Changer le code</a>
    </div>

    <c:if test="${not empty error}">
      <div class="alert alert-danger">${error}</div>
    </c:if>

    <div class="card shadow-sm">
      <div class="card-body p-4">
        <form method="post" action="${pageContext.request.contextPath}/test/themes" class="row g-3">
          <div class="col-12">
            <label class="form-label">Type / Thème</label>
            <select class="form-select" name="themeId" required>
              <option value="" selected disabled>-- Choisir --</option>
              <c:forEach var="t" items="${themes}">
                <option value="${t.id}">${t.libelle}</option>
              </c:forEach>
            </select>
          </div>

          <div class="col-12 d-flex justify-content-end mt-2">
            <button class="btn btn-primary" type="submit">Démarrer</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
