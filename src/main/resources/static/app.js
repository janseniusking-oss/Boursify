const state = {
  countries: [],
  country: null,
  page: 0,
  debounce: null,
  totalPages: 0
};

const elements = {
  countryGrid: document.querySelector("#country-grid"),
  catalogue: document.querySelector("#catalogue"),
  catalogueTitle: document.querySelector("#catalogue-title"),
  catalogueDescription: document.querySelector("#catalogue-description"),
  scholarshipList: document.querySelector("#scholarship-list"),
  resultsCount: document.querySelector("#results-count"),
  pagination: document.querySelector("#pagination"),
  keyword: document.querySelector("#keyword"),
  level: document.querySelector("#filter-level"),
  field: document.querySelector("#filter-field"),
  funding: document.querySelector("#filter-funding"),
  university: document.querySelector("#filter-university"),
  language: document.querySelector("#filter-language"),
  deadline: document.querySelector("#filter-deadline"),
  sort: document.querySelector("#filter-sort"),
  toast: document.querySelector("#toast")
};

const countryMarks = {
  CN: "CN", KR: "KR", JP: "JP", FR: "FR", DE: "DE", GB: "UK", CA: "CA", US: "US"
};

async function requestJson(url) {
  const response = await fetch(url, { headers: { Accept: "application/json" } });
  if (!response.ok) {
    let message = `La requête a échoué (${response.status}).`;
    try {
      const body = await response.json();
      if (body.error) message = body.error;
    } catch {
      // Keep the HTTP status message when the server response is not JSON.
    }
    throw new Error(message);
  }
  return response.json();
}

async function loadCountries() {
  elements.countryGrid.innerHTML = '<div class="loading-state"><span class="spinner"></span> Chargement des destinations...</div>';
  try {
    state.countries = await requestJson("/api/countries");
    renderCountries();
  } catch (error) {
    elements.countryGrid.innerHTML = `<div class="error-state">Impossible de charger les destinations. ${escapeHtml(error.message)} <button class="detail-link" type="button" id="retry-countries">Réessayer</button></div>`;
    document.querySelector("#retry-countries").addEventListener("click", loadCountries);
  }
}

function renderCountries() {
  if (state.countries.length === 0) {
    elements.countryGrid.innerHTML = '<div class="empty-state">Aucune destination n’est actuellement disponible.</div>';
    return;
  }
  elements.countryGrid.innerHTML = state.countries.map(country => `
    <button class="country-card" type="button" data-country="${escapeHtml(country.slug)}">
      <span class="country-flag" aria-hidden="true">${escapeHtml(countryMarks[country.isoCode] || country.isoCode)}</span>
      <span class="country-text"><strong>${escapeHtml(country.name)}</strong><small>Explorer les opportunités</small></span>
      <span class="country-arrow" aria-hidden="true">↗</span>
    </button>`).join("");
  elements.countryGrid.querySelectorAll("[data-country]").forEach(button => {
    button.addEventListener("click", () => selectCountry(button.dataset.country));
  });
}

async function selectCountry(slug) {
  state.country = state.countries.find(country => country.slug === slug);
  state.page = 0;
  if (!state.country) return;
  elements.catalogue.hidden = false;
  elements.catalogueTitle.textContent = `Bourses en ${state.country.name}`;
  elements.catalogueDescription.textContent = `Offres actives vérifiées pour ${state.country.name}.`;
  elements.catalogue.scrollIntoView({ behavior: "smooth", block: "start" });
  await loadScholarships();
}

async function loadScholarships() {
  if (!state.country) return;
  elements.scholarshipList.innerHTML = '<div class="loading-state"><span class="spinner"></span> Recherche des offres actives...</div>';
  const params = new URLSearchParams({ page: String(state.page), size: "8", sort: elements.sort.value });
  if (elements.keyword.value.trim()) params.set("keyword", elements.keyword.value.trim());
  if (elements.level.value) params.set("level", elements.level.value);
  if (elements.field.value.trim()) params.set("field", elements.field.value.trim());
  if (elements.funding.value) params.set("fundingType", elements.funding.value);
  if (elements.university.value.trim()) params.set("university", elements.university.value.trim());
  if (elements.language.value) params.set("language", elements.language.value);
  if (elements.deadline.value) params.set("deadlineBefore", elements.deadline.value);
  try {
    const result = await requestJson(`/api/countries/${encodeURIComponent(state.country.slug)}/scholarships?${params}`);
    state.totalPages = result.totalPages;
    elements.resultsCount.textContent = `${result.totalElements} offre${result.totalElements === 1 ? "" : "s"} active${result.totalElements === 1 ? "" : "s"}`;
    if (result.content.length === 0) {
      elements.scholarshipList.innerHTML = '<div class="empty-state">Aucune offre active ne correspond à ces critères pour le moment.<br>Les offres ne sont affichées qu’après vérification de leur source et de leur lien officiel.</div>';
    } else {
      elements.scholarshipList.innerHTML = result.content.map(renderScholarship).join("");
      elements.scholarshipList.querySelectorAll("[data-detail]").forEach(button => {
        button.addEventListener("click", () => showDetails(button.dataset.detail));
      });
    }
    renderPagination();
  } catch (error) {
    elements.scholarshipList.innerHTML = `<div class="error-state">Impossible de charger les offres. ${escapeHtml(error.message)}</div>`;
    elements.resultsCount.textContent = "";
    elements.pagination.innerHTML = "";
  }
}

function renderScholarship(offer) {
  const tags = [...(offer.levels || []), ...(offer.fields || []), ...(offer.fundingTypes || [])]
    .slice(0, 4)
    .map(tag => `<span class="tag">${escapeHtml(tag)}</span>`)
    .join("");
  const university = offer.university ? `${escapeHtml(offer.university)} · ` : "";
  const seats = offer.remainingPlaces !== null
    ? `<span>${Number(offer.remainingPlaces)} place${Number(offer.remainingPlaces) === 1 ? "" : "s"} restantes · mis à jour le ${formatDate(offer.remainingPlacesUpdatedAt)}</span>`
    : "";
  return `<article class="scholarship-card">
    <span class="verified-label"><span>✓</span> Source vérifiée le ${formatDate(offer.sourceVerifiedAt)}</span>
    <h4>${escapeHtml(offer.title)}</h4>
    <p>${university}${escapeHtml(offer.organizer)}<br>${escapeHtml(offer.summary)}</p>
    <div class="scholarship-meta">${tags}</div>
    <div class="card-footer"><span>Échéance : <strong>${formatDate(offer.deadline)}</strong>${seats ? `<br>${seats}` : ""}</span><button type="button" class="detail-link" data-detail="${offer.id}">Voir le détail →</button></div>
  </article>`;
}

function renderPagination() {
  if (state.totalPages <= 1) {
    elements.pagination.innerHTML = "";
    return;
  }
  elements.pagination.innerHTML = Array.from({ length: state.totalPages }, (_, index) =>
    `<button class="page-button${index === state.page ? " active" : ""}" type="button" data-page="${index}" aria-label="Page ${index + 1}" ${index === state.page ? 'aria-current="page"' : ""}>${index + 1}</button>`
  ).join("");
  elements.pagination.querySelectorAll("[data-page]").forEach(button => {
    button.addEventListener("click", () => {
      state.page = Number(button.dataset.page);
      loadScholarships();
    });
  });
}

async function showDetails(id) {
  try {
    const offer = await requestJson(`/api/scholarships/${encodeURIComponent(id)}`);
    const seats = offer.remainingPlaces === null
      ? "Non communiqué par une source autorisée."
      : `${offer.remainingPlaces} · source : ${escapeHtml(offer.remainingPlacesSource)} · mis à jour le ${formatDate(offer.remainingPlacesUpdatedAt)}`;
    const requirements = (offer.requirements || []).length
      ? `<ul>${offer.requirements.map(item => `<li>${escapeHtml(item)}</li>`).join("")}</ul>`
      : "<p>Les pièces requises sont à confirmer auprès de la source officielle.</p>";
    const details = `<div class="detail-overlay" role="dialog" aria-modal="true" aria-labelledby="detail-title">
      <div class="detail-dialog">
        <button class="detail-close" type="button" aria-label="Fermer">×</button>
        <span class="verified-label"><span>✓</span> Source vérifiée le ${formatDate(offer.sourceVerifiedAt)}</span>
        <h2 id="detail-title">${escapeHtml(offer.title)}</h2>
        <p>${escapeHtml(offer.summary)}</p>
        <dl class="detail-facts">
          <div><dt>Pays</dt><dd>${escapeHtml(offer.countryName)}</dd></div>
          <div><dt>Université / organisme</dt><dd>${escapeHtml(offer.university || "Non précisé")} · ${escapeHtml(offer.organizer)}</dd></div>
          <div><dt>Niveau</dt><dd>${escapeHtml((offer.levels || []).join(", ") || "À confirmer")}</dd></div>
          <div><dt>Financement</dt><dd>${escapeHtml(offer.fundingSummary || (offer.fundingTypes || []).join(", ") || "À confirmer")}</dd></div>
          <div><dt>Durée</dt><dd>${offer.durationMonths ? `${Number(offer.durationMonths)} mois` : "À confirmer"}</dd></div>
          <div><dt>Échéance</dt><dd>${formatDate(offer.deadline)}</dd></div>
          <div><dt>Langue d’enseignement</dt><dd>${escapeHtml((offer.languages || []).join(", ") || "À confirmer")}</dd></div>
          <div><dt>Nationalités acceptées</dt><dd>${escapeHtml((offer.acceptedNationalities || []).join(", ") || "À confirmer")}</dd></div>
          <div><dt>Places restantes</dt><dd>${seats}</dd></div>
        </dl>
        <h3>Critères d’éligibilité</h3><p>${escapeHtml(offer.eligibilityCriteria || "Les critères sont à confirmer auprès de la source officielle.")}</p>
        <h3>Pièces et critères</h3>${requirements}
        <div class="detail-source">Source : <a href="${safeUrl(offer.sourceUrl)}" target="_blank" rel="noopener noreferrer">${escapeHtml(offer.sourceName)} ↗</a></div>
        <a class="button button-primary detail-official" href="${safeUrl(offer.officialApplicationUrl)}" target="_blank" rel="noopener noreferrer">Candidater sur le site officiel ↗</a>
        <p class="detail-note">Lien officiel vérifié le ${formatDate(offer.officialLinkVerifiedAt)}. Les informations de la source officielle prévalent.</p>
      </div>
    </div>`;
    document.body.insertAdjacentHTML("beforeend", details);
    const overlay = document.querySelector(".detail-overlay");
    const close = () => overlay.remove();
    overlay.querySelector(".detail-close").addEventListener("click", close);
    overlay.addEventListener("click", event => { if (event.target === overlay) close(); });
    document.addEventListener("keydown", function onEscape(event) {
      if (event.key === "Escape" && document.body.contains(overlay)) {
        close();
        document.removeEventListener("keydown", onEscape);
      }
    });
    overlay.querySelector(".detail-close").focus();
  } catch (error) {
    showToast(`Impossible d’ouvrir cette offre : ${error.message}`);
  }
}

function formatDate(value) {
  if (!value) return "À confirmer";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "À confirmer";
  return new Intl.DateTimeFormat("fr-FR", { day: "numeric", month: "short", year: "numeric" }).format(date);
}

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, character => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  })[character]);
}

function safeUrl(value) {
  try {
    const url = new URL(value);
    return url.protocol === "https:" ? url.href : "#";
  } catch {
    return "#";
  }
}

function showToast(message) {
  elements.toast.textContent = message;
  elements.toast.classList.add("visible");
  window.setTimeout(() => elements.toast.classList.remove("visible"), 3800);
}

document.querySelector("#back-to-countries").addEventListener("click", () => {
  elements.catalogue.hidden = true;
  elements.countryGrid.scrollIntoView({ behavior: "smooth", block: "center" });
});

for (const filter of [elements.level, elements.funding, elements.language, elements.sort, elements.deadline]) {
  filter.addEventListener("change", () => {
    state.page = 0;
    loadScholarships();
  });
}
for (const filter of [elements.keyword, elements.field, elements.university]) {
  filter.addEventListener("input", () => {
    window.clearTimeout(state.debounce);
    state.debounce = window.setTimeout(() => {
      state.page = 0;
      loadScholarships();
    }, 250);
  });
}

document.querySelector(".menu-toggle").addEventListener("click", event => {
  const nav = document.querySelector(".main-nav");
  const isExpanded = event.currentTarget.getAttribute("aria-expanded") === "true";
  event.currentTarget.setAttribute("aria-expanded", String(!isExpanded));
  nav.classList.toggle("open", !isExpanded);
});

loadCountries();
