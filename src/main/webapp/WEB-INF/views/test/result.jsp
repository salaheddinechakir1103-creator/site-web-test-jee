<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Résultat" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<c:if test="${not empty error}">
  <div class="alert alert-danger">${error}</div>
</c:if>

<div class="row justify-content-center">
  <div class="col-lg-7">
    <div class="card shadow-sm">
      <div class="card-body p-4">
        <h3 class="mb-1">Résultat</h3>
        <p class="text-muted mb-4">Voici ton score.</p>

        <div class="progress mb-4" style="height: 10px;">
          <div class="progress-bar bg-primary" role="progressbar" data-score="<c:out value='${score}'/>" style="width: 0%;"></div>
        </div>

        <script>
          (function () {
            var bar = document.querySelector('.progress-bar[data-score]');
            if (!bar) return;
            var v = parseFloat(bar.getAttribute('data-score'));
            if (isNaN(v)) return;
            v = Math.max(0, Math.min(100, v));
            bar.style.width = String(v) + '%';
          })();
        </script>

        <div class="row g-3">
          <div class="col-md-4">
            <div class="p-3 border border-secondary-subtle rounded">
              <div class="text-muted">Bonnes réponses</div>
              <div class="display-6 fw-bold"><c:out value="${nbCorrect}" /></div>
            </div>
          </div>
          <div class="col-md-4">
            <div class="p-3 border border-secondary-subtle rounded">
              <div class="text-muted">Total</div>
              <div class="display-6 fw-bold"><c:out value="${nbTotal}" /></div>
            </div>
          </div>
          <div class="col-md-4">
            <div class="p-3 border border-secondary-subtle rounded">
              <div class="text-muted">Score</div>
              <div class="display-6 fw-bold"><c:out value="${score}" />%</div>
            </div>
          </div>
        </div>

        <div class="d-flex justify-content-end gap-2 mt-4">
          <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/logout">Changer code session</a>
          <a class="btn btn-primary" href="${pageContext.request.contextPath}/session">Repasser un test</a>
        </div>
      </div>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
