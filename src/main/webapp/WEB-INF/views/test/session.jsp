<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Code session" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="row justify-content-center">
  <div class="col-lg-6">
    <div class="card shadow-sm">
      <div class="card-body p-4">
        <h3 class="mb-1">Accès au test</h3>
        <c:choose>
          <c:when test="${mode == 'WAIT'}">
            <p class="text-muted mb-4">Le test n'a pas encore démarré. Merci de patienter.</p>
          </c:when>
          <c:when test="${mode == 'READY'}">
            <p class="text-muted mb-4">Le test est disponible. Tu peux démarrer.</p>
          </c:when>
          <c:when test="${mode == 'EXPIRED'}">
            <p class="text-muted mb-4">Le créneau horaire est passé. Merci de choisir un autre créneau.</p>
          </c:when>
          <c:otherwise>
            <p class="text-muted mb-4">Saisis ton code session pour continuer.</p>
          </c:otherwise>
        </c:choose>

        <c:if test="${not empty error}">
          <div class="alert alert-danger">${error}</div>
        </c:if>

        <c:choose>
          <c:when test="${mode == 'READY'}">
            <div class="border border-secondary-subtle rounded p-3 mb-3">
              <div class="text-muted">Créneau</div>
              <div class="fw-semibold">
                <c:out value="${creneau.date}" />
                <span class="text-muted">(</span><c:out value="${creneau.heureDebut}" /><span class="text-muted"> - </span><c:out value="${creneau.heureFin}" /><span class="text-muted">)</span>
              </div>
            </div>

            <div class="d-flex gap-2 justify-content-end">
              <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/logout">Changer le code</a>
              <a class="btn btn-primary" href="${pageContext.request.contextPath}/test/themes">Démarrer</a>
            </div>
          </c:when>

          <c:when test="${mode == 'WAIT'}">
            <div class="border border-secondary-subtle rounded p-3 mb-3">
              <div class="text-muted">Créneau</div>
              <div class="fw-semibold">
                <c:out value="${creneau.date}" />
                <span class="text-muted">(</span><c:out value="${creneau.heureDebut}" /><span class="text-muted"> - </span><c:out value="${creneau.heureFin}" /><span class="text-muted">)</span>
              </div>
              <div class="mt-2">
                <span class="text-muted">Démarrage dans </span>
                <span class="fw-semibold" id="countdown"><c:out value="${secondsToStart}" /></span>
                <span class="text-muted"> secondes</span>
              </div>
            </div>

            <div class="d-flex gap-2 justify-content-end">
              <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/logout">Changer le code</a>
              <button class="btn btn-primary" type="button" disabled>Démarrer</button>
            </div>

            <script>
              (function () {
                var el = document.getElementById('countdown');
                if (!el) return;
                var remaining = parseInt(el.textContent, 10);
                if (isNaN(remaining)) return;
                var t = setInterval(function () {
                  remaining = Math.max(0, remaining - 1);
                  el.textContent = String(remaining);
                  if (remaining <= 0) {
                    clearInterval(t);
                    window.location.reload();
                  }
                }, 1000);
              })();
            </script>
          </c:when>

          <c:when test="${mode == 'EXPIRED'}">
            <div class="border border-secondary-subtle rounded p-3 mb-3">
              <div class="text-muted">Créneau</div>
              <div class="fw-semibold">
                <c:out value="${creneau.date}" />
                <span class="text-muted">(</span><c:out value="${creneau.heureDebut}" /><span class="text-muted"> - </span><c:out value="${creneau.heureFin}" /><span class="text-muted">)</span>
              </div>
            </div>

            <div class="d-flex gap-2 justify-content-end">
              <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/logout">Changer le code</a>
              <a class="btn btn-primary" href="${pageContext.request.contextPath}/candidat/creneaux">Choisir un autre créneau</a>
            </div>
          </c:when>

          <c:otherwise>
            <form method="post" action="${pageContext.request.contextPath}/session" class="row g-3">
              <div class="col-12">
                <label class="form-label">Code session</label>
                <input class="form-control" name="code" placeholder="Ex: A8K2ZP4Q" required />
                <div class="form-text text-muted">Tu peux obtenir un code en t'inscrivant.</div>
              </div>

              <div class="col-12 d-flex gap-2 justify-content-end mt-2">
                <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/">Accueil</a>
                <button class="btn btn-primary" type="submit">Continuer</button>
              </div>
            </form>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
