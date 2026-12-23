let approved = false;

async function loadElections() {
  const elections = await api('/api/voter/elections');
  const section = document.getElementById('elections');
  if (!elections.length) {
    section.replaceChildren(el('div', { className: 'card', textContent: 'There are no active elections.' }));
    return;
  }
  const cards = await Promise.all(elections.map(async election => {
    const candidates = await api(`/api/voter/elections/${election.id}/candidates`);
    const canVote = approved && !election.hasVoted;

    return el('div', { className: 'card' },
      el('div', { className: 'row between' },
        el('h3', { textContent: election.title }),
        el('span', { className: 'badge', textContent: election.hasVoted ? 'You have voted' : 'Not voted' })),
      el('p', { textContent: election.description || '' }),
      ...candidates.map(c => el('div', { className: 'candidate row between' },
        el('div', {},
          el('strong', { textContent: c.name }),
          el('div', { className: 'muted', textContent: c.party || '' }),
          el('div', { textContent: c.bio || '' })),
        canVote ? button('Vote', async () => {
          if (!confirm(`Vote for ${c.name}? You cannot change your vote.`)) return;
          await api(`/api/voter/elections/${election.id}/vote`, 'POST', { candidateId: c.id });
          notify('Your vote has been recorded.');
          await loadElections();
        }) : null)));
  }));
  section.replaceChildren(...cards);
}

run(async () => {
  const user = await requireRole('VOTER');
  approved = user.approved;
  document.getElementById('pending').hidden = approved;
  setupTabs({
    elections: loadElections,
    results: () => showResults(document.getElementById('results'))
  });
});
