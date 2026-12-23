const electionList = document.getElementById('electionList');

async function loadElections() {
  const elections = await api('/api/admin/elections');
  const cards = await Promise.all(elections.map(electionCard));
  electionList.replaceChildren(...cards);
}

async function electionCard(election) {
  const base = '/api/admin/elections/' + election.id;
  const draft = election.status === 'DRAFT';
  const candidates = await api(base + '/candidates');

  const card = el('div', { className: 'card' },
    el('div', { className: 'row between' },
      el('h3', { textContent: election.title }),
      el('span', { className: 'badge', textContent: election.status })),
    el('p', { textContent: election.description || '' }),
    el('p', { className: 'muted', textContent: `Candidates: ${election.candidateCount} | Votes cast: ${election.votesCast}` }));

  candidates.forEach(c => card.append(el('div', { className: 'candidate row between' },
    el('div', {},
      el('strong', { textContent: c.name }),
      el('div', { className: 'muted', textContent: [c.party, c.bio].filter(Boolean).join(' - ') })),
    draft ? el('div', { className: 'row' },
      button('Edit', async () => editCandidate(c), 'secondary'),
      button('Remove', async () => {
        if (!confirm('Remove ' + c.name + '?')) return;
        await api('/api/admin/candidates/' + c.id, 'DELETE');
        await loadElections();
      }, 'danger')) : null)));

  if (draft) {
    card.append(candidateForm(base), el('div', { className: 'row' },
      button('Start election', async () => {
        if (!confirm('Start this election? Candidates cannot be changed afterwards.')) return;
        await api(base + '/start', 'POST');
        await loadElections();
      }),
      button('Edit details', async () => {
        const title = prompt('Title', election.title);
        if (title === null) return;
        const description = prompt('Description', election.description || '');
        if (description === null) return;
        await api(base, 'PUT', { title, description });
        await loadElections();
      }, 'secondary'),
      button('Delete', async () => {
        if (!confirm('Delete this draft election?')) return;
        await api(base, 'DELETE');
        await loadElections();
      }, 'danger')));
  }

  if (election.status === 'ACTIVE') {
    card.append(button('Close election and publish results', async () => {
      if (!confirm('Close this election? It cannot be reopened.')) return;
      await api(base + '/close', 'POST');
      await loadElections();
      notify('Election closed. Results are published.');
    }, 'danger'));
  }
  return card;
}

function candidateForm(base) {
  const name = el('input', { required: true, maxLength: 100 });
  const party = el('input', { maxLength: 100 });
  const bio = el('textarea', { maxLength: 1000 });
  const form = el('form', { className: 'candidate' },
    el('label', {}, 'Candidate name', name),
    el('label', {}, 'Party or group', party),
    el('label', {}, 'Profile', bio),
    el('button', { type: 'submit', className: 'secondary', textContent: 'Add candidate' }));
  form.onsubmit = event => {
    event.preventDefault();
    run(async () => {
      await api(base + '/candidates', 'POST', { name: name.value, party: party.value, bio: bio.value });
      await loadElections();
    });
  };
  return form;
}

async function editCandidate(candidate) {
  const name = prompt('Name', candidate.name);
  if (name === null) return;
  const party = prompt('Party or group', candidate.party || '');
  if (party === null) return;
  const bio = prompt('Profile', candidate.bio || '');
  if (bio === null) return;
  await api('/api/admin/candidates/' + candidate.id, 'PUT', { name, party, bio });
  await loadElections();
}

async function loadVoters() {
  const voters = await api('/api/admin/voters');
  const card = el('div', { className: 'card' }, el('h2', { textContent: 'Voters' }));
  if (!voters.length) card.append(el('p', { textContent: 'No voters have registered yet.' }));

  voters.forEach(v => card.append(el('div', { className: 'candidate row between' },
    el('div', {},
      el('strong', { textContent: v.fullName }),
      el('div', { className: 'muted', textContent: v.email + (v.approved ? ' - approved' : ' - not approved') })),
    el('div', { className: 'row' },
      button(v.approved ? 'Block' : 'Approve', async () => {
        await api(`/api/admin/voters/${v.id}/approval`, 'PUT', { approved: !v.approved });
        await loadVoters();
      }, v.approved ? 'secondary' : ''),
      button('Delete', async () => {
        if (!confirm('Delete ' + v.fullName + '?')) return;
        await api('/api/admin/voters/' + v.id, 'DELETE');
        await loadVoters();
      }, 'danger')))));

  document.getElementById('voters').replaceChildren(card);
}

document.getElementById('electionForm').onsubmit = event => {
  event.preventDefault();
  const form = event.target;
  run(async () => {
    await api('/api/admin/elections', 'POST', Object.fromEntries(new FormData(form)));
    form.reset();
    await loadElections();
  });
};

run(async () => {
  await requireRole('ADMIN');
  setupTabs({
    elections: loadElections,
    voters: loadVoters,
    results: () => showResults(document.getElementById('results'))
  });
});
