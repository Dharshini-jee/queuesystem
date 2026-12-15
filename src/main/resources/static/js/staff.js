requireLogin();

const role = getRole();

const branchSelect = document.getElementById('branchSelect');
const serviceSelect = document.getElementById('serviceSelect');
const currentBox = document.getElementById('currentBox');
const waitingBox = document.getElementById('waitingBox');
const waitingCount = document.getElementById('waitingCount');
const noticeList = document.getElementById('noticeList');
const noticeForm = document.getElementById('noticeForm');
const noticeType = document.getElementById('noticeType');
const noticeMessage = document.getElementById('noticeMessage');
const messageBox = document.getElementById('messageBox');
const callNextBtn = document.getElementById('callNextBtn');

const TYPE_BADGE = {
  BUSY: { text: 'Busy', cls: 'bg-warning text-dark' },
  OPEN: { text: 'Open', cls: 'bg-success' },
  CLOSED: { text: 'Closed', cls: 'bg-danger' },
  STOCK: { text: 'Stock', cls: 'bg-info text-dark' },
  INFO: { text: 'Info', cls: 'bg-secondary' }
};

const SUGGESTIONS = {
  BUSY: 'Server is busy. Expect extra waiting time.',
  OPEN: 'We are open today.',
  CLOSED: 'Closed today. Please visit tomorrow.',
  STOCK: 'Stock available: rice, sugar, oil.',
  INFO: ''
};

let lastSuggestion = '';

function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined) node.textContent = text;
  return node;
}

function showMessage(type, text) {
  messageBox.className = 'alert alert-' + type;
  messageBox.textContent = text;
}

function hideMessage() {
  messageBox.className = 'alert d-none';
}

async function call(url, options) {
  const res = await apiFetch(url, options);
  if (res.status === 401) {
    logout();
    return null;
  }
  return res;
}

function fillSelect(select, items, labelFn) {
  select.textContent = '';
  items.forEach(item => {
    const option = document.createElement('option');
    option.value = item.id;
    option.textContent = labelFn(item);
    select.appendChild(option);
  });
}

// ---------- Branches and services ----------

async function loadBranches() {
  const res = await call('/api/staff/branches');
  if (!res) return;
  if (!res.ok) {
    showMessage('danger', 'Could not load branches.');
    return;
  }
  const branches = await res.json();
  if (branches.length === 0) {
    showMessage('warning', 'No branch is assigned to your account. Ask an admin to assign one.');
    return;
  }
  fillSelect(branchSelect, branches, b => b.name + ' (' + b.categoryName + ')');
  await onBranchChange();
}

async function onBranchChange() {
  hideMessage();
  await loadServices();
  await loadNotices();
}

async function loadServices() {
  const res = await call('/api/branches/' + branchSelect.value + '/services');
  if (!res) return;
  if (!res.ok) {
    showMessage('danger', 'Could not load services.');
    return;
  }
  const services = await res.json();
  fillSelect(serviceSelect, services, s => s.name);
  await refreshQueue();
}

// ---------- Queue ----------

async function refreshQueue() {
  const serviceId = serviceSelect.value;
  if (!serviceId) {
    currentBox.textContent = '';
    waitingBox.textContent = '';
    waitingCount.textContent = '0';
    return;
  }
  try {
    const [curRes, waitRes] = await Promise.all([
      call('/api/staff/services/' + serviceId + '/current'),
      call('/api/staff/services/' + serviceId + '/waiting')
    ]);
    if (!curRes || !waitRes) return;

    if (curRes.status === 403 || waitRes.status === 403) {
      showMessage('danger', "You don't have access to this branch.");
      return;
    }
    if (curRes.ok) renderCurrent(await curRes.json());
    if (waitRes.ok) renderWaiting(await waitRes.json());
  } catch (err) {
    showMessage('danger', 'Cannot reach the server. Is the app running?');
  }
}

function renderCurrent(tokens) {
  currentBox.textContent = '';
  if (tokens.length === 0) {
    currentBox.appendChild(el('div', 'text-muted', 'No token is being served right now.'));
    return;
  }
  tokens.forEach(t => {
    const card = el('div', 'current-card');

    const left = el('div');
    left.appendChild(el('div', 'current-code', t.tokenCode));
    left.appendChild(el('div', 'branch-meta', t.serviceName + ' - ' + t.status));
    card.appendChild(left);

    const buttons = el('div', 'd-flex gap-2');

    const done = el('button', 'btn btn-success', 'Complete');
    done.type = 'button';
    done.addEventListener('click', () => doAction('/api/staff/tokens/' + t.id + '/complete', {
      ok: 'Token ' + t.tokenCode + ' completed.',
      conflict: 'This token is not being served.'
    }));
    buttons.appendChild(done);

    if (t.status === 'CALLED') {
      const skip = el('button', 'btn btn-outline-danger', 'Skip');
      skip.type = 'button';
      skip.addEventListener('click', () => doAction('/api/staff/tokens/' + t.id + '/skip', {
        ok: 'Token ' + t.tokenCode + ' skipped.',
        conflict: 'Only a called token can be skipped.'
      }));
      buttons.appendChild(skip);
    }

    card.appendChild(buttons);
    currentBox.appendChild(card);
  });
}

function renderWaiting(tokens) {
  waitingBox.textContent = '';
  waitingCount.textContent = String(tokens.length);
  if (tokens.length === 0) {
    waitingBox.appendChild(el('div', 'text-muted', 'Nobody is waiting.'));
    return;
  }
  tokens.forEach((t, index) => {
    const row = el('div', 'waiting-item');
    row.appendChild(el('span', 'waiting-pos', String(index + 1)));
    row.appendChild(el('span', 'waiting-code', t.tokenCode));
    waitingBox.appendChild(row);
  });
}

async function doAction(path, texts) {
  hideMessage();
  try {
    const res = await call(path, { method: 'POST' });
    if (!res) return;
    if (res.ok) {
      showMessage('success', texts.ok);
    } else if (res.status === 409) {
      showMessage('warning', texts.conflict);
    } else if (res.status === 403) {
      showMessage('danger', "You don't have access to this branch.");
    } else if (res.status === 404) {
      showMessage('warning', texts.notFound || 'Nothing to do.');
    } else {
      showMessage('danger', 'Something went wrong. Please try again.');
    }
  } catch (err) {
    showMessage('danger', 'Cannot reach the server. Is the app running?');
  }
  await refreshQueue();
}

callNextBtn.addEventListener('click', () => {
  if (!serviceSelect.value) return;
  doAction('/api/staff/services/' + serviceSelect.value + '/call-next', {
    ok: 'Next token called.',
    conflict: 'Complete or skip the current token first.',
    notFound: 'No tokens are waiting.'
  });
});

// ---------- Notices ----------

async function loadNotices() {
  noticeList.textContent = '';
  if (!branchSelect.value) return;
  try {
    const res = await call('/api/branches/' + branchSelect.value + '/notices');
    if (!res || !res.ok) return;
    const notices = await res.json();

    if (notices.length === 0) {
      noticeList.appendChild(el('div', 'text-muted', 'No active notices.'));
      return;
    }
    notices.forEach(n => {
      const badge = TYPE_BADGE[n.type] || TYPE_BADGE.INFO;
      const item = el('div', 'notice-item');

      const body = el('div');
      body.appendChild(el('span', 'badge ' + badge.cls + ' me-2', badge.text));
      body.appendChild(document.createTextNode(n.message));
      const until = new Date(n.expiresAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
      body.appendChild(el('div', 'branch-meta', 'Valid until ' + until));
      item.appendChild(body);

      const remove = el('button', 'btn btn-outline-danger btn-sm', 'Remove');
      remove.type = 'button';
      remove.addEventListener('click', () => removeNotice(n.id));
      item.appendChild(remove);

      noticeList.appendChild(item);
    });
  } catch (err) {
    // Notices are optional on this page.
  }
}

async function removeNotice(id) {
  hideMessage();
  const res = await call('/api/staff/notices/' + id, { method: 'DELETE' });
  if (!res) return;
  if (res.ok) {
    showMessage('success', 'Notice removed.');
  } else if (res.status === 403) {
    showMessage('danger', "You don't have access to this branch.");
  } else {
    showMessage('danger', 'Could not remove the notice.');
  }
  await loadNotices();
}

noticeType.addEventListener('change', () => {
  if (noticeMessage.value === '' || noticeMessage.value === lastSuggestion) {
    lastSuggestion = SUGGESTIONS[noticeType.value] || '';
    noticeMessage.value = lastSuggestion;
  }
});

noticeForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  hideMessage();
  if (!branchSelect.value) return;

  try {
    const res = await call('/api/staff/branches/' + branchSelect.value + '/notices', {
      method: 'POST',
      body: JSON.stringify({
        type: noticeType.value,
        message: noticeMessage.value.trim(),
        hours: Number(document.getElementById('noticeHours').value)
      })
    });
    if (!res) return;

    if (res.status === 201) {
      showMessage('success', 'Notice posted. Customers will see it before booking.');
      noticeMessage.value = '';
      lastSuggestion = '';
      await loadNotices();
    } else if (res.status === 400) {
      showMessage('danger', 'Please check the message and hours.');
    } else if (res.status === 403) {
      showMessage('danger', "You don't have access to this branch.");
    } else {
      showMessage('danger', 'Could not post the notice.');
    }
  } catch (err) {
    showMessage('danger', 'Cannot reach the server. Is the app running?');
  }
});

branchSelect.addEventListener('change', onBranchChange);
serviceSelect.addEventListener('change', refreshQueue);

if (role !== 'STAFF' && role !== 'ADMIN') {
  window.location.href = 'home.html';
} else {
  document.getElementById('userName').textContent = getUserName() + ' (' + role + ')';
  loadBranches();
  setInterval(refreshQueue, 8000);
}