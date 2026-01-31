<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Questions" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<c:if test="${not empty error}">
  <div class="alert alert-danger">${error}</div>
</c:if>

<div class="d-flex align-items-center justify-content-between mb-3">
  <div>
    <h3 class="mb-1">Test: <c:out value="${theme.libelle}" /></h3>
    <p class="text-muted mb-0">Question <c:out value="${index + 1}" /> / <c:out value="${total}" /></p>
  </div>
  <div class="d-flex align-items-center gap-2">
    <c:if test="${not empty remainingSeconds}">
      <span class="badge bg-primary-subtle text-primary border border-primary-subtle">Temps: <span id="q_timer"><c:out value="${remainingSeconds}" /></span>s</span>
    </c:if>
    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/test/themes">Changer le test</a>
  </div>
</div>

<c:if test="${not empty question}">
  <div class="card shadow-sm mb-3">
    <div class="card-body p-4">
      <div class="d-flex justify-content-between">
        <span class="badge bg-primary-subtle text-primary border border-primary-subtle">Question <c:out value="${index + 1}" /></span>
        <span class="text-muted">Type: <c:out value="${question.type}" /></span>
      </div>

      <h5 class="mt-3"><c:out value="${question.enonce}" /></h5>

      <form method="post" action="${pageContext.request.contextPath}/test/questions" class="mt-3" id="q_form">
        <c:choose>
          <c:when test="${question.type == 'SINGLE'}">
            <c:forEach var="o" items="${options}">
              <div class="form-check">
                <input class="form-check-input" type="radio" name="optionId" value="${o.id}" id="o_${o.id}">
                <label class="form-check-label" for="o_${o.id}"><c:out value="${o.label}" /></label>
              </div>
            </c:forEach>
          </c:when>
          <c:otherwise>
            <c:forEach var="o" items="${options}">
              <div class="form-check">
                <input class="form-check-input" type="checkbox" name="optionId" value="${o.id}" id="o_${o.id}">
                <label class="form-check-label" for="o_${o.id}"><c:out value="${o.label}" /></label>
              </div>
            </c:forEach>
          </c:otherwise>
        </c:choose>

        <div class="d-flex justify-content-end gap-2 mt-4">
          <c:choose>
            <c:when test="${isLast}">
              <button class="btn btn-primary" type="submit" name="action" value="finish">Terminer</button>
            </c:when>
            <c:otherwise>
              <button class="btn btn-primary" type="submit">Suivant</button>
            </c:otherwise>
          </c:choose>
        </div>
      </form>

      <c:if test="${not empty remainingSeconds}">
        <script>
          (function () {
            var timerEl = document.getElementById('q_timer');
            var form = document.getElementById('q_form');
            if (!timerEl || !form) return;
            var remaining = parseInt(timerEl.textContent, 10);
            if (isNaN(remaining)) return;
            var t = setInterval(function () {
              remaining = Math.max(0, remaining - 1);
              timerEl.textContent = String(remaining);
              if (remaining <= 0) {
                clearInterval(t);
                form.submit();
              }
            }, 1000);
          })();
        </script>
      </c:if>
    </div>
  </div>
</c:if>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
