requireLogin();

document.getElementById('userName').textContent = getUserName();

const params = new URLSearchParams(window.location.search);
const categoryId = params.get('category');
const categoryName = params.get('name') || 'Branches';

if (!categoryId) {
  window.location.href = 'home.html';
}

document.getElementById('pageTitle').textContent = categoryName;

const districtSelect = document.getElementById('districtSelect');
const talukSelect = document.getElementById('talukSelect');
const branchList = document.getElementById('branchList');

const NOTICE_STYLE = {
  BUSY: { cls: 'alert-warning', icon: 'bi-exclamation-triangle' },
  OPEN: { cls: 'alert-success', icon: 'bi-check-circle' },
  CLOSED: { cls: 'alert-danger', icon: 'bi-x-circle' },
  STOCK: { cls: 'alert-info', icon: 'bi-box-seam' },
  INFO: { cls: 'alert-secondary', icon: 'bi-info-circle' }
};

function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined) node.textContent = text;
  return node;
}

function showError(text) {
  const box = document.getElementById('errorBox');
  box.textContent = text;
  box.classList.remove('d-none');
}

function clearError() {
  document.getElementById('errorBox').classList.add('d-none');
}

async function getJson(url) {
  const res = await fetch(url);
  if (!res.ok) {
    throw new Error('HTTP ' + res.status);
  }
  return res.json();
}

function fillSelect(select, items) {
  select.textContent = '';
  items.forEach(item => {
    const option = document.createElement('option');
    option.value = item.id;
    option.textContent = item.name;
    select.appendChild(option);
  });
}

async function loadDistricts() {
  try {
    const districts = await getJson('/api/districts');
    fillSelect(districtSelect, districts);
    if (districts.length > 0) {
      await loadTaluks();
    } else {
      branchList.appendChild(el('p', 'text-muted', 'No districts available yet.'));
    }
  } catch (err) {
    showError('Could not load districts. Is the app running?');
  }
}

async function loadTaluks() {
  clearError();
  try {
    const taluks = await getJson('/api/districts/' + districtSelect.value + '/taluks');
    fillSelect(talukSelect, taluks);
    if (taluks.length > 0) {
      await loadBranches();
    } else {
      branchList.textContent = '';
      branchList.appendChild(el('p', 'text-muted', 'No taluks found in this district.'));
    }
  } catch (err) {
    showError('Could not load taluks.');
  }
}

async function loadBranches() {
  clearError();
  branchList.textContent = '';
  try {
    const branches = await getJson(
      '/api/branches?category=' + categoryId + '&taluk=' + talukSelect.value);

    if (branches.length === 0) {
      branchList.appendChild(el('p', 'text-muted',
        'No ' + categoryName + ' branches in this taluk yet. Try another taluk.'));
      return;
    }
    branches.forEach(renderBranch);
  } catch (err) {
    showError('Could not load branches.');
  }
}

function timeText(value) {
  return value ? value.substring(0, 5) : '';
}

function renderBranch(branch) {
  const card = el('div', 'branch-card');

  const header = el('div', 'd-flex justify-content-between align-items-start flex-wrap gap-2');
  const info = el('div');
  info.appendChild(el('h3', 'branch-name', branch.name));
  if (branch.address) {
    const addr = el('div', 'branch-meta');
    addr.appendChild(el('i', 'bi bi-geo-alt me-1'));
    addr.appendChild(document.createTextNode(branch.address));
    info.appendChild(addr);
  }
  if (branch.openTime && branch.closeTime) {
    const hours = el('div', 'branch-meta');
    hours.appendChild(el('i', 'bi bi-clock me-1'));
    hours.appendChild(document.createTextNode(
      'Open ' + timeText(branch.openTime) + ' - ' + timeText(branch.closeTime)));
    info.appendChild(hours);
  }
  header.appendChild(info);

  const bookButton = el('button', 'btn btn-primary', 'Book a token');
  bookButton.type = 'button';
  header.appendChild(bookButton);

  const noticeBox = el('div', 'notice-box');
  const servicePanel = el('div', 'service-panel d-none');
  const message = el('div', 'd-none');

  card.appendChild(header);
  card.appendChild(noticeBox);
  card.appendChild(servicePanel);
  card.appendChild(message);
  branchList.appendChild(card);

  loadNotices(branch.id, noticeBox);

  let servicesLoaded = false;
  bookButton.addEventListener('click', async () => {
    servicePanel.classList.toggle('d-none');
    if (!servicesLoaded) {
      servicesLoaded = true;
      await loadServices(branch.id, servicePanel, message);
    }
  });
}

async function loadNotices(branchId, box) {
  try {
    const notices = await getJson('/api/branches/' + branchId + '/notices');
    notices.forEach(n => {
      const style = NOTICE_STYLE[n.type] || NOTICE_STYLE.INFO;
      const alert = el('div', 'alert ' + style.cls + ' notice mt-3 mb-0');
      alert.appendChild(el('i', 'bi ' + style.icon + ' me-2'));
      alert.appendChild(document.createTextNode(n.message));

      if (n.expiresAt) {
        const until = new Date(n.expiresAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
        alert.appendChild(el('div', 'notice-until', 'Valid until ' + until));
      }
      box.appendChild(alert);
    });
  } catch (err) {
    // Notices are optional, so ignore errors here.
  }
}

async function loadServices(branchId, panel, message) {
  panel.textContent = '';
  panel.appendChild(el('div', 'text-muted small', 'Loading services...'));
  try {
    const services = await getJson('/api/branches/' + branchId + '/services');
    panel.textContent = '';

    if (services.length === 0) {
      panel.appendChild(el('div', 'text-muted', 'No services available at this branch yet.'));
      return;
    }

    services.forEach(service => {
      const row = el('div', 'service-row');

      const label = el('div');
      label.appendChild(el('div', 'service-name', service.name));
      label.appendChild(el('div', 'branch-meta', 'About ' + service.avgServiceMinutes + ' min per person'));

      const button = el('button', 'btn btn-success btn-sm', 'Book');
      button.type = 'button';
      button.addEventListener('click', () => bookToken(service, button, message));

      row.appendChild(label);
      row.appendChild(button);
      panel.appendChild(row);
    });
  } catch (err) {
    panel.textContent = '';
    panel.appendChild(el('div', 'text-danger', 'Could not load services.'));
  }
}

function showMessage(box, type, text, withLink) {
  box.className = 'alert alert-' + type + ' mt-3 mb-0';
  box.textContent = text;
  if (withLink) {
    const link = el('a', 'ms-2 fw-semibold', 'View my token');
    link.href = 'home.html';
    box.appendChild(link);
  }
}

async function bookToken(service, button, message) {
  button.disabled = true;
  message.className = 'd-none';
  try {
    const res = await apiFetch('/api/tokens', {
      method: 'POST',
      body: JSON.stringify({ serviceId: service.id })
    });

    if (res.status === 201) {
      const token = await res.json();
      showMessage(message, 'success',
        'Token booked: ' + token.tokenCode + ' for ' + token.serviceName + '.', true);
    } else if (res.status === 409) {
      showMessage(message, 'warning', 'You already have an active token for this service today.', true);
    } else if (res.status === 401 || res.status === 403) {
      logout();
    } else {
      showMessage(message, 'danger', 'Could not book the token. Please try again.');
    }
  } catch (err) {
    showMessage(message, 'danger', 'Cannot reach the server. Is the app running?');
  } finally {
    button.disabled = false;
  }
}

districtSelect.addEventListener('change', loadTaluks);
talukSelect.addEventListener('change', loadBranches);

loadDistricts();