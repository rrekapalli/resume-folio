const status = document.getElementById('status');
let mappings = [];

document.getElementById('pair').onclick = async () => {
  const result = await chrome.runtime.sendMessage({
    type: 'pair',
    apiBase: document.getElementById('apiBase').value.replace(/\/$/, ''),
    code: document.getElementById('code').value.trim(),
  });
  status.textContent = result.ok ? 'Paired' : result.error;
};

document.getElementById('scan').onclick = async () => {
  const payloadResult = await chrome.runtime.sendMessage({
    type: 'fillPayload',
    commitId: document.getElementById('commitId').value.trim(),
  });
  if (!payloadResult.ok) {
    status.textContent = payloadResult.error;
    return;
  }
  const [tab] = await chrome.tabs.query({ active: true, currentWindow: true });
  const mapped = await chrome.tabs.sendMessage(tab.id, { type: 'map', payload: payloadResult.payload });
  mappings = (mapped.mappings || []).map((row) => ({ ...row, approved: !!row.mapped && !row.sensitive }));
  document.getElementById('fields').innerHTML = mappings.map((row, i) =>
    `<label><input type="checkbox" data-i="${i}" ${row.approved ? 'checked' : ''} ${row.sensitive ? 'disabled' : ''}/> ${row.label || row.name} → ${row.mapped || row.reason}</label>`
  ).join('');
  document.querySelectorAll('#fields input').forEach((box) => {
    box.onchange = () => { mappings[Number(box.dataset.i)].approved = box.checked; };
  });
};

document.getElementById('fill').onclick = async () => {
  const [tab] = await chrome.tabs.query({ active: true, currentWindow: true });
  const result = await chrome.tabs.sendMessage(tab.id, { type: 'fill', mappings });
  status.textContent = `Filled ${result.filled.length}. Skipped ${result.skipped.length}. Submitted: ${result.submitted}`;
};
