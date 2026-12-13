const loginForm = document.getElementById('loginForm');
const registerForm = document.getElementById('registerForm');
const tabLogin = document.getElementById('tabLogin');
const tabRegister = document.getElementById('tabRegister');
const messageBox = document.getElementById('message');

if (getToken()) {
  window.location.href = 'home.html';
}

function showMessage(text, type) {
  messageBox.textContent = text;
  messageBox.className = 'alert alert-' + type;
}

function hideMessage() {
  messageBox.className = 'alert d-none';
}

function switchTab(tab) {
  hideMessage();
  const isLogin = tab === 'login';
  loginForm.classList.toggle('d-none', !isLogin);
  registerForm.classList.toggle('d-none', isLogin);
  tabLogin.classList.toggle('active', isLogin);
  tabRegister.classList.toggle('active', !isLogin);
}

tabLogin.addEventListener('click', () => switchTab('login'));
tabRegister.addEventListener('click', () => switchTab('register'));

async function login(email, password) {
  const res = await fetch('/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email: email, password: password })
  });

  if (res.ok) {
    const data = await res.json();
    saveAuth(data);
    window.location.href = 'home.html';
  } else if (res.status === 401) {
    showMessage('Invalid email or password.', 'danger');
  } else {
    showMessage('Login failed. Please try again.', 'danger');
  }
}

loginForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  hideMessage();
  try {
    await login(
      document.getElementById('loginEmail').value.trim(),
      document.getElementById('loginPassword').value
    );
  } catch (err) {
    showMessage('Cannot reach the server. Is the app running?', 'danger');
  }
});

registerForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  hideMessage();

  const email = document.getElementById('regEmail').value.trim();
  const password = document.getElementById('regPassword').value;

  try {
    const res = await fetch('/api/auth/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        name: document.getElementById('regName').value.trim(),
        email: email,
        phone: document.getElementById('regPhone').value.trim(),
        password: password
      })
    });

    if (res.status === 201) {
      await login(email, password);
    } else if (res.status === 409) {
      showMessage('This email is already registered. Please login.', 'warning');
    } else if (res.status === 400) {
      showMessage('Please check your details and try again.', 'danger');
    } else {
      showMessage('Registration failed. Please try again.', 'danger');
    }
  } catch (err) {
    showMessage('Cannot reach the server. Is the app running?', 'danger');
  }
});