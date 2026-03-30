const API = 'http://localhost:8080/api';
let currentJobId = null;

// ─── Load all jobs on start ───
async function loadJobs() {
  try {
    const res = await fetch(`${API}/jobs`);
    const jobs = await res.json();
    renderJobs(jobs);
  } catch (e) {
    document.getElementById('jobList').innerHTML = `
      <div class="empty">
        <div class="empty-title">Could not connect</div>
        <div class="empty-sub">Make sure the API is running on port 8080</div>
      </div>`;
  }
}

// ─── Search ───
async function search() {
  const keyword = document.getElementById('searchInput').value.trim();
  if (!keyword) { loadJobs(); return; }

  document.getElementById('jobList').innerHTML = '<div class="loading">searching...</div>';

  try {
    const res = await fetch(`${API}/jobs/search?keyword=${encodeURIComponent(keyword)}`);
    const jobs = await res.json();
    renderJobs(jobs, keyword);
  } catch (e) {
    document.getElementById('jobList').innerHTML =
      '<div class="empty"><div class="empty-title">Search failed</div></div>';
  }
}

function setSearch(term) {
  document.getElementById('searchInput').value = term;
  search();
}

// ─── Render jobs ───
function renderJobs(jobs, keyword) {
  const count = document.getElementById('resultsCount');
  const list  = document.getElementById('jobList');

  if (!jobs.length) {
    count.innerHTML = '<span>0</span> results';
    list.innerHTML = `
      <div class="empty">
        <div class="empty-title">No jobs found</div>
        <div class="empty-sub">Try a different keyword</div>
      </div>`;
    return;
  }

  count.innerHTML = keyword
    ? `<span>${jobs.length}</span> results for "${keyword}"`
    : `<span>${jobs.length}</span> open positions`;

  list.innerHTML = jobs.map(job => `
    <div class="job-card">
      <div class="job-left">
        <div class="job-company">${job.companyName || 'Unknown'}</div>
        <div class="job-title">${job.title}</div>
        <div class="job-meta">
          <span class="job-location">📍 ${job.location}</span>
          <span class="job-type ${job.jobType}">${job.jobType}</span>
          ${job.salaryMin ? `<span class="job-salary">${formatSalary(job.salaryMin)} – ${formatSalary(job.salaryMax)}</span>` : ''}
        </div>
        <div class="job-tags">
          ${(job.tags || []).map(t => `<span class="tag">${t}</span>`).join('')}
        </div>
      </div>
      <button class="job-apply-btn" onclick="openModal(${job.id}, '${escapeHtml(job.title)}')">
        Apply →
      </button>
    </div>
  `).join('');
}

function formatSalary(n) {
  return '₺' + Number(n).toLocaleString();
}

function escapeHtml(str) {
  return str.replace(/'/g, "\\'").replace(/"/g, '&quot;');
}

// ─── Modal ───
function openModal(jobId, jobTitle) {
  currentJobId = jobId;
  document.getElementById('modalJobTitle').textContent = jobTitle;
  document.getElementById('applicantInput').value = '';
  document.getElementById('emailInput').value = '';
  document.getElementById('modalFeedback').textContent = '';
  document.getElementById('modalFeedback').className = 'modal-feedback';
  document.getElementById('submitBtn').disabled = false;
  document.getElementById('modalOverlay').classList.add('open');
}

function closeModal() {
  document.getElementById('modalOverlay').classList.remove('open');
  currentJobId = null;
}

function closeModalOnOverlay(e) {
  if (e.target === document.getElementById('modalOverlay')) closeModal();
}

// ─── Submit application ───
async function submitApplication() {
  const applicant = document.getElementById('applicantInput').value.trim();
  const email     = document.getElementById('emailInput').value.trim();
  const feedback  = document.getElementById('modalFeedback');
  const btn       = document.getElementById('submitBtn');

  if (!applicant || !email) {
    feedback.textContent = 'Please fill in all fields';
    feedback.className = 'modal-feedback error';
    return;
  }

  btn.disabled = true;
  feedback.textContent = 'Submitting...';
  feedback.className = 'modal-feedback';

  try {
    const res = await fetch(
      `${API}/jobs/${currentJobId}/apply?applicant=${encodeURIComponent(applicant)}&email=${encodeURIComponent(email)}`,
      { method: 'POST' }
    );

    if (res.ok) {
      feedback.textContent = '✓ Application submitted';
      feedback.className = 'modal-feedback success';
      setTimeout(closeModal, 1800);
    } else {
      const msg = await res.text();
      feedback.textContent = msg || 'Something went wrong';
      feedback.className = 'modal-feedback error';
      btn.disabled = false;
    }
  } catch (e) {
    feedback.textContent = 'Could not connect to server';
    feedback.className = 'modal-feedback error';
    btn.disabled = false;
  }
}

// ─── Enter key on search ───
document.getElementById('searchInput').addEventListener('keydown', e => {
  if (e.key === 'Enter') search();
});

// ─── Init ───
loadJobs();