<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin - Connexion" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="row justify-content-center">
  <div class="col-lg-5 col-md-7">
    <div class="card">
      <div class="card-body p-4 p-lg-5">
        <div class="mb-4">
          <h3 class="mb-1">Administration</h3>
          <p class="text-muted mb-0">Connexion requise.</p>
        </div>

        <c:if test="${not empty error}">
          <div class="alert alert-danger">${error}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/admin/login" class="row g-3" novalidate>
          <div class="col-12">
            <label class="form-label">Username</label>
            <input class="form-control" type="text" name="username" required autocomplete="username" />
          </div>
          <div class="col-12">
            <label class="form-label">Password</label>
            <input class="form-control" type="password" name="password" required autocomplete="current-password" />
          </div>
          <div class="col-12 d-grid mt-2">
            <button class="btn btn-primary" type="submit">Se connecter</button>
          </div>
          <div class="col-12 text-center">
            <a class="btn btn-link" href="${pageContext.request.contextPath}/">Retour</a>
          </div>
        </form>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
