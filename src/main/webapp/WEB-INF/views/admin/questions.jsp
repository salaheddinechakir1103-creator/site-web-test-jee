<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin - Questions" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<div class="d-flex justify-content-between align-items-center mb-4">
  <div>
    <h1 class="h3 mb-0">Questions</h1>
    <p class="text-muted mb-0">Ajouter et supprimer des questions.</p>
  </div>
</div>

<c:if test="${not empty error}">
  <div class="alert alert-danger">${error}</div>
</c:if>

<div class="card shadow-sm mb-3">
  <div class="card-body p-4">
    <h5 class="mb-3">Ajouter une question</h5>
    <form method="post" action="${pageContext.request.contextPath}/admin/questions" class="row g-3">
      <div class="col-md-4">
        <label class="form-label">Thème</label>
        <select class="form-select" name="themeId" required>
          <c:forEach var="t" items="${themes}">
            <option value="${t.id}"><c:out value="${t.libelle}" /></option>
          </c:forEach>
        </select>
      </div>
      <div class="col-md-4">
        <label class="form-label">Type</label>
        <select class="form-select" name="type" required>
          <option value="SINGLE">SINGLE</option>
          <option value="MULTIPLE">MULTIPLE</option>
        </select>
      </div>
      <div class="col-md-4">
        <label class="form-label">Énoncé</label>
        <input class="form-control" name="enonce" required />
      </div>

      <div class="col-md-3">
        <label class="form-label">Option 1</label>
        <input class="form-control" name="o1" required />
      </div>
      <div class="col-md-3">
        <label class="form-label">Option 2</label>
        <input class="form-control" name="o2" required />
      </div>
      <div class="col-md-3">
        <label class="form-label">Option 3</label>
        <input class="form-control" name="o3" />
      </div>
      <div class="col-md-3">
        <label class="form-label">Option 4</label>
        <input class="form-control" name="o4" />
      </div>

      <div class="col-12">
        <div class="text-muted mb-1">Cocher la/les bonne(s) réponse(s) (indices 0..3)</div>
        <div class="d-flex gap-3 flex-wrap">
          <div class="form-check">
            <input class="form-check-input" type="checkbox" name="correct" value="0" id="c0">
            <label class="form-check-label" for="c0">Option 1 correcte</label>
          </div>
          <div class="form-check">
            <input class="form-check-input" type="checkbox" name="correct" value="1" id="c1">
            <label class="form-check-label" for="c1">Option 2 correcte</label>
          </div>
          <div class="form-check">
            <input class="form-check-input" type="checkbox" name="correct" value="2" id="c2">
            <label class="form-check-label" for="c2">Option 3 correcte</label>
          </div>
          <div class="form-check">
            <input class="form-check-input" type="checkbox" name="correct" value="3" id="c3">
            <label class="form-check-label" for="c3">Option 4 correcte</label>
          </div>
        </div>
      </div>

      <div class="col-12 d-flex justify-content-end mt-2">
        <button class="btn btn-primary" type="submit">Ajouter</button>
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
          <th>ID</th>
          <th>Thème</th>
          <th>Type</th>
          <th>Énoncé</th>
          <th>Options</th>
          <th></th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="q" items="${questions}">
          <tr>
            <td><c:out value="${q.questionId}" /></td>
            <td><c:out value="${q.themeLibelle}" /></td>
            <td><c:out value="${q.type}" /></td>
            <td><c:out value="${q.enonce}" /></td>
            <td><c:out value="${q.optionCount}" /></td>
            <td class="text-end">
              <a class="btn btn-sm btn-outline-danger" href="${pageContext.request.contextPath}/admin/questions?action=delete&id=${q.questionId}" onclick="return confirm('Supprimer cette question ?');">Supprimer</a>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty questions}">
          <tr>
            <td colspan="6" class="text-muted p-3">Aucune question.</td>
          </tr>
        </c:if>
        </tbody>
      </table>
    </div>
  </div>
</div>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
