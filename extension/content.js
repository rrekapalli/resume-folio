const SENSITIVE = /salary|disability|criminal|veteran|gender|race|ethnicity|authorization|sponsorship|ssn|social security/i;

function visible(el) {
  if (!el || el.disabled || el.type === 'hidden') return false;
  const style = window.getComputedStyle(el);
  return style.display !== 'none' && style.visibility !== 'hidden';
}

function labelFor(el) {
  if (el.labels && el.labels[0]) return el.labels[0].innerText;
  return el.getAttribute('aria-label') || el.placeholder || el.name || el.id || '';
}

function detectFields() {
  return [...document.querySelectorAll('input, textarea, select')]
    .filter(visible)
    .map((el, index) => ({
      index,
      tag: el.tagName.toLowerCase(),
      type: el.type || 'text',
      name: el.name || '',
      id: el.id || '',
      autocomplete: el.autocomplete || '',
      label: labelFor(el),
      sensitive: SENSITIVE.test(labelFor(el) + ' ' + (el.name || '')),
    }));
}

function mapField(field, payload) {
  const hay = `${field.label} ${field.name} ${field.autocomplete} ${field.id}`.toLowerCase();
  if (field.sensitive) return { ...field, mapped: null, reason: 'sensitive' };
  if (hay.includes('email') || field.type === 'email') return { ...field, mapped: 'email', value: payload.email };
  if (hay.includes('phone') || field.type === 'tel') return { ...field, mapped: 'phone', value: payload.phone };
  if (hay.includes('name') || field.autocomplete === 'name') return { ...field, mapped: 'fullName', value: payload.fullName };
  if (hay.includes('city') || hay.includes('location')) return { ...field, mapped: 'location', value: payload.location };
  return { ...field, mapped: null, reason: 'unmapped' };
}

function fillApproved(mappings) {
  const skipped = [];
  const filled = [];
  const fields = [...document.querySelectorAll('input, textarea, select')].filter(visible);
  for (const mapping of mappings) {
    const el = fields[mapping.index];
    if (!el || !mapping.approved || mapping.value == null || mapping.value === '') {
      skipped.push(mapping);
      continue;
    }
    el.focus();
    el.value = mapping.value;
    el.dispatchEvent(new Event('input', { bubbles: true }));
    el.dispatchEvent(new Event('change', { bubbles: true }));
    filled.push(mapping);
  }
  return { filled, skipped, submitted: false };
}

chrome.runtime.onMessage.addListener((message, _sender, sendResponse) => {
  if (message?.type === 'scan') {
    sendResponse({ fields: detectFields() });
  }
  if (message?.type === 'map') {
    sendResponse({ mappings: detectFields().map((field) => mapField(field, message.payload || {})) });
  }
  if (message?.type === 'fill') {
    sendResponse(fillApproved(message.mappings || []));
  }
});
