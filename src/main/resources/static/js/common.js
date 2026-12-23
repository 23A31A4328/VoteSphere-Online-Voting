// Shared helpers. All text goes in through textContent, so user input is never run as HTML.

async function api(path, method = 'GET', body) {
  const headers = {};
  if (method !== 'GET') {
    const csrf = await (await fetch('/api/auth/csrf')).json();
    headers[csrf.headerName] = csrf.token;
  }
  if (body) headers['Content-Type'] = 'application/json';

  const response = await fetch(path, { method, headers, body: body ? JSON.stringify(body) : undefined });
  const text = await response.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch (e) { /* not JSON */ }

  if (!response.ok) {
    // Session expired: go back to the login page
    if (response.status === 401 && path !== '/api/auth/login') location.href = '/index.html';
    throw new Error((data && data.message) || 'Request failed (' + response.status + ')');
  }
  return data;
}

function el(tag, props = {}, ...children) {
  const node = Object.assign(document.createElement(tag), props);
  node.append(...children.filter(child => child !== null && child !== undefined));
  return node;
}

function button(text, onClick, className = '') {
  return el('button', { type: 'button', textContent: text, className, onclick: () => run(onClick) });
}

let messageTimer;
function notify(text, isError = false) {
  const box = document.getElementById('message');
  box.textContent = text;
  box.className = isError ? 'error' : '';
  box.hidden = false;
  clearTimeout(messageTimer);
  messageTimer = setTimeout(() => { box.hidden = true; }, 4000);
}

// Run an action and show any error to the user
async function run(action) {
  try { await action(); } catch (e) { notify(e.message, true); }
}

// Check the role, fill the header and wire up logout
async function requireRole(role) {
  const user = await api('/api/auth/me');
  if (user.role !== role) {
    location.href = '/index.html';
    throw new Error('Wrong role');
  }
  document.getElementById('who').textContent = user.fullName;
  document.getElementById('logout').onclick = () => run(async () => {
    await api('/api/auth/logout', 'POST');
    location.href = '/index.html';
  });
  return user;
}

// Published results, used by both dashboards
async function showResults(container) {
  const published = await api('/api/results');
  if (!published.length) {
    container.replaceChildren(el('div', { className: 'card', textContent: 'No results published yet.' }));
    return;
  }
  const cards = await Promise.all(published.map(async summary => {
    const result = await api('/api/results/' + summary.electionId);
    let outcome = 'No votes were cast.';
    if (result.winners.length === 1) outcome = 'Winner: ' + result.winners[0];
    if (result.winners.length > 1) outcome = 'Tie: ' + result.winners.join(', ');

    return el('div', { className: 'card' },
      el('h3', { textContent: result.title }),
      el('p', { textContent: outcome }),
      el('p', { className: 'muted', textContent: 'Total votes: ' + result.totalVotes }),
      ...result.candidates.map(c => {
        const fill = el('span');
        fill.style.width = c.percentage + '%';
        return el('div', { className: 'candidate' },
          el('div', { textContent: `${c.name}${c.party ? ' (' + c.party + ')' : ''}: ${c.votes} votes, ${c.percentage}%` }),
          el('div', { className: 'bar' }, fill));
      }));
  }));
  container.replaceChildren(...cards);
}

// Buttons with data-tab show the section with the same id and load it
function setupTabs(loaders) {
  const tabs = document.querySelectorAll('[data-tab]');
  const open = name => {
    tabs.forEach(tab => {
      const active = tab.dataset.tab === name;
      tab.className = active ? '' : 'secondary';
      document.getElementById(tab.dataset.tab).hidden = !active;
    });
    run(loaders[name]);
  };
  tabs.forEach(tab => { tab.onclick = () => open(tab.dataset.tab); });
  open(tabs[0].dataset.tab);
}
