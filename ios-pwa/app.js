(function () {
  'use strict';

  const FC = window.FieldCalculations;
  const STORAGE_KEY = 'boletim_de_campo_ios_state_v1';

  const DEFAULT_CODES = [
    { id: 1, code: 'PC', label: '', category: 'apoio', sortOrder: 1 },
    { id: 2, code: 'FF', label: '', category: 'parada', sortOrder: 2 },
    { id: 3, code: 'HP', label: '', category: 'parada', sortOrder: 3 },
    { id: 4, code: 'HT', label: '', category: 'producao', sortOrder: 4 },
    { id: 5, code: 'AV', label: '', category: 'apoio', sortOrder: 5 },
    { id: 6, code: 'HI', label: '', category: 'apoio', sortOrder: 6 }
  ];

  const DEFAULT_SBS = [
    { id: 1, code: 'PPF-3', label: '', sortOrder: 1 }
  ];

  function createEmptyDrafts() {
    return {
      timeEntry: { code: '', description: '', startTime: '', endTime: '' },
      production: { sb: '', kmInitialDigits: '', kmFinalDigits: '' },
      frontal: {
        vmKmInitialDigits: '',
        vmKmFinalDigits: '',
        socariaKmInitialDigits: '',
        socariaKmFinalDigits: '',
        obs: ''
      }
    };
  }

  function loadPersistedData() {
    try {
      const raw = window.localStorage.getItem(STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        return {
          theme: parsed.theme === 'dark' ? 'dark' : 'light',
          nextId: Number(parsed.nextId) || 100,
          codes: Array.isArray(parsed.codes) && parsed.codes.length > 0 ? parsed.codes : DEFAULT_CODES.map((c) => ({ ...c })),
          sbs: Array.isArray(parsed.sbs) ? parsed.sbs : DEFAULT_SBS.map((s) => ({ ...s })),
          entries: Array.isArray(parsed.entries) ? parsed.entries : [],
          productions: Array.isArray(parsed.productions) ? parsed.productions : [],
          frontals: Array.isArray(parsed.frontals) ? parsed.frontals : [],
          drafts: {
            ...createEmptyDrafts(),
            ...(parsed.drafts || {}),
            timeEntry: { ...createEmptyDrafts().timeEntry, ...(parsed.drafts?.timeEntry || {}) },
            production: { ...createEmptyDrafts().production, ...(parsed.drafts?.production || {}) },
            frontal: { ...createEmptyDrafts().frontal, ...(parsed.drafts?.frontal || {}) }
          }
        };
      }
    } catch (_) {
      // Fallback to defaults if storage is unavailable or corrupted
    }
    return {
      theme: 'light',
      nextId: 100,
      codes: DEFAULT_CODES.map((c) => ({ ...c })),
      sbs: DEFAULT_SBS.map((s) => ({ ...s })),
      entries: [],
      productions: [],
      frontals: [],
      drafts: createEmptyDrafts()
    };
  }

  const store = loadPersistedData();

  function saveStore() {
    try {
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(store));
    } catch (_) {
      // Ignore storage quota errors gracefully
    }
  }

  function allocId() {
    store.nextId += 1;
    return store.nextId;
  }

  const ui = {
    tab: 'sheet', // 'sheet' | 'frontal' | 'history' | 'codes'
    selectedDateIso: FC.todayDateIso(),
    codesSubTab: 'codes', // 'codes' | 'sbs'
    editingEntry: null,
    editEntryForm: { code: '', description: '', startTime: '', endTime: '' },
    editingProduction: null,
    editProductionForm: { sb: '', kmInitialDigits: '', kmFinalDigits: '' },
    editingFrontal: null,
    editFrontalForm: {
      vmKmInitialDigits: '',
      vmKmFinalDigits: '',
      socariaKmInitialDigits: '',
      socariaKmFinalDigits: '',
      obs: ''
    },
    attemptedTimeSubmit: false,
    attemptedProdSubmit: false,
    attemptedFrontalSubmit: false,
    snackbarTimer: null,
    undoHandler: null
  };

  // DOM References
  const mainEl = document.getElementById('mainContent');
  const shareBtn = document.getElementById('shareProductionBtn');
  const themeBtn = document.getElementById('themeToggleBtn');
  const themeIconEl = document.getElementById('themeToggleIcon');
  const themeLabelEl = document.getElementById('themeToggleLabel');
  const themeColorMeta = document.getElementById('themeColorMeta');
  const appleStatusBarMeta = document.getElementById('appleStatusBarMeta');
  const codesFab = document.getElementById('codesFab');
  const modalBackdrop = document.getElementById('modalBackdrop');
  const snackbarEl = document.getElementById('snackbar');
  const snackbarTextEl = document.getElementById('snackbarText');
  const snackbarActionEl = document.getElementById('snackbarAction');
  const navButtons = Array.from(document.querySelectorAll('.nav-item'));

  function escapeHtml(str) {
    return String(str ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function sunIconSvg() {
    return `<svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="4"></circle><line x1="12" y1="2" x2="12" y2="4"></line><line x1="12" y1="20" x2="12" y2="22"></line><line x1="4.93" y1="4.93" x2="6.34" y2="6.34"></line><line x1="17.66" y1="17.66" x2="19.07" y2="19.07"></line><line x1="2" y1="12" x2="4" y2="12"></line><line x1="20" y1="12" x2="22" y2="12"></line><line x1="6.34" y1="17.66" x2="4.93" y2="19.07"></line><line x1="19.07" y1="4.93" x2="17.66" y2="6.34"></line></svg>`;
  }

  function moonIconSvg() {
    return `<svg viewBox="0 0 24 24" width="17" height="17" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"></path></svg>`;
  }

  function clockIconSvg(size = 15) {
    return `<svg viewBox="0 0 24 24" width="${size}" height="${size}" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"></circle><polyline points="12 7 12 12 15.5 14"></polyline></svg>`;
  }

  function applyTheme() {
    const isDark = store.theme === 'dark';
    document.documentElement.setAttribute('data-theme', isDark ? 'dark' : 'light');
    themeBtn.setAttribute('aria-checked', String(isDark));
    themeIconEl.innerHTML = isDark ? sunIconSvg() : moonIconSvg();
    themeLabelEl.textContent = isDark ? 'Claro' : 'Escuro';
    if (themeColorMeta) themeColorMeta.setAttribute('content', isDark ? '#171A21' : '#FFFFFF');
    if (appleStatusBarMeta) appleStatusBarMeta.setAttribute('content', isDark ? 'black-translucent' : 'default');
  }

  function showSnackbar(message, undoCallback) {
    if (ui.snackbarTimer) clearTimeout(ui.snackbarTimer);
    snackbarTextEl.textContent = message;
    ui.undoHandler = undoCallback || null;
    if (undoCallback) {
      snackbarActionEl.classList.remove('hidden');
    } else {
      snackbarActionEl.classList.add('hidden');
    }
    snackbarEl.classList.remove('hidden');
    ui.snackbarTimer = setTimeout(() => {
      snackbarEl.classList.add('hidden');
      ui.undoHandler = null;
    }, 3600);
  }

  snackbarActionEl.addEventListener('click', () => {
    if (ui.undoHandler) {
      const fn = ui.undoHandler;
      ui.undoHandler = null;
      snackbarEl.classList.add('hidden');
      fn();
    }
  });

  function clearAllEdits() {
    ui.editingEntry = null;
    ui.editingProduction = null;
    ui.editingFrontal = null;
    ui.attemptedTimeSubmit = false;
    ui.attemptedProdSubmit = false;
    ui.attemptedFrontalSubmit = false;
  }

  function getSortedCodes() {
    return [...store.codes].sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0));
  }

  function getSortedSbs() {
    return [...store.sbs].sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0));
  }

  function getEntriesForDate(dateIso) {
    return store.entries
      .filter((e) => e.dateIso === dateIso)
      .sort((a, b) => (a.createdAt || 0) - (b.createdAt || 0));
  }

  function getProductionsForDate(dateIso) {
    return store.productions
      .filter((p) => p.dateIso === dateIso)
      .sort((a, b) => (a.createdAt || 0) - (b.createdAt || 0));
  }

  function getFrontalsForDate(dateIso) {
    return store.frontals
      .filter((f) => f.dateIso === dateIso)
      .sort((a, b) => (a.createdAt || 0) - (b.createdAt || 0));
  }

  function isTimeDraftEmpty(d) {
    return !d.code && !d.description && !d.startTime && !d.endTime;
  }

  function ensureStartTimePrefill(entries) {
    if (ui.editingEntry) return;
    const last = entries[entries.length - 1];
    if (last && isTimeDraftEmpty(store.drafts.timeEntry)) {
      store.drafts.timeEntry.startTime = FC.formatMinutesAsClock(last.endMinutes);
      saveStore();
    }
  }

  function getActiveTimeForm() {
    return ui.editingEntry ? ui.editEntryForm : store.drafts.timeEntry;
  }

  function getActiveProdForm() {
    return ui.editingProduction ? ui.editProductionForm : store.drafts.production;
  }

  function getActiveFrontalForm() {
    return ui.editingFrontal ? ui.editFrontalForm : store.drafts.frontal;
  }

  function getLiveEntriesForSummary(dateIso) {
    const saved = getEntriesForDate(dateIso);
    if (ui.editingEntry) return saved;
    const draftEntry = FC.draftToDailyEntryOrNull(dateIso, store.drafts.timeEntry, store.codes);
    return draftEntry ? [...saved, draftEntry] : saved;
  }

  function copyToClipboard(text) {
    if (navigator.clipboard && window.isSecureContext) {
      return navigator.clipboard.writeText(text).catch(() => fallbackCopy(text));
    }
    return fallbackCopy(text);
  }

  function fallbackCopy(text) {
    return new Promise((resolve) => {
      const ta = document.createElement('textarea');
      ta.value = text;
      ta.setAttribute('readonly', '');
      ta.style.position = 'fixed';
      ta.style.top = '-9999px';
      document.body.appendChild(ta);
      ta.focus();
      ta.select();
      try {
        document.execCommand('copy');
      } catch (_) {
        // Ignore
      }
      document.body.removeChild(ta);
      resolve();
    });
  }

  // Top Bar Listeners
  themeBtn.addEventListener('click', () => {
    store.theme = store.theme === 'dark' ? 'light' : 'dark';
    saveStore();
    applyTheme();
  });

  shareBtn.addEventListener('click', () => {
    const dateIso = ui.selectedDateIso;
    const entriesToShare = getLiveEntriesForSummary(dateIso);
    const productions = getProductionsForDate(dateIso);
    const totalKm = FC.round3(productions.reduce((acc, p) => acc + (p.kmTotal || 0), 0));
    const report = FC.formatProductionShareText(dateIso, entriesToShare, productions, totalKm);
    copyToClipboard(report).then(() => {
      showSnackbar('Informações da produção copiadas!');
    });
  });

  codesFab.addEventListener('click', () => {
    if (ui.codesSubTab === 'codes') {
      openCodeModal(null);
    } else {
      openSbModal(null);
    }
  });

  navButtons.forEach((btn) => {
    btn.addEventListener('click', () => {
      const target = btn.getAttribute('data-tab');
      if (target && target !== ui.tab) {
        ui.tab = target;
        render();
        window.scrollTo({ top: 0, behavior: 'instant' });
      }
    });
  });

  function updateChromeVisibility() {
    navButtons.forEach((btn) => {
      btn.classList.toggle('active', btn.getAttribute('data-tab') === ui.tab);
    });
    shareBtn.classList.toggle('hidden', ui.tab !== 'sheet');
    codesFab.classList.toggle('hidden', ui.tab !== 'codes');
  }

  // =========================================================================
  // RENDER ROOT
  // =========================================================================
  function render() {
    updateChromeVisibility();
    if (ui.tab === 'sheet') {
      renderSheetTab();
    } else if (ui.tab === 'frontal') {
      renderFrontalTab();
    } else if (ui.tab === 'history') {
      renderHistoryTab();
    } else {
      renderCodesTab();
    }
  }

  // =========================================================================
  // TAB 1: FOLHA
  // =========================================================================
  function buildTimeSummaryInnerHtml(dateIso) {
    const liveEntries = getLiveEntriesForSummary(dateIso);
    const summaries = FC.summarizeByCode(liveEntries);
    const totalMins = liveEntries.reduce((acc, e) => acc + e.durationMinutes, 0);

    if (summaries.length === 0) {
      return `
        <div class="summary-header">RESUMO DOS TEMPOS</div>
        <div class="summary-empty">Adicione lançamentos para calcular o resumo automaticamente.</div>
      `;
    }

    const padded = summaries.length % 2 === 1 ? [...summaries, null] : summaries;
    const cells = padded
      .map((item) => {
        if (!item) return `<div class="summary-time-cell">&nbsp;</div>`;
        return `<div class="summary-time-cell">${escapeHtml(item.code)}: ${FC.formatDurationAsClock(item.totalMinutes)}</div>`;
      })
      .join('');

    return `
      <div class="summary-header">RESUMO DOS TEMPOS</div>
      <div class="summary-time-grid">${cells}</div>
      <div class="summary-footer-row">
        <span>Tempo total apontado</span>
        <span class="val">${FC.formatDurationAsClock(totalMins)}</span>
      </div>
    `;
  }

  function computeTimeInputState() {
    const form = getActiveTimeForm();
    const startMin = FC.parseClockInput(form.startTime);
    const endMin = FC.parseClockInput(form.endTime);
    const dur = startMin !== null && endMin !== null ? FC.calculateDuration(startMin, endMin) : null;

    const startInvalid = form.startTime.trim() !== '' && startMin === null && (ui.attemptedTimeSubmit || form.startTime.length >= 4);
    const endInvalid = form.endTime.trim() !== '' && endMin === null && (ui.attemptedTimeSubmit || form.endTime.length >= 4);

    let error = null;
    if (ui.attemptedTimeSubmit && !form.code.trim()) {
      error = 'Selecione um código antes de salvar.';
    } else if (startInvalid || endInvalid) {
      error = 'Use o formato HH:mm (ex: 08:15).';
    } else if (ui.attemptedTimeSubmit && startMin === null) {
      error = 'Informe o horário início.';
    } else if (ui.attemptedTimeSubmit && startMin !== null && endMin === null) {
      error = 'Horário final obrigatório para o cálculo.';
    } else if (startMin !== null && endMin !== null && startMin === endMin) {
      error = 'Horário final não pode ser igual ao inicial.';
    }

    return { form, startMin, endMin, dur, error };
  }

  function updateLiveTimeDom() {
    const { dur, error } = computeTimeInputState();
    const totalEl = document.getElementById('liveTimeTotal');
    const errEl = document.getElementById('timeErrorBanner');
    const summaryEl = document.getElementById('timeSummaryCard');
    if (totalEl) {
      totalEl.innerHTML = dur
        ? `${FC.formatDurationCompact(dur.minutes)}${dur.crossesMidnight ? '<span class="next-day-badge">+1 dia</span>' : ''}`
        : '<span style="opacity:0.55;font-weight:400">--h--</span>';
    }
    if (errEl) {
      if (error) {
        errEl.textContent = error;
        errEl.classList.remove('hidden');
      } else {
        errEl.classList.add('hidden');
      }
    }
    if (summaryEl) {
      summaryEl.innerHTML = buildTimeSummaryInnerHtml(ui.selectedDateIso);
    }
  }

  function computeProdInputState() {
    const form = getActiveProdForm();
    const ini = FC.parseKmInput(form.kmInitialDigits);
    const fin = FC.parseKmInput(form.kmFinalDigits);
    const total = ini !== null && fin !== null ? FC.calculateKmTotal(ini, fin) : null;
    let error = null;
    if (ui.attemptedProdSubmit && (!form.kmInitialDigits || !form.kmFinalDigits)) {
      error = 'Preencha KM inicial e KM final para calcular o total.';
    } else if ((form.kmInitialDigits && ini === null) || (form.kmFinalDigits && fin === null)) {
      error = 'Digite um valor numérico válido para KM.';
    }
    return { form, ini, fin, total, error };
  }

  function updateLiveProdDom() {
    const { total, error } = computeProdInputState();
    const totalEl = document.getElementById('liveProdTotal');
    const errEl = document.getElementById('prodErrorBanner');
    if (totalEl) {
      totalEl.textContent = total !== null ? FC.formatKmTotal(total) : '0.000';
      totalEl.classList.toggle('active', total !== null);
    }
    if (errEl) {
      if (error) {
        errEl.textContent = error;
        errEl.classList.remove('hidden');
      } else {
        errEl.classList.add('hidden');
      }
    }
  }

  function submitTimeEntry() {
    ui.attemptedTimeSubmit = true;
    const { form, startMin, endMin, dur } = computeTimeInputState();
    const cleanCode = String(form.code || '').trim().toUpperCase();
    if (!cleanCode || startMin === null || endMin === null || !dur) {
      updateLiveTimeDom();
      return;
    }
    const matchedCode = store.codes.find((c) => c.code.toUpperCase() === cleanCode);
    if (ui.editingEntry) {
      const idx = store.entries.findIndex((e) => e.id === ui.editingEntry.id);
      if (idx !== -1) {
        store.entries[idx] = {
          ...store.entries[idx],
          code: matchedCode ? matchedCode.code : cleanCode,
          codeLabel: matchedCode ? matchedCode.label : '',
          codeCategory: matchedCode ? matchedCode.category : 'apoio',
          description: form.description.trim(),
          startMinutes: startMin,
          endMinutes: endMin,
          durationMinutes: dur.minutes,
          crossesMidnight: dur.crossesMidnight
        };
      }
      ui.editingEntry = null;
    } else {
      store.entries.push({
        id: allocId(),
        dateIso: ui.selectedDateIso,
        code: matchedCode ? matchedCode.code : cleanCode,
        codeLabel: matchedCode ? matchedCode.label : '',
        codeCategory: matchedCode ? matchedCode.category : 'apoio',
        description: form.description.trim(),
        startMinutes: startMin,
        endMinutes: endMin,
        durationMinutes: dur.minutes,
        crossesMidnight: dur.crossesMidnight,
        createdAt: Date.now()
      });
      store.drafts.timeEntry = {
        code: '',
        description: '',
        startTime: FC.formatMinutesAsClock(endMin),
        endTime: ''
      };
    }
    ui.attemptedTimeSubmit = false;
    saveStore();
    render();
  }

  function submitProductionEntry() {
    ui.attemptedProdSubmit = true;
    const { form, ini, fin, total } = computeProdInputState();
    if (ini === null || fin === null || total === null) {
      updateLiveProdDom();
      return;
    }
    if (ui.editingProduction) {
      const idx = store.productions.findIndex((p) => p.id === ui.editingProduction.id);
      if (idx !== -1) {
        store.productions[idx] = {
          ...store.productions[idx],
          sb: String(form.sb || '').trim().toUpperCase(),
          kmInitial: ini,
          kmFinal: fin,
          kmTotal: total
        };
      }
      ui.editingProduction = null;
    } else {
      store.productions.push({
        id: allocId(),
        dateIso: ui.selectedDateIso,
        sb: String(form.sb || '').trim().toUpperCase(),
        kmInitial: ini,
        kmFinal: fin,
        kmTotal: total,
        createdAt: Date.now()
      });
      store.drafts.production = { sb: '', kmInitialDigits: '', kmFinalDigits: '' };
    }
    ui.attemptedProdSubmit = false;
    saveStore();
    render();
  }

  function renderDateBarHtml(bannerText) {
    const isToday = ui.selectedDateIso === FC.todayDateIso();
    return `
      <div class="date-bar">
        <button type="button" class="date-arrow-btn" id="prevDayBtn" aria-label="Dia anterior">
          <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="15 18 9 12 15 6"></polyline></svg>
        </button>
        <div class="date-center">
          <div class="date-banner-btn">
            <span>${escapeHtml(bannerText)}</span>
            <input type="date" id="nativeDatePicker" class="date-native-overlay" value="${escapeHtml(ui.selectedDateIso)}" aria-label="Selecionar data">
          </div>
          ${!isToday ? `<button type="button" id="jumpTodayBtn" class="today-link">Voltar para hoje</button>` : ''}
        </div>
        <button type="button" class="date-arrow-btn" id="nextDayBtn" aria-label="Próximo dia">
          <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"></polyline></svg>
        </button>
      </div>
    `;
  }

  function wireDateBarEvents() {
    const prev = document.getElementById('prevDayBtn');
    const next = document.getElementById('nextDayBtn');
    const picker = document.getElementById('nativeDatePicker');
    const todayBtn = document.getElementById('jumpTodayBtn');
    if (prev) prev.addEventListener('click', () => { clearAllEdits(); ui.selectedDateIso = FC.shiftDateIso(ui.selectedDateIso, -1); render(); });
    if (next) next.addEventListener('click', () => { clearAllEdits(); ui.selectedDateIso = FC.shiftDateIso(ui.selectedDateIso, 1); render(); });
    if (picker) picker.addEventListener('change', (e) => { if (e.target.value) { clearAllEdits(); ui.selectedDateIso = e.target.value; render(); } });
    if (todayBtn) todayBtn.addEventListener('click', () => { clearAllEdits(); ui.selectedDateIso = FC.todayDateIso(); render(); });
  }

  function renderFooterBarHtml(isEditing, submitId, cancelId) {
    if (!isEditing) {
      return `
        <div class="sheet-footer-bar">
          <button type="button" id="${submitId}" class="footer-add-btn">
            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"><line x1="12" y1="5" x2="12" y2="19"></line><line x1="5" y1="12" x2="19" y2="12"></line></svg>
            <span>ADICIONAR</span>
          </button>
        </div>
      `;
    }
    return `
      <div class="sheet-footer-bar">
        <div class="footer-edit-split">
          <button type="button" id="${cancelId}" class="footer-cancel-btn">CANCELAR</button>
          <button type="button" id="${submitId}" class="footer-save-btn">SALVAR</button>
        </div>
      </div>
    `;
  }

  function renderSheetTab() {
    const dateIso = ui.selectedDateIso;
    const entries = getEntriesForDate(dateIso);
    ensureStartTimePrefill(entries);
    const productions = getProductionsForDate(dateIso);
    const totalProductionKm = FC.round3(productions.reduce((acc, p) => acc + (p.kmTotal || 0), 0));
    const codes = getSortedCodes();
    const sbs = getSortedSbs();
    const lastEnd = entries.length > 0 ? entries[entries.length - 1].endMinutes : null;

    const timeForm = getActiveTimeForm();
    const timeState = computeTimeInputState();
    const prodForm = getActiveProdForm();
    const prodState = computeProdInputState();

    const savedTimeRowsHtml = entries
      .map((entry) => {
        const isSel = ui.editingEntry && ui.editingEntry.id === entry.id;
        return `
          <button type="button" class="time-saved-row ${isSel ? 'selected' : ''}" data-entry-id="${entry.id}">
            <span class="time-cell-code">${escapeHtml(entry.code)}</span>
            <span class="time-cell-desc ${entry.description ? '' : 'empty'}">${escapeHtml(entry.description || '—')}</span>
            <span class="time-cell-range">
              <span class="time-range-stack">
                <span class="time-range-start">${FC.formatMinutesAsClock(entry.startMinutes)}</span>
                <span class="time-range-end">${FC.formatMinutesAsClock(entry.endMinutes)}</span>
              </span>
              <span style="opacity:0.7;display:inline-flex">${clockIconSvg(14)}</span>
            </span>
            <span class="time-cell-total">
              ${FC.formatDurationCompact(entry.durationMinutes)}
              ${entry.crossesMidnight ? '<span class="next-day-badge">+1 dia</span>' : ''}
            </span>
          </button>
        `;
      })
      .join('');

    const codeOptionsHtml = [
      `<option value="">COD</option>`,
      ...codes.map((c) => {
        const label = c.label ? `${c.code} — ${c.label}` : c.code;
        const selected = timeForm.code.toUpperCase() === c.code.toUpperCase() ? 'selected' : '';
        return `<option value="${escapeHtml(c.code)}" ${selected}>${escapeHtml(label)}</option>`;
      }),
      ...(timeForm.code && !codes.some((c) => c.code.toUpperCase() === timeForm.code.toUpperCase())
        ? [`<option value="${escapeHtml(timeForm.code)}" selected>${escapeHtml(timeForm.code)}</option>`]
        : []),
      `<option value="__MANAGE__">⚙ Gerenciar códigos…</option>`
    ].join('');

    const sbOptionsHtml = [
      `<option value="">${escapeHtml(sbs[0]?.code ? 'SB' : '-')}</option>`,
      ...sbs.map((s) => {
        const label = s.label ? `${s.code} — ${s.label}` : s.code;
        const selected = prodForm.sb.toUpperCase() === s.code.toUpperCase() ? 'selected' : '';
        return `<option value="${escapeHtml(s.code)}" ${selected}>${escapeHtml(label)}</option>`;
      }),
      ...(prodForm.sb && !sbs.some((s) => s.code.toUpperCase() === prodForm.sb.toUpperCase())
        ? [`<option value="${escapeHtml(prodForm.sb)}" selected>${escapeHtml(prodForm.sb)}</option>`]
        : []),
      `<option value="__MANAGE_SB__">⚙ Gerenciar SB's…</option>`
    ].join('');

    const savedProdRowsHtml = productions
      .map((prod) => {
        const isSel = ui.editingProduction && ui.editingProduction.id === prod.id;
        return `
          <div class="grid-table-4 grid-saved-row ${isSel ? 'selected' : ''}" data-prod-id="${prod.id}">
            <div class="grid-value-cell bold">${escapeHtml(prod.sb || '-')}</div>
            <div class="grid-value-cell">${FC.formatKm(prod.kmInitial)}</div>
            <div class="grid-value-cell">${FC.formatKm(prod.kmFinal)}</div>
            <div class="grid-value-cell bold">${FC.formatKmTotal(prod.kmTotal)}</div>
          </div>
        `;
      })
      .join('');

    const prodSummaryRowsHtml =
      productions.length === 0
        ? `<div class="summary-empty">Adicione trechos de SB/KM acima para somar a produção.</div>`
        : productions
            .map(
              (p) => `
              <div class="prod-summary-item">
                <div class="prod-summary-sb">${escapeHtml(p.sb || 'SB')}</div>
                <div class="prod-summary-detail">
                  <span class="prod-summary-range">${FC.formatKm(p.kmInitial)} → ${FC.formatKm(p.kmFinal)}</span>
                  <span class="prod-summary-km">${FC.formatKmTotal(p.kmTotal)} km</span>
                </div>
              </div>
            `
            )
            .join('');

    mainEl.innerHTML = `
      <!-- TABELA 1: INFORMAÇÕES + HORÁRIOS -->
      <section class="sheet-card">
        ${renderDateBarHtml(`INFORMAÇÕES REFERENTES A PRODUÇÃO DIA ${FC.formatDateNumeric(dateIso)}`)}
        <div class="divider-soft"></div>
        <div class="time-grid-header">
          <span>COD</span>
          <span>DESCRIÇÃO</span>
          <span>HORÁRIO</span>
          <span>TOTAL</span>
        </div>
        ${savedTimeRowsHtml}
        <div class="time-input-row">
          <select id="timeCodeSelect" class="inline-select" aria-label="Código">${codeOptionsHtml}</select>
          <input
            type="text"
            id="timeDescInput"
            class="inline-text-input"
            placeholder="Atividade"
            value="${escapeHtml(timeForm.description)}"
            autocomplete="off"
          >
          <div class="time-inputs-stack">
            <div class="inline-time-wrap">
              <input
                type="text"
                inputmode="numeric"
                id="timeStartInput"
                class="inline-time-input"
                placeholder="Início"
                maxlength="5"
                value="${escapeHtml(timeForm.startTime)}"
                autocomplete="off"
              >
              <span class="clock-picker-btn" aria-hidden="true">
                ${clockIconSvg(16)}
                <input type="time" id="timeStartPicker" class="clock-native-overlay" value="${timeState.startMin !== null ? FC.formatMinutesAsClock(timeState.startMin) : ''}" aria-label="Escolher hora início">
              </span>
            </div>
            <div class="inline-time-wrap">
              <input
                type="text"
                inputmode="numeric"
                id="timeEndInput"
                class="inline-time-input"
                placeholder="Final"
                maxlength="5"
                value="${escapeHtml(timeForm.endTime)}"
                autocomplete="off"
              >
              <span class="clock-picker-btn" aria-hidden="true">
                ${clockIconSvg(16)}
                <input type="time" id="timeEndPicker" class="clock-native-overlay" value="${timeState.endMin !== null ? FC.formatMinutesAsClock(timeState.endMin) : ''}" aria-label="Escolher hora final">
              </span>
            </div>
          </div>
          <div id="liveTimeTotal" class="time-cell-total">
            ${
              timeState.dur
                ? `${FC.formatDurationCompact(timeState.dur.minutes)}${timeState.dur.crossesMidnight ? '<span class="next-day-badge">+1 dia</span>' : ''}`
                : '<span style="opacity:0.55;font-weight:400">--h--</span>'
            }
          </div>
        </div>
        ${
          lastEnd !== null && !timeForm.startTime && !ui.editingEntry
            ? `<div class="continue-chip-row"><button type="button" id="continueLastEndBtn" class="continue-chip">Continuar de ${FC.formatMinutesAsClock(lastEnd)}</button></div>`
            : ''
        }
        <div id="timeErrorBanner" class="inline-error ${timeState.error ? '' : 'hidden'}">${escapeHtml(timeState.error || '')}</div>
        ${renderFooterBarHtml(Boolean(ui.editingEntry), 'saveTimeBtn', 'cancelTimeEditBtn')}
      </section>

      <!-- TABELA 2: SB | KM INICIAL | KM FINAL | TOTAL -->
      <section class="sheet-card">
        <div class="grid-table-4 grid-header-row">
          <div class="grid-header-cell">SB</div>
          <div class="grid-header-cell">KM INICIAL</div>
          <div class="grid-header-cell">KM FINAL</div>
          <div class="grid-header-cell">TOTAL</div>
        </div>
        ${savedProdRowsHtml}
        <div class="grid-table-4 grid-input-row">
          <div class="grid-cell-wrap">
            <select id="prodSbSelect" class="grid-cell-select" aria-label="SB">${sbOptionsHtml}</select>
          </div>
          <div class="grid-cell-wrap">
            <input
              type="text"
              inputmode="numeric"
              id="prodKmIniInput"
              class="grid-cell-input"
              placeholder="001+000"
              value="${escapeHtml(FC.formatKmDigitsForDisplay(prodForm.kmInitialDigits))}"
              autocomplete="off"
            >
          </div>
          <div class="grid-cell-wrap">
            <input
              type="text"
              inputmode="numeric"
              id="prodKmFinInput"
              class="grid-cell-input"
              placeholder="002+000"
              value="${escapeHtml(FC.formatKmDigitsForDisplay(prodForm.kmFinalDigits))}"
              autocomplete="off"
            >
          </div>
          <div class="grid-cell-wrap">
            <span id="liveProdTotal" class="grid-cell-total ${prodState.total !== null ? 'active' : ''}">
              ${prodState.total !== null ? FC.formatKmTotal(prodState.total) : '0.000'}
            </span>
          </div>
        </div>
        <div id="prodErrorBanner" class="inline-error ${prodState.error ? '' : 'hidden'}">${escapeHtml(prodState.error || '')}</div>
        ${renderFooterBarHtml(Boolean(ui.editingProduction), 'saveProdBtn', 'cancelProdEditBtn')}
        ${
          productions.length > 0
            ? `<div class="subtotal-row">
                <div class="subtotal-label">SOMATÓRIA DOS TOTAIS (KM)</div>
                <div class="subtotal-value">${FC.formatKmTotal(totalProductionKm)}</div>
              </div>`
            : ''
        }
      </section>

      <!-- BLOCO 3: RESUMO DOS TEMPOS -->
      <section id="timeSummaryCard" class="sheet-card">
        ${buildTimeSummaryInnerHtml(dateIso)}
      </section>

      <!-- BLOCO 4: RESUMO DA PRODUÇÃO (KM) -->
      <section class="sheet-card">
        <div class="summary-header">RESUMO DA PRODUÇÃO (KM)</div>
        ${prodSummaryRowsHtml}
        <div class="total-highlight-bar">
          <span class="total-highlight-label">PRODUÇÃO TOTAL (KM)</span>
          <span class="total-highlight-value">${FC.formatKmTotal(totalProductionKm)} km</span>
        </div>
      </section>
    `;

    wireDateBarEvents();

    // Time saved row clicks
    mainEl.querySelectorAll('[data-entry-id]').forEach((row) => {
      row.addEventListener('click', () => {
        const id = Number(row.getAttribute('data-entry-id'));
        const entry = entries.find((e) => e.id === id);
        if (!entry) return;
        openRowActionModal({
          title: `${entry.code} — ${FC.formatMinutesAsClock(entry.startMinutes)} → ${FC.formatMinutesAsClock(entry.endMinutes)}`,
          subtitle: entry.description || `Total: ${FC.formatDurationAsClock(entry.durationMinutes)}`,
          onEdit: () => {
            ui.editingEntry = entry;
            ui.editEntryForm = {
              code: entry.code,
              description: entry.description || '',
              startTime: FC.formatMinutesAsClock(entry.startMinutes),
              endTime: FC.formatMinutesAsClock(entry.endMinutes)
            };
            ui.attemptedTimeSubmit = false;
            render();
          },
          onDelete: () => {
            if (ui.editingEntry && ui.editingEntry.id === entry.id) ui.editingEntry = null;
            store.entries = store.entries.filter((e) => e.id !== entry.id);
            saveStore();
            render();
            showSnackbar(`Registro ${entry.code} removido`, () => {
              store.entries.push({ ...entry });
              saveStore();
              render();
            });
          }
        });
      });
    });

    // Time input handlers
    const codeSelect = document.getElementById('timeCodeSelect');
    const descInput = document.getElementById('timeDescInput');
    const startInput = document.getElementById('timeStartInput');
    const endInput = document.getElementById('timeEndInput');
    const startPicker = document.getElementById('timeStartPicker');
    const endPicker = document.getElementById('timeEndPicker');

    codeSelect.addEventListener('change', (e) => {
      if (e.target.value === '__MANAGE__') {
        ui.codesSubTab = 'codes';
        ui.tab = 'codes';
        render();
        return;
      }
      getActiveTimeForm().code = e.target.value;
      if (!ui.editingEntry) saveStore();
      updateLiveTimeDom();
    });

    descInput.addEventListener('input', (e) => {
      getActiveTimeForm().description = e.target.value;
      if (!ui.editingEntry) saveStore();
    });

    startInput.addEventListener('input', (e) => {
      const clean = e.target.value.replace(/[^0-9:]/g, '').slice(0, 5);
      if (e.target.value !== clean) e.target.value = clean;
      getActiveTimeForm().startTime = clean;
      if (!ui.editingEntry) saveStore();
      updateLiveTimeDom();
    });

    endInput.addEventListener('input', (e) => {
      const clean = e.target.value.replace(/[^0-9:]/g, '').slice(0, 5);
      if (e.target.value !== clean) e.target.value = clean;
      getActiveTimeForm().endTime = clean;
      if (!ui.editingEntry) saveStore();
      updateLiveTimeDom();
    });

    endInput.addEventListener('keydown', (e) => {
      if (e.key === 'Enter') {
        const st = computeTimeInputState();
        if (st.form.code.trim() && st.startMin !== null && st.endMin !== null && st.dur) {
          e.preventDefault();
          submitTimeEntry();
        }
      }
    });

    startPicker.addEventListener('change', (e) => {
      if (!e.target.value) return;
      startInput.value = e.target.value;
      getActiveTimeForm().startTime = e.target.value;
      if (!ui.editingEntry) saveStore();
      updateLiveTimeDom();
    });

    endPicker.addEventListener('change', (e) => {
      if (!e.target.value) return;
      endInput.value = e.target.value;
      getActiveTimeForm().endTime = e.target.value;
      if (!ui.editingEntry) saveStore();
      updateLiveTimeDom();
    });

    const contBtn = document.getElementById('continueLastEndBtn');
    if (contBtn && lastEnd !== null) {
      contBtn.addEventListener('click', () => {
        store.drafts.timeEntry.startTime = FC.formatMinutesAsClock(lastEnd);
        saveStore();
        render();
      });
    }

    document.getElementById('saveTimeBtn').addEventListener('click', submitTimeEntry);
    const cancelTimeBtn = document.getElementById('cancelTimeEditBtn');
    if (cancelTimeBtn) {
      cancelTimeBtn.addEventListener('click', () => {
        ui.editingEntry = null;
        ui.attemptedTimeSubmit = false;
        render();
      });
    }

    // Production saved rows
    mainEl.querySelectorAll('[data-prod-id]').forEach((row) => {
      row.addEventListener('click', () => {
        const id = Number(row.getAttribute('data-prod-id'));
        const prod = productions.find((p) => p.id === id);
        if (!prod) return;
        openRowActionModal({
          title: `${prod.sb || 'SB'} — ${FC.formatKm(prod.kmInitial)} → ${FC.formatKm(prod.kmFinal)}`,
          subtitle: `Total: ${FC.formatKmTotal(prod.kmTotal)} km`,
          onEdit: () => {
            ui.editingProduction = prod;
            ui.editProductionForm = {
              sb: prod.sb || '',
              kmInitialDigits: FC.kmToRawDigits(prod.kmInitial),
              kmFinalDigits: FC.kmToRawDigits(prod.kmFinal)
            };
            ui.attemptedProdSubmit = false;
            render();
          },
          onDelete: () => {
            if (ui.editingProduction && ui.editingProduction.id === prod.id) ui.editingProduction = null;
            store.productions = store.productions.filter((p) => p.id !== prod.id);
            saveStore();
            render();
            showSnackbar(`Registro ${prod.sb || 'SB'} removido`, () => {
              store.productions.push({ ...prod });
              saveStore();
              render();
            });
          }
        });
      });
    });

    // Production input handlers
    const prodSbSelect = document.getElementById('prodSbSelect');
    const prodKmIni = document.getElementById('prodKmIniInput');
    const prodKmFin = document.getElementById('prodKmFinInput');

    prodSbSelect.addEventListener('change', (e) => {
      if (e.target.value === '__MANAGE_SB__') {
        ui.codesSubTab = 'sbs';
        ui.tab = 'codes';
        render();
        return;
      }
      getActiveProdForm().sb = e.target.value;
      if (!ui.editingProduction) saveStore();
    });

    bindKmMaskInput(prodKmIni, (digits) => {
      getActiveProdForm().kmInitialDigits = digits;
      if (!ui.editingProduction) saveStore();
      updateLiveProdDom();
    });

    bindKmMaskInput(prodKmFin, (digits) => {
      getActiveProdForm().kmFinalDigits = digits;
      if (!ui.editingProduction) saveStore();
      updateLiveProdDom();
    });

    document.getElementById('saveProdBtn').addEventListener('click', submitProductionEntry);
    const cancelProdBtn = document.getElementById('cancelProdEditBtn');
    if (cancelProdBtn) {
      cancelProdBtn.addEventListener('click', () => {
        ui.editingProduction = null;
        ui.attemptedProdSubmit = false;
        render();
      });
    }
  }

  function bindKmMaskInput(inputEl, onDigitsChange) {
    inputEl.addEventListener('input', () => {
      const digits = inputEl.value.replace(/\D/g, '').slice(0, 7);
      const formatted = FC.formatKmDigitsForDisplay(digits);
      inputEl.value = formatted;
      onDigitsChange(digits);
    });
  }

  // =========================================================================
  // TAB 2: FRONTAL
  // =========================================================================
  function computeFrontalInputState() {
    const f = getActiveFrontalForm();
    const vmIni = FC.parseKmInput(f.vmKmInitialDigits);
    const vmFin = FC.parseKmInput(f.vmKmFinalDigits);
    const vmTotal = vmIni !== null && vmFin !== null ? FC.calculateKmTotal(vmIni, vmFin) : null;

    const socIni = FC.parseKmInput(f.socariaKmInitialDigits);
    const socFin = FC.parseKmInput(f.socariaKmFinalDigits);
    const socTotal = socIni !== null && socFin !== null ? FC.calculateKmTotal(socIni, socFin) : null;

    const vmHasAny = Boolean(f.vmKmInitialDigits || f.vmKmFinalDigits);
    const socHasAny = Boolean(f.socariaKmInitialDigits || f.socariaKmFinalDigits);
    const vmIncomplete = vmHasAny && (vmIni === null || vmFin === null);
    const socIncomplete = socHasAny && (socIni === null || socFin === null);

    let error = null;
    if (ui.attemptedFrontalSubmit && (vmIncomplete || socIncomplete)) {
      error = 'Preencha KM inicial e KM final para calcular o total.';
    } else if (ui.attemptedFrontalSubmit && vmTotal === null && socTotal === null) {
      error = 'Preencha KM inicial e KM final em VM ou Socaria.';
    }
    return { f, vmIni, vmFin, vmTotal, socIni, socFin, socTotal, vmIncomplete, socIncomplete, error };
  }

  function updateLiveFrontalDom() {
    const st = computeFrontalInputState();
    const vmEl = document.getElementById('liveFrontalVmTotal');
    const socEl = document.getElementById('liveFrontalSocTotal');
    const errEl = document.getElementById('frontalErrorBanner');
    if (vmEl) {
      vmEl.textContent = st.vmTotal !== null ? FC.formatKmTotal(st.vmTotal) : '0.000';
      vmEl.classList.toggle('active', st.vmTotal !== null);
    }
    if (socEl) {
      socEl.textContent = st.socTotal !== null ? FC.formatKmTotal(st.socTotal) : '0.000';
      socEl.classList.toggle('active', st.socTotal !== null);
    }
    if (errEl) {
      if (st.error) {
        errEl.textContent = st.error;
        errEl.classList.remove('hidden');
      } else {
        errEl.classList.add('hidden');
      }
    }
  }

  function submitFrontalBlock() {
    ui.attemptedFrontalSubmit = true;
    const st = computeFrontalInputState();
    if (st.vmIncomplete || st.socIncomplete || (st.vmTotal === null && st.socTotal === null)) {
      updateLiveFrontalDom();
      return;
    }
    if (ui.editingFrontal) {
      const idx = store.frontals.findIndex((b) => b.id === ui.editingFrontal.id);
      if (idx !== -1) {
        store.frontals[idx] = {
          ...store.frontals[idx],
          vmKmInitial: st.vmIni,
          vmKmFinal: st.vmFin,
          vmKmTotal: st.vmTotal || 0,
          socariaKmInitial: st.socIni,
          socariaKmFinal: st.socFin,
          socariaKmTotal: st.socTotal || 0,
          obs: st.f.obs.trim()
        };
      }
      ui.editingFrontal = null;
    } else {
      store.frontals.push({
        id: allocId(),
        dateIso: ui.selectedDateIso,
        vmKmInitial: st.vmIni,
        vmKmFinal: st.vmFin,
        vmKmTotal: st.vmTotal || 0,
        socariaKmInitial: st.socIni,
        socariaKmFinal: st.socFin,
        socariaKmTotal: st.socTotal || 0,
        obs: st.f.obs.trim(),
        createdAt: Date.now()
      });
      store.drafts.frontal = createEmptyDrafts().frontal;
    }
    ui.attemptedFrontalSubmit = false;
    saveStore();
    render();
  }

  function renderFrontalTab() {
    const dateIso = ui.selectedDateIso;
    const blocks = getFrontalsForDate(dateIso);
    const indexedAsc = blocks.map((b, i) => ({ num: i + 1, block: b }));
    const indexedDesc = [...indexedAsc].reverse();
    const totalSocariaKm = FC.round3(blocks.reduce((acc, b) => acc + (b.socariaKmTotal || 0), 0));
    const st = computeFrontalInputState();

    const savedBlocksHtml = indexedDesc
      .map(({ num, block }) => {
        const isSel = ui.editingFrontal && ui.editingFrontal.id === block.id;
        const vmHas = block.vmKmInitial !== null && block.vmKmFinal !== null;
        const socHas = block.socariaKmInitial !== null && block.socariaKmFinal !== null;
        return `
          <section class="sheet-card ${isSel ? 'selected' : ''}" data-frontal-id="${block.id}" style="cursor:pointer">
            <div class="frontal-block-bar">
              <span>#${num}</span>
              <span class="mono">${socHas ? `Socaria: ${FC.formatKmTotal(block.socariaKmTotal)} km` : 'VM'}</span>
            </div>
            <div class="grid-table-4 grid-header-row">
              <div class="grid-header-cell">TIPO</div>
              <div class="grid-header-cell">KM INICIAL</div>
              <div class="grid-header-cell">KM FINAL</div>
              <div class="grid-header-cell">TOTAL</div>
            </div>
            <div class="grid-table-4" style="border-bottom:1px solid var(--outline)">
              <div class="grid-value-cell bold">VM</div>
              <div class="grid-value-cell">${vmHas ? FC.formatKm(block.vmKmInitial) : '-'}</div>
              <div class="grid-value-cell">${vmHas ? FC.formatKm(block.vmKmFinal) : '-'}</div>
              <div class="grid-value-cell bold">${vmHas ? FC.formatKmTotal(block.vmKmTotal) : '-'}</div>
            </div>
            <div class="grid-table-4">
              <div class="grid-value-cell bold">Socaria</div>
              <div class="grid-value-cell">${socHas ? FC.formatKm(block.socariaKmInitial) : '-'}</div>
              <div class="grid-value-cell">${socHas ? FC.formatKm(block.socariaKmFinal) : '-'}</div>
              <div class="grid-value-cell bold">${socHas ? FC.formatKmTotal(block.socariaKmTotal) : '-'}</div>
            </div>
            ${block.obs ? `<div class="frontal-obs-text"><strong>OBS:</strong> ${escapeHtml(block.obs)}</div>` : ''}
          </section>
        `;
      })
      .join('');

    const socariaSummaryRows =
      indexedAsc.length === 0
        ? `<div class="summary-empty">Adicione blocos acima para somar o total de Socaria.</div>`
        : indexedAsc
            .map(
              ({ num, block }) => `
              <div class="frontal-socaria-item">
                <span>Bloco #${num} — Socaria</span>
                <span class="mono" style="font-weight:700">${FC.formatKmTotal(block.socariaKmTotal)} km</span>
              </div>
            `
            )
            .join('');

    mainEl.innerHTML = `
      <section class="sheet-card">
        ${renderDateBarHtml(`FRONTAL — DIA ${FC.formatDateNumeric(dateIso)}`)}
      </section>

      <section class="sheet-card">
        <div class="grid-table-4 grid-header-row">
          <div class="grid-header-cell">TIPO</div>
          <div class="grid-header-cell">KM INICIAL</div>
          <div class="grid-header-cell">KM FINAL</div>
          <div class="grid-header-cell">TOTAL</div>
        </div>
        <div class="grid-table-4 grid-input-row" style="border-bottom:1px solid var(--outline)">
          <div class="grid-value-cell bold">VM</div>
          <div class="grid-cell-wrap">
            <input type="text" inputmode="numeric" id="frontalVmIni" class="grid-cell-input" placeholder="001+000" value="${escapeHtml(FC.formatKmDigitsForDisplay(st.f.vmKmInitialDigits))}" autocomplete="off">
          </div>
          <div class="grid-cell-wrap">
            <input type="text" inputmode="numeric" id="frontalVmFin" class="grid-cell-input" placeholder="002+000" value="${escapeHtml(FC.formatKmDigitsForDisplay(st.f.vmKmFinalDigits))}" autocomplete="off">
          </div>
          <div class="grid-cell-wrap">
            <span id="liveFrontalVmTotal" class="grid-cell-total ${st.vmTotal !== null ? 'active' : ''}">${st.vmTotal !== null ? FC.formatKmTotal(st.vmTotal) : '0.000'}</span>
          </div>
        </div>
        <div class="grid-table-4 grid-input-row">
          <div class="grid-value-cell bold">Socaria</div>
          <div class="grid-cell-wrap">
            <input type="text" inputmode="numeric" id="frontalSocIni" class="grid-cell-input" placeholder="001+000" value="${escapeHtml(FC.formatKmDigitsForDisplay(st.f.socariaKmInitialDigits))}" autocomplete="off">
          </div>
          <div class="grid-cell-wrap">
            <input type="text" inputmode="numeric" id="frontalSocFin" class="grid-cell-input" placeholder="002+000" value="${escapeHtml(FC.formatKmDigitsForDisplay(st.f.socariaKmFinalDigits))}" autocomplete="off">
          </div>
          <div class="grid-cell-wrap">
            <span id="liveFrontalSocTotal" class="grid-cell-total ${st.socTotal !== null ? 'active' : ''}">${st.socTotal !== null ? FC.formatKmTotal(st.socTotal) : '0.000'}</span>
          </div>
        </div>
        <div class="frontal-obs-row">
          <span class="frontal-obs-label">OBS:</span>
          <input type="text" id="frontalObsInput" class="inline-text-input" placeholder="Observações..." value="${escapeHtml(st.f.obs)}" autocomplete="off">
        </div>
        <div id="frontalErrorBanner" class="inline-error ${st.error ? '' : 'hidden'}">${escapeHtml(st.error || '')}</div>
        ${renderFooterBarHtml(Boolean(ui.editingFrontal), 'saveFrontalBtn', 'cancelFrontalEditBtn')}
      </section>

      ${savedBlocksHtml}

      <section class="sheet-card">
        <div class="summary-header">SOMATÓRIA DOS TOTAIS — SOCARIA (KM)</div>
        ${socariaSummaryRows}
        <div class="total-highlight-bar">
          <span class="total-highlight-label">TOTAL SOCARIA (KM)</span>
          <span class="total-highlight-value">${FC.formatKmTotal(totalSocariaKm)} km</span>
        </div>
      </section>
    `;

    wireDateBarEvents();

    bindKmMaskInput(document.getElementById('frontalVmIni'), (digits) => {
      getActiveFrontalForm().vmKmInitialDigits = digits;
      if (!ui.editingFrontal) saveStore();
      updateLiveFrontalDom();
    });
    bindKmMaskInput(document.getElementById('frontalVmFin'), (digits) => {
      getActiveFrontalForm().vmKmFinalDigits = digits;
      if (!ui.editingFrontal) saveStore();
      updateLiveFrontalDom();
    });
    bindKmMaskInput(document.getElementById('frontalSocIni'), (digits) => {
      getActiveFrontalForm().socariaKmInitialDigits = digits;
      if (!ui.editingFrontal) saveStore();
      updateLiveFrontalDom();
    });
    bindKmMaskInput(document.getElementById('frontalSocFin'), (digits) => {
      getActiveFrontalForm().socariaKmFinalDigits = digits;
      if (!ui.editingFrontal) saveStore();
      updateLiveFrontalDom();
    });
    document.getElementById('frontalObsInput').addEventListener('input', (e) => {
      getActiveFrontalForm().obs = e.target.value;
      if (!ui.editingFrontal) saveStore();
    });

    document.getElementById('saveFrontalBtn').addEventListener('click', submitFrontalBlock);
    const cancelBtn = document.getElementById('cancelFrontalEditBtn');
    if (cancelBtn) {
      cancelBtn.addEventListener('click', () => {
        ui.editingFrontal = null;
        ui.attemptedFrontalSubmit = false;
        render();
      });
    }

    mainEl.querySelectorAll('[data-frontal-id]').forEach((card) => {
      card.addEventListener('click', () => {
        const id = Number(card.getAttribute('data-frontal-id'));
        const block = blocks.find((b) => b.id === id);
        if (!block) return;
        openRowActionModal({
          title: `VM: ${FC.formatKmTotal(block.vmKmTotal)} km | Socaria: ${FC.formatKmTotal(block.socariaKmTotal)} km`,
          subtitle: block.obs || `Socaria: ${FC.formatKmTotal(block.socariaKmTotal)} km`,
          onEdit: () => {
            ui.editingFrontal = block;
            ui.editFrontalForm = {
              vmKmInitialDigits: block.vmKmInitial !== null ? FC.kmToRawDigits(block.vmKmInitial) : '',
              vmKmFinalDigits: block.vmKmFinal !== null ? FC.kmToRawDigits(block.vmKmFinal) : '',
              socariaKmInitialDigits: block.socariaKmInitial !== null ? FC.kmToRawDigits(block.socariaKmInitial) : '',
              socariaKmFinalDigits: block.socariaKmFinal !== null ? FC.kmToRawDigits(block.socariaKmFinal) : '',
              obs: block.obs || ''
            };
            ui.attemptedFrontalSubmit = false;
            render();
            window.scrollTo({ top: 0, behavior: 'smooth' });
          },
          onDelete: () => {
            if (ui.editingFrontal && ui.editingFrontal.id === block.id) ui.editingFrontal = null;
            store.frontals = store.frontals.filter((b) => b.id !== block.id);
            saveStore();
            render();
            showSnackbar('Bloco Frontal removido', () => {
              store.frontals.push({ ...block });
              saveStore();
              render();
            });
          }
        });
      });
    });
  }

  // =========================================================================
  // TAB 3: HISTÓRICO
  // =========================================================================
  function renderHistoryTab() {
    const dateSet = new Set();
    store.entries.forEach((e) => dateSet.add(e.dateIso));
    store.productions.forEach((p) => dateSet.add(p.dateIso));
    store.frontals.forEach((f) => dateSet.add(f.dateIso));
    const dates = Array.from(dateSet).sort().reverse();

    if (dates.length === 0) {
      mainEl.innerHTML = `
        <div class="empty-state-box">
          <div class="empty-state-title">Nenhuma folha salva ainda</div>
          <div class="empty-state-sub">Assim que você registrar apontamentos na Folha do Dia, o histórico diário aparecerá aqui.</div>
        </div>
      `;
      return;
    }

    const cardsHtml = dates
      .map((dateIso) => {
        const dayEntries = getEntriesForDate(dateIso);
        const dayProds = getProductionsForDate(dateIso);
        const dayFrontals = getFrontalsForDate(dateIso);
        const totalMins = dayEntries.reduce((acc, e) => acc + e.durationMinutes, 0);
        const totalKm = FC.round3(
          dayProds.reduce((acc, p) => acc + (p.kmTotal || 0), 0) +
            dayFrontals.reduce((acc, f) => acc + (f.socariaKmTotal || 0), 0)
        );
        const topCodes = FC.summarizeByCode(dayEntries).slice(0, 4);
        const countLabel = dayEntries.length === 1 ? '1 registro' : `${dayEntries.length} registros`;

        return `
          <button type="button" class="history-card" data-open-date="${escapeHtml(dateIso)}">
            <div class="history-top">
              <span class="history-date">${escapeHtml(FC.formatDateFriendly(dateIso))}</span>
              <span class="history-count">${countLabel}</span>
            </div>
            <div class="history-metrics">
              <span>Tempo: ${FC.formatDurationAsClock(totalMins)}</span>
              <span style="color:var(--total-accent)">Produção: ${FC.formatKmTotal(totalKm)} km</span>
            </div>
            ${
              topCodes.length > 0
                ? `<div class="history-chips">
                    ${topCodes
                      .map(
                        (c) =>
                          `<span class="code-chip cat-${escapeHtml(c.category || 'apoio')}">${escapeHtml(c.code)}: ${FC.formatDurationAsClock(c.totalMinutes)}</span>`
                      )
                      .join('')}
                  </div>`
                : ''
            }
          </button>
        `;
      })
      .join('');

    mainEl.innerHTML = `
      <div class="hint-banner">Toque em uma data para abrir e editar a folha</div>
      <div style="display:flex;flex-direction:column;gap:10px">${cardsHtml}</div>
    `;

    mainEl.querySelectorAll('[data-open-date]').forEach((btn) => {
      btn.addEventListener('click', () => {
        clearAllEdits();
        ui.selectedDateIso = btn.getAttribute('data-open-date');
        ui.tab = 'sheet';
        render();
      });
    });
  }

  // =========================================================================
  // TAB 4: CÓDIGOS & SB's
  // =========================================================================
  function renderCodesTab() {
    const isCodes = ui.codesSubTab === 'codes';
    const items = isCodes ? getSortedCodes() : getSortedSbs();

    const listHtml = items
      .map((item, idx) => {
        const catClass = isCodes ? `cat-${escapeHtml(item.category || 'apoio')}` : '';
        const catLabel =
          item.category === 'producao' ? 'Produção' : item.category === 'parada' ? 'Parada' : 'Apoio';
        return `
          <div class="catalog-card" data-item-id="${item.id}" data-item-idx="${idx}">
            <button type="button" class="pos-badge" data-reorder-id="${item.id}" title="Alterar posição">${idx + 1}º</button>
            <div class="catalog-info">
              <div class="catalog-code-row">
                <span class="catalog-sigla">${escapeHtml(item.code)}</span>
                ${isCodes ? `<span class="code-chip ${catClass}">${catLabel}</span>` : ''}
              </div>
              ${item.label ? `<span class="catalog-label">${escapeHtml(item.label)}</span>` : ''}
            </div>
            <div class="catalog-actions">
              <button type="button" class="icon-btn" data-edit-id="${item.id}" aria-label="Editar">
                <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 20h9"></path><path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"></path></svg>
              </button>
              <button type="button" class="icon-btn" data-delete-id="${item.id}" aria-label="Excluir" style="color:var(--error)">
                <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"></polyline><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"></path><path d="M10 11v6"></path><path d="M14 11v6"></path></svg>
              </button>
            </div>
          </div>
        `;
      })
      .join('');

    mainEl.innerHTML = `
      <div class="segmented-bar">
        <button type="button" id="segCodesBtn" class="segmented-btn ${isCodes ? 'active' : ''}">Códigos</button>
        <button type="button" id="segSbsBtn" class="segmented-btn ${!isCodes ? 'active' : ''}">SB's</button>
      </div>
      <div class="hint-banner">Segure um item ou toque na posição (1º, 2º...) para escolher a ordem na lista</div>
      <div style="display:flex;flex-direction:column;gap:8px">
        ${listHtml || `<div class="empty-state-box"><div class="empty-state-sub">Nenhum item cadastrado. Toque no botão + para adicionar.</div></div>`}
      </div>
    `;

    document.getElementById('segCodesBtn').addEventListener('click', () => {
      ui.codesSubTab = 'codes';
      render();
    });
    document.getElementById('segSbsBtn').addEventListener('click', () => {
      ui.codesSubTab = 'sbs';
      render();
    });

    mainEl.querySelectorAll('[data-reorder-id]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const id = Number(btn.getAttribute('data-reorder-id'));
        openReorderModal(isCodes ? 'codes' : 'sbs', id);
      });
    });

    // Long press support for iOS touch
    mainEl.querySelectorAll('.catalog-card').forEach((card) => {
      let pressTimer = null;
      const id = Number(card.getAttribute('data-item-id'));
      const startPress = (e) => {
        if (e.target.closest('button')) return;
        pressTimer = setTimeout(() => {
          openReorderModal(isCodes ? 'codes' : 'sbs', id);
        }, 450);
      };
      const cancelPress = () => {
        if (pressTimer) {
          clearTimeout(pressTimer);
          pressTimer = null;
        }
      };
      card.addEventListener('touchstart', startPress, { passive: true });
      card.addEventListener('touchend', cancelPress);
      card.addEventListener('touchmove', cancelPress);
      card.addEventListener('mousedown', startPress);
      card.addEventListener('mouseup', cancelPress);
      card.addEventListener('mouseleave', cancelPress);
    });

    mainEl.querySelectorAll('[data-edit-id]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const id = Number(btn.getAttribute('data-edit-id'));
        const item = items.find((i) => i.id === id);
        if (!item) return;
        if (isCodes) openCodeModal(item);
        else openSbModal(item);
      });
    });

    mainEl.querySelectorAll('[data-delete-id]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const id = Number(btn.getAttribute('data-delete-id'));
        const item = items.find((i) => i.id === id);
        if (!item) return;
        if (isCodes) {
          store.codes = store.codes.filter((c) => c.id !== id);
        } else {
          store.sbs = store.sbs.filter((s) => s.id !== id);
        }
        saveStore();
        render();
        showSnackbar(`Item ${item.code} removido`, () => {
          if (isCodes) store.codes.push({ ...item });
          else store.sbs.push({ ...item });
          saveStore();
          render();
        });
      });
    });
  }

  // =========================================================================
  // MODALS
  // =========================================================================
  function closeModal() {
    modalBackdrop.classList.add('hidden');
    modalBackdrop.innerHTML = '';
  }

  modalBackdrop.addEventListener('click', (e) => {
    if (e.target === modalBackdrop) closeModal();
  });

  function openRowActionModal({ title, subtitle, onEdit, onDelete }) {
    modalBackdrop.innerHTML = `
      <div class="modal-card">
        <h2 class="modal-title">${escapeHtml(title)}</h2>
        <p class="modal-subtitle">${escapeHtml(subtitle)}</p>
        <div class="modal-actions">
          <button type="button" id="modalDeleteBtn" class="btn-danger">Excluir</button>
          <button type="button" id="modalCloseBtn" class="btn-secondary">Fechar</button>
          <button type="button" id="modalEditBtn" class="btn-primary">Editar</button>
        </div>
      </div>
    `;
    modalBackdrop.classList.remove('hidden');
    document.getElementById('modalEditBtn').addEventListener('click', () => { closeModal(); onEdit(); });
    document.getElementById('modalDeleteBtn').addEventListener('click', () => { closeModal(); onDelete(); });
    document.getElementById('modalCloseBtn').addEventListener('click', closeModal);
  }

  function openCodeModal(editing) {
    let selectedCat = editing ? editing.category || 'apoio' : 'apoio';
    modalBackdrop.innerHTML = `
      <div class="modal-card">
        <h2 class="modal-title">${editing ? 'Editar código' : 'Adicionar código'}</h2>
        <div class="form-field">
          <label for="modalCodeSigla">Sigla (ex: FF, PR)</label>
          <input type="text" id="modalCodeSigla" class="form-input mono" maxlength="6" value="${escapeHtml(editing ? editing.code : '')}" autocomplete="off">
        </div>
        <div class="form-field">
          <label for="modalCodeLabel">Significado / Nome (opcional)</label>
          <input type="text" id="modalCodeLabel" class="form-input" value="${escapeHtml(editing ? editing.label : '')}" autocomplete="off">
        </div>
        <div class="form-field">
          <label>Categoria visual</label>
          <div class="category-row">
            <button type="button" class="cat-option-btn ${selectedCat === 'producao' ? 'selected' : ''}" data-cat="producao">Produção</button>
            <button type="button" class="cat-option-btn ${selectedCat === 'parada' ? 'selected' : ''}" data-cat="parada">Parada</button>
            <button type="button" class="cat-option-btn ${selectedCat === 'apoio' ? 'selected' : ''}" data-cat="apoio">Apoio</button>
          </div>
        </div>
        <div id="modalCodeError" class="inline-error hidden" style="border-radius:6px"></div>
        <div class="modal-actions">
          <button type="button" id="modalCodeCancel" class="btn-secondary">Cancelar</button>
          <button type="button" id="modalCodeSave" class="btn-primary">Salvar</button>
        </div>
      </div>
    `;
    modalBackdrop.classList.remove('hidden');

    modalBackdrop.querySelectorAll('[data-cat]').forEach((btn) => {
      btn.addEventListener('click', () => {
        selectedCat = btn.getAttribute('data-cat');
        modalBackdrop.querySelectorAll('[data-cat]').forEach((b) => b.classList.toggle('selected', b === btn));
      });
    });

    document.getElementById('modalCodeCancel').addEventListener('click', closeModal);
    document.getElementById('modalCodeSave').addEventListener('click', () => {
      const sigla = document.getElementById('modalCodeSigla').value.trim().toUpperCase();
      const label = document.getElementById('modalCodeLabel').value.trim();
      const errEl = document.getElementById('modalCodeError');
      if (!sigla || sigla.length > 6) {
        errEl.textContent = 'Informe uma sigla (1 a 6 caracteres).';
        errEl.classList.remove('hidden');
        return;
      }
      const dup = store.codes.some((c) => c.code.toUpperCase() === sigla && (!editing || c.id !== editing.id));
      if (dup) {
        errEl.textContent = 'Já existe um código com esta sigla.';
        errEl.classList.remove('hidden');
        return;
      }
      if (editing) {
        const idx = store.codes.findIndex((c) => c.id === editing.id);
        if (idx !== -1) {
          store.codes[idx] = { ...store.codes[idx], code: sigla, label, category: selectedCat };
        }
      } else {
        const maxOrder = store.codes.reduce((m, c) => Math.max(m, c.sortOrder || 0), 0);
        store.codes.push({ id: allocId(), code: sigla, label, category: selectedCat, sortOrder: maxOrder + 1 });
      }
      saveStore();
      closeModal();
      render();
    });
  }

  function openSbModal(editing) {
    modalBackdrop.innerHTML = `
      <div class="modal-card">
        <h2 class="modal-title">${editing ? 'Editar SB' : 'Adicionar SB'}</h2>
        <div class="form-field">
          <label for="modalSbCode">SB (ex: PPF-3)</label>
          <input type="text" id="modalSbCode" class="form-input mono" maxlength="16" value="${escapeHtml(editing ? editing.code : '')}" autocomplete="off">
        </div>
        <div class="form-field">
          <label for="modalSbLabel">Descrição (opcional)</label>
          <input type="text" id="modalSbLabel" class="form-input" value="${escapeHtml(editing ? editing.label : '')}" autocomplete="off">
        </div>
        <div id="modalSbError" class="inline-error hidden" style="border-radius:6px"></div>
        <div class="modal-actions">
          <button type="button" id="modalSbCancel" class="btn-secondary">Cancelar</button>
          <button type="button" id="modalSbSave" class="btn-primary">Salvar</button>
        </div>
      </div>
    `;
    modalBackdrop.classList.remove('hidden');

    document.getElementById('modalSbCancel').addEventListener('click', closeModal);
    document.getElementById('modalSbSave').addEventListener('click', () => {
      const code = document.getElementById('modalSbCode').value.trim().toUpperCase();
      const label = document.getElementById('modalSbLabel').value.trim();
      const errEl = document.getElementById('modalSbError');
      if (!code) {
        errEl.textContent = 'Informe o nome/código da SB.';
        errEl.classList.remove('hidden');
        return;
      }
      const dup = store.sbs.some((s) => s.code.toUpperCase() === code && (!editing || s.id !== editing.id));
      if (dup) {
        errEl.textContent = 'Já existe uma SB cadastrada com este nome.';
        errEl.classList.remove('hidden');
        return;
      }
      if (editing) {
        const idx = store.sbs.findIndex((s) => s.id === editing.id);
        if (idx !== -1) {
          store.sbs[idx] = { ...store.sbs[idx], code, label };
        }
      } else {
        const maxOrder = store.sbs.reduce((m, s) => Math.max(m, s.sortOrder || 0), 0);
        store.sbs.push({ id: allocId(), code, label, sortOrder: maxOrder + 1 });
      }
      saveStore();
      closeModal();
      render();
    });
  }

  function openReorderModal(kind, itemId) {
    const list = kind === 'codes' ? getSortedCodes() : getSortedSbs();
    const currentIdx = list.findIndex((i) => i.id === itemId);
    if (currentIdx === -1) return;
    const targetItem = list[currentIdx];

    const positionsHtml = list
      .map(
        (_, i) => `
        <button type="button" class="position-item ${i === currentIdx ? 'current' : ''}" data-pos-idx="${i}">
          <span>${i + 1}ª posição</span>
          ${i === currentIdx ? '<span style="font-size:12px">Atual</span>' : ''}
        </button>
      `
      )
      .join('');

    modalBackdrop.innerHTML = `
      <div class="modal-card">
        <h2 class="modal-title">Posição de ${escapeHtml(targetItem.code)}</h2>
        <p class="modal-subtitle">Escolha em qual posição este item deve aparecer ao adicionar:</p>
        <div class="position-list">${positionsHtml}</div>
        <div class="modal-actions">
          <button type="button" id="modalPosCancel" class="btn-secondary">Cancelar</button>
        </div>
      </div>
    `;
    modalBackdrop.classList.remove('hidden');

    document.getElementById('modalPosCancel').addEventListener('click', closeModal);
    modalBackdrop.querySelectorAll('[data-pos-idx]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const targetIdx = Number(btn.getAttribute('data-pos-idx'));
        if (targetIdx !== currentIdx) {
          const moved = list.splice(currentIdx, 1)[0];
          list.splice(targetIdx, 0, moved);
          const reindexed = list.map((it, idx) => ({ ...it, sortOrder: idx + 1 }));
          if (kind === 'codes') store.codes = reindexed;
          else store.sbs = reindexed;
          saveStore();
        }
        closeModal();
        render();
      });
    });
  }

  // Register Service Worker for 100% Offline Support on iOS Safari
  if ('serviceWorker' in navigator) {
    window.addEventListener('load', () => {
      navigator.serviceWorker.register('./sw.js').catch(() => {
        // Service Worker requires HTTPS or localhost; silently ignore on file://
      });
    });
  }

  // Initial Boot
  applyTheme();
  render();
})();
