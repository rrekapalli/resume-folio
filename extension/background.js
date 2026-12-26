chrome.sidePanel.setPanelBehavior({ openPanelOnActionClick: true }).catch(() => {});

chrome.runtime.onMessage.addListener((message, _sender, sendResponse) => {
  if (message?.type === 'pair') {
    pair(message.apiBase, message.code).then(sendResponse);
    return true;
  }
  if (message?.type === 'fillPayload') {
    fillPayload(message.commitId).then(sendResponse);
    return true;
  }
  return false;
});

async function pair(apiBase, code) {
  const res = await fetch(`${apiBase}/v1/extension/complete`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ code, label: 'Chrome' }),
  });
  const body = await res.json();
  if (!res.ok) {
    return { ok: false, error: body.error || 'Pairing failed' };
  }
  await chrome.storage.local.set({ apiBase, token: body.token, installationId: body.installationId });
  return { ok: true };
}

async function fillPayload(commitId) {
  const stored = await chrome.storage.local.get(['apiBase', 'token']);
  if (!stored.token) {
    return { ok: false, error: 'Pair the extension first' };
  }
  const url = new URL(`${stored.apiBase}/v1/extension/fill`);
  if (commitId) url.searchParams.set('commitId', commitId);
  const res = await fetch(url, { headers: { Authorization: `Bearer ${stored.token}` } });
  const body = await res.json();
  if (!res.ok) {
    return { ok: false, error: body.error || 'Token revoked or expired' };
  }
  return { ok: true, payload: body };
}
