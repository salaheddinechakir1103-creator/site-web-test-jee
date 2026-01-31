<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Accueil" />
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<section class="py-4">
  <div class="row align-items-center g-4">
    <div class="col-lg-7">
      <div>
        <span class="badge bg-primary-subtle text-primary border border-primary-subtle mb-3">Plateforme d'évaluation</span>
        <h1 class="display-5 fw-bold">Plateforme de tests en ligne</h1>
        <p class="lead text-muted">Inscription rapide, choix de créneau, questions par thème et résultat instantané.</p>

        <div class="d-flex flex-wrap gap-2 mt-3">
          <a class="btn btn-primary btn-lg" href="${pageContext.request.contextPath}/candidat/signup">Créer mon compte</a>
          <a class="btn btn-outline-secondary btn-lg" href="${pageContext.request.contextPath}/session">J'ai un code session</a>
        </div>

        <div class="d-flex flex-wrap gap-3 mt-4 text-muted">
          <div class="bg-body-tertiary border rounded-3 px-3 py-2">20 questions / thème</div>
          <div class="bg-body-tertiary border rounded-3 px-3 py-2">Navigation simple</div>
          <div class="bg-body-tertiary border rounded-3 px-3 py-2">Score sauvegardé</div>
        </div>
      </div>
    </div>

    <div class="col-lg-5">
      <div class="card shadow-sm">
        <div class="card-body p-4">
          <h5 class="mb-2">Démarrer un test</h5>
          <p class="text-muted mb-3">Entre ton code session, choisis un thème, réponds aux questions une par une.</p>
          <div class="d-grid gap-2">
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/session">Passer un test</a>
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/candidat/signup">Créer une session</a>
          </div>
        </div>
      </div>
    </div>
  </div>
</section>

<section class="mt-4">
  <div class="row g-3">
    <div class="col-md-4">
      <div class="card h-100">
        <div class="card-body p-4">
          <h6 class="mb-2">Inscription</h6>
          <p class="text-muted mb-0">Crée ton profil candidat et récupère ton code session.</p>
        </div>
      </div>
    </div>
    <div class="col-md-4">
      <div class="card h-100">
        <div class="card-body p-4">
          <h6 class="mb-2">Créneaux</h6>
          <p class="text-muted mb-0">Choisis un créneau réel (calendrier des 14 jours prochains).</p>
        </div>
      </div>
    </div>
    <div class="col-md-4">
      <div class="card h-100">
        <div class="card-body p-4">
          <h6 class="mb-2">Résultat</h6>
          <p class="text-muted mb-0">Le score est calculé automatiquement et sauvegardé en base.</p>
        </div>
      </div>
    </div>
  </div>
</section>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
