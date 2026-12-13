function saveAuth(data) {
  localStorage.setItem('token', data.token);
  localStorage.setItem('name', data.name);
  localStorage.setItem('email', data.email);
  localStorage.setItem('role', data.role);
}

function getToken() {
  return localStorage.getItem('token');
}

function getUserName() {
  return localStorage.getItem('name');
}

function getRole() {
  return localStorage.getItem('role');
}

function logout() {
  localStorage.clear();
  window.location.href = 'index.html';
}

function requireLogin() {
  if (!getToken()) {
    window.location.href = 'index.html';
  }
}

async function apiFetch(url, options = {}) {
  const headers = Object.assign({ 'Content-Type': 'application/json' }, options.headers || {});
  const token = getToken();
  if (token) {
    headers['Authorization'] = 'Bearer ' + token;
  }
  return fetch(url, Object.assign({}, options, { headers: headers }));
}