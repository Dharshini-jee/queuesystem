requireLogin();

document.getElementById('userName').textContent = getUserName();
if (getRole() === 'STAFF' || getRole() === 'ADMIN') {
  document.getElementById('staffLink').classList.remove('d-none');
}

const ICONS = {
  'building-hospital': 'bi-hospital',
  'building-bank': 'bi-bank',
  'shopping-cart': 'bi-basket',
  'device-desktop': 'bi-pc-display',
  'building-community': 'bi-buildings'
};

const COLORS = ['#fde8e8', '#e3f0ff', '#e6f6e9', '#efe8fb', '#fff4d6', '#e0f5f7'];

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

async function loadCategories() {
  const grid = document.getElementById('categoryGrid');
  try {
    const res = await fetch('/api/categories');
    if (!res.ok) {
      showError('Could not load services. Please try again.');
      return;
    }
    const categories = await res.json();

    categories.forEach((c, index) => {
      const col = el('div', 'col-6 col-md-4 col-lg-3');

      const link = el('a', 'category-card');
      link.href = 'branches.html?category=' + c.id + '&name=' + encodeURIComponent(c.name);
      link.style.background = COLORS[index % COLORS.length];

      const icon = el('i', 'bi ' + (ICONS[c.icon] || 'bi-grid') + ' category-icon');
      const label = el('div', 'category-name', c.name);

      link.appendChild(icon);
      link.appendChild(label);
      col.appendChild(link);
      grid.appendChild(col);
    });
  } catch (err) {
    showError('Cannot reach the server. Is the app running?');
  }
}

async function loadActiveToken() {
  try {
    const res = await apiFetch('/api/tokens/my');
    if (res.status === 401 || res.status === 403) {
      logout();
      return;
    }
    if (!res.ok) return;

    const tokens = await res.json();
    const active = tokens.find(t => ['WAITING', 'CALLED', 'SERVING'].includes(t.status));
    if (!active) return;

    const sres = await apiFetch('/api/tokens/' + active.id + '/status');
    if (!sres.ok) return;
    const s = await sres.json();

    const box = document.getElementById('activeToken');
    box.className = 'active-token';
    box.textContent = '';
    box.style.cursor = 'pointer';
    box.addEventListener('click', () => { window.location.href = 'my-token.html'; });


    const left = el('div');
    left.appendChild(el('div', 'active-label', 'Your active token'));
    left.appendChild(el('div', 'active-code', s.tokenCode));
    left.appendChild(el('div', 'active-sub', active.serviceName + ' - ' + active.branchName));

    const right = el('div', 'text-end');
    if (s.status === 'CALLED' || s.status === 'SERVING') {
      right.appendChild(el('div', 'active-turn', "It's your turn!"));
      right.appendChild(el('div', 'active-sub', 'Please go to the counter'));
    } else {
      right.appendChild(el('div', 'active-wait', s.estimatedWaitMinutes + ' min'));
      right.appendChild(el('div', 'active-sub', 'Position ' + s.position + ' | Now serving ' + s.nowServing));
    }

    box.appendChild(left);
    box.appendChild(right);
  } catch (err) {
    // The banner is optional, so ignore errors here.
  }
}

loadCategories();
loadActiveToken();