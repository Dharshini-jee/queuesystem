requireLogin();

document.getElementById('userName').textContent = getUserName();

const tokenList = document.getElementById('tokenList');
const errorBox = document.getElementById('errorBox');
const messageBox = document.getElementById('messageBox');

const STATUS_LABEL = {
  WAITING: { text: 'Waiting', cls: 'bg-primary' },
  CALLED: { text: 'Your turn', cls: 'bg-success' },
  SERVING: { text: 'Being served', cls: 'bg-success' },
  COMPLETED: { text: 'Completed', cls: 'bg-secondary' },
  CANCELLED: { text: 'Cancelled', cls: 'bg-dark' },
  EXPIRED: { text: 'Expired', cls: 'bg-warning text-dark' }
};

function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined) node.textContent = text;
  return node;
}

function showError(text) {
  errorBox.textContent = text;
  errorBox.classList.remove('d-none');
}

function clearError() {
  errorBox.classList.add('d-none');
}

function showMessage(type, text) {
  messageBox.className = 'alert alert-' + type;
  messageBox.textContent = text;
}

function stat(label, value) {
  const box = el('div', 'stat');
  box.appendChild(el('div', 'stat-value', value));
  box.appendChild(el('div', 'stat-label', label));
  return box;
}

async function loadTokens() {
  try {
    const res = await apiFetch('/api/tokens/my');
    if (res.status === 401 || res.status === 403) {
      logout();
      return;
    }
    if (!res.ok) {
      showError('Could not load your tokens.');
      return;
    }
    clearError();
    const tokens = await res.json();

    // Fetch the live status of every active token
    const cards = [];
    for (const t of tokens) {
      let status = null;
      if (['WAITING', 'CALLED', 'SERVING'].includes(t.status)) {
        const sres = await apiFetch('/api/tokens/' + t.id + '/status');
        if (sres.ok) {
          status = await sres.json();
        }
      }
      cards.push({ token: t, status: status });
    }

    render(cards);
    document.getElementById('updatedAt').textContent =
      'Updated ' + new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
  } catch (err) {
    showError('Cannot reach the server. Is the app running?');
  }
}

function render(cards) {
  tokenList.textContent = '';

  if (cards.length === 0) {
    const empty = el('div', 'empty-state');
    empty.appendChild(el('i', 'bi bi-ticket-perforated empty-icon'));
    empty.appendChild(el('p', 'mb-3', "You don't have any tokens today."));
    const link = el('a', 'btn btn-primary', 'Book a token');
    link.href = 'home.html';
    empty.appendChild(link);
    tokenList.appendChild(empty);
    return;
  }

  cards.forEach(({ token, status }) => {
    const label = STATUS_LABEL[token.status] || { text: token.status, cls: 'bg-secondary' };
    const active = ['WAITING', 'CALLED', 'SERVING'].includes(token.status);

    const card = el('div', 'token-card' + (active ? ' token-active' : ''));

    const top = el('div', 'd-flex justify-content-between align-items-start');
    const left = el('div');
    left.appendChild(el('div', 'token-code', token.tokenCode));
    left.appendChild(el('div', 'branch-meta', token.serviceName + ' - ' + token.branchName));
    top.appendChild(left);
    top.appendChild(el('span', 'badge ' + label.cls, label.text));
    card.appendChild(top);

    if (status && token.status === 'WAITING') {
      const row = el('div', 'stat-row');
      row.appendChild(stat('Position', String(status.position)));
      row.appendChild(stat('People ahead', String(status.peopleAhead)));
      row.appendChild(stat('Est. wait', status.estimatedWaitMinutes + ' min'));
      row.appendChild(stat('Now serving', status.nowServing));
      card.appendChild(row);
    } else if (status && (token.status === 'CALLED' || token.status === 'SERVING')) {
      card.appendChild(el('div', 'turn-banner', "It's your turn! Please go to the counter."));
    }

    if (token.status === 'WAITING') {
      const button = el('button', 'btn btn-outline-danger btn-sm mt-3', 'Cancel token');
      button.type = 'button';
      button.addEventListener('click', () => cancelToken(token, button));
      card.appendChild(button);
    }

    tokenList.appendChild(card);
  });
}

async function cancelToken(token, button) {
  if (!window.confirm('Cancel token ' + token.tokenCode + '?')) {
    return;
  }
  button.disabled = true;
  try {
    const res = await apiFetch('/api/tokens/' + token.id, { method: 'DELETE' });
    if (res.ok) {
      showMessage('success', 'Token ' + token.tokenCode + ' was cancelled.');
    } else if (res.status === 409) {
      showMessage('warning', 'This token can no longer be cancelled.');
    } else {
      showMessage('danger', 'Could not cancel the token.');
    }
  } catch (err) {
    showMessage('danger', 'Cannot reach the server.');
  }
  await loadTokens();
}

loadTokens();
setInterval(loadTokens, 10000);