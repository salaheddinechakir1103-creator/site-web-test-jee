<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin - Résultats" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="d-flex justify-content-between align-items-center mb-4">
  <div>
    <h1 class="h3 mb-0">Results</h1>
    <p class="text-muted mb-0">Recherche par nom, prénom, école ou code session.</p>
  </div>
</div>

<c:if test="${not empty error}">
  <div class="alert alert-danger">${error}</div>
</c:if>

<div class="card shadow-sm mb-3">
  <div class="card-body p-4">
    <form method="get" action="${pageContext.request.contextPath}/admin/results" class="row g-3">
      <div class="col-md-10">
        <input class="form-control" name="q" placeholder="Nom / Prénom / École / Code session" value="<c:out value='${q}'/>" />
      </div>
      <div class="col-md-2 d-grid">
        <button class="btn btn-primary" type="submit">Rechercher</button>
      </div>
    </form>
  </div>
</div>

<div class="card shadow-sm">
  <div class="card-body p-0">
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead>
        <tr>
          <th>Date</th>
          <th>Code</th>
          <th>Candidat</th>
          <th>École</th>
          <th>Thème</th>
          <th>Score</th>
          <th>Détails</th>
          <th></th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="r" items="${results}">
          <tr>
            <td><c:out value="${r.dateResultat}" /></td>
            <td><c:out value="${r.codeSession}" /></td>
            <td><c:out value="${r.candidatNom}" /> <c:out value="${r.candidatPrenom}" /></td>
            <td><c:out value="${r.candidatEcole}" /></td>
            <td><c:out value="${r.themeLibelle}" /></td>
            <td><c:out value="${r.score}" />%</td>
            <td><c:out value="${r.nbCorrect}" /> / <c:out value="${r.nbTotal}" /></td>
            <td class="text-end">
              <c:url var="delUrl" value="/admin/results">
                <c:param name="action" value="delete" />
                <c:param name="id" value="${r.resultatId}" />
                <c:param name="q" value="${q}" />
              </c:url>
              <a class="btn btn-sm btn-outline-danger" href="${delUrl}" onclick="return confirm('Supprimer ce résultat ?');">Supprimer</a>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty results}">
          <tr>
            <td colspan="8" class="text-muted p-3">Aucun résultat.</td>
          </tr>
        </c:if>
        </tbody>
      </table>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
