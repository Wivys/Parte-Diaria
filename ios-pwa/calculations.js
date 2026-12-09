(function (root) {
  'use strict';

  const MINUTES_PER_DAY = 24 * 60;

  function pad2(n) {
    return String(n).padStart(2, '0');
  }

  function pad3(n) {
    return String(n).padStart(3, '0');
  }

  function round3(value) {
    return Math.round(value * 1000) / 1000;
  }

  function calculateDuration(startMinutes, endMinutes) {
    if (
      typeof startMinutes !== 'number' ||
      typeof endMinutes !== 'number' ||
      startMinutes < 0 ||
      startMinutes >= MINUTES_PER_DAY ||
      endMinutes < 0 ||
      endMinutes >= MINUTES_PER_DAY
    ) {
      return null;
    }
    if (startMinutes === endMinutes) return null;
    if (endMinutes > startMinutes) {
      return { minutes: endMinutes - startMinutes, crossesMidnight: false };
    }
    return {
      minutes: MINUTES_PER_DAY - startMinutes + endMinutes,
      crossesMidnight: true
    };
  }

  function formatMinutesAsClock(totalMinutes) {
    const safe = ((totalMinutes % MINUTES_PER_DAY) + MINUTES_PER_DAY) % MINUTES_PER_DAY;
    return `${pad2(Math.floor(safe / 60))}:${pad2(safe % 60)}`;
  }

  function formatDurationAsClock(totalMinutes) {
    const safe = Math.max(0, totalMinutes || 0);
    return `${pad2(Math.floor(safe / 60))}:${pad2(safe % 60)}`;
  }

  function formatDurationCompact(totalMinutes) {
    const safe = Math.max(0, totalMinutes || 0);
    return `${pad2(Math.floor(safe / 60))}h${pad2(safe % 60)}`;
  }

  function parseClockInput(raw) {
    if (typeof raw !== 'string') return null;
    const trimmed = raw.trim();
    if (!trimmed) return null;
    let hours;
    let mins;
    if (trimmed.includes(':')) {
      const parts = trimmed.split(':');
      if (parts.length !== 2) return null;
      if (!parts[0] || parts[1].length !== 2) return null;
      if (!/^\d+$/.test(parts[0]) || !/^\d+$/.test(parts[1])) return null;
      hours = parseInt(parts[0], 10);
      mins = parseInt(parts[1], 10);
    } else {
      if (!/^\d+$/.test(trimmed)) return null;
      if (trimmed.length === 3) {
        hours = parseInt(trimmed.slice(0, 1), 10);
        mins = parseInt(trimmed.slice(1, 3), 10);
      } else if (trimmed.length === 4) {
        hours = parseInt(trimmed.slice(0, 2), 10);
        mins = parseInt(trimmed.slice(2, 4), 10);
      } else {
        return null;
      }
    }
    if (hours < 0 || hours > 23 || mins < 0 || mins > 59) return null;
    return hours * 60 + mins;
  }

  function parseKmInput(raw) {
    if (typeof raw !== 'string') return null;
    const cleaned = raw.trim().replace(/\s+/g, '');
    if (!cleaned) return null;
    if (cleaned.includes('+')) {
      const parts = cleaned.split('+');
      if (parts.length !== 2) return null;
      if (!parts[0] || !/^\d+$/.test(parts[0]) || !/^\d*$/.test(parts[1])) return null;
      if (parts[1].length > 3) return null;
      const km = parseInt(parts[0], 10);
      const meters = parts[1] ? parseInt(parts[1].padEnd(3, '0'), 10) : 0;
      return (km * 1000 + meters) / 1000;
    }
    if (cleaned.includes('.') || cleaned.includes(',')) {
      const parsed = Number(cleaned.replace(',', '.'));
      if (!Number.isFinite(parsed) || parsed < 0) return null;
      return round3(parsed);
    }
    if (!/^\d+$/.test(cleaned)) return null;
    let kmPart;
    let metersPart;
    if (cleaned.length <= 3) {
      kmPart = parseInt(cleaned, 10);
      metersPart = 0;
    } else if (cleaned.length <= 6) {
      kmPart = parseInt(cleaned.slice(0, 3), 10);
      metersPart = parseInt(cleaned.slice(3).padEnd(3, '0'), 10);
    } else {
      const split = cleaned.length - 3;
      kmPart = parseInt(cleaned.slice(0, split), 10);
      metersPart = parseInt(cleaned.slice(split), 10);
    }
    return (kmPart * 1000 + metersPart) / 1000;
  }

  function calculateKmTotal(kmInitial, kmFinal) {
    const iniMeters = Math.round(Math.abs(kmInitial) * 1000);
    const finMeters = Math.round(Math.abs(kmFinal) * 1000);
    return Math.abs(finMeters - iniMeters) / 1000;
  }

  function formatKm(value) {
    const totalMeters = Math.round(Math.abs(value || 0) * 1000);
    const kmPart = Math.floor(totalMeters / 1000);
    const metersPart = totalMeters % 1000;
    return `${pad3(kmPart)}+${pad3(metersPart)}`;
  }

  function formatKmTotal(value) {
    const rounded = round3(Math.abs(value || 0));
    return rounded.toFixed(3);
  }

  function kmToRawDigits(value) {
    const totalMeters = Math.round(Math.abs(value || 0) * 1000);
    const kmPart = Math.floor(totalMeters / 1000);
    const metersPart = totalMeters % 1000;
    return `${pad3(kmPart)}${pad3(metersPart)}`;
  }

  function formatKmDigitsForDisplay(digits) {
    const clean = String(digits || '').replace(/\D/g, '').slice(0, 7);
    if (clean.length <= 3) return clean;
    if (clean.length <= 6) return `${clean.slice(0, 3)}+${clean.slice(3)}`;
    const split = clean.length - 3;
    return `${clean.slice(0, split)}+${clean.slice(split)}`;
  }

  function todayDateIso() {
    const now = new Date();
    return `${now.getFullYear()}-${pad2(now.getMonth() + 1)}-${pad2(now.getDate())}`;
  }

  function shiftDateIso(dateIso, daysDelta) {
    const parts = String(dateIso || '').split('-').map(Number);
    if (parts.length !== 3 || parts.some(Number.isNaN)) return todayDateIso();
    const d = new Date(parts[0], parts[1] - 1, parts[2]);
    d.setDate(d.getDate() + daysDelta);
    return `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`;
  }

  function formatDateNumeric(dateIso) {
    const parts = String(dateIso || '').split('-');
    if (parts.length !== 3) return dateIso || '';
    return `${parts[2]}/${parts[1]}/${parts[0]}`;
  }

  function formatDateFriendly(dateIso) {
    const parts = String(dateIso || '').split('-').map(Number);
    if (parts.length !== 3 || parts.some(Number.isNaN)) return dateIso || '';
    const d = new Date(parts[0], parts[1] - 1, parts[2]);
    const days = ['Dom', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb'];
    return `${days[d.getDay()]}, ${pad2(parts[2])}/${pad2(parts[1])}/${parts[0]}`;
  }

  function draftToDailyEntryOrNull(dateIso, draft, codes) {
    if (!draft) return null;
    const cleanCode = String(draft.code || '').trim().toUpperCase();
    if (!cleanCode) return null;
    const startMin = parseClockInput(draft.startTime);
    const endMin = parseClockInput(draft.endTime);
    if (startMin === null || endMin === null) return null;
    const duration = calculateDuration(startMin, endMin);
    if (!duration) return null;
    const matched = (codes || []).find((c) => c.code.toUpperCase() === cleanCode);
    return {
      id: 0,
      dateIso,
      code: matched ? matched.code : cleanCode,
      codeLabel: matched ? matched.label : '',
      codeCategory: matched ? matched.category : 'apoio',
      description: String(draft.description || '').trim(),
      startMinutes: startMin,
      endMinutes: endMin,
      durationMinutes: duration.minutes,
      crossesMidnight: duration.crossesMidnight
    };
  }

  function summarizeByCode(entries) {
    const map = new Map();
    (entries || []).forEach((entry) => {
      const key = entry.code;
      const existing = map.get(key);
      if (existing) {
        existing.totalMinutes += entry.durationMinutes;
        existing.count += 1;
      } else {
        map.set(key, {
          code: entry.code,
          label: entry.codeLabel || '',
          category: entry.codeCategory || 'apoio',
          totalMinutes: entry.durationMinutes,
          count: 1
        });
      }
    });
    return Array.from(map.values());
  }

  function formatProductionShareText(dateIso, entries, productions, totalProductionKm) {
    const lines = [];
    lines.push(`INFORMAÇÕES REFERENTES A PRODUÇÃO DIA ${formatDateNumeric(dateIso)}`);
    lines.push('');
    if (!entries || entries.length === 0) {
      lines.push('Nenhum apontamento registrado.');
    } else {
      entries.forEach((entry) => {
        const start = formatMinutesAsClock(entry.startMinutes);
        const end = formatMinutesAsClock(entry.endMinutes);
        const nextDay = entry.crossesMidnight ? ' (+1d)' : '';
        const duration = formatDurationCompact(entry.durationMinutes);
        const desc = String(entry.description || '').trim();
        const codeAndDesc = desc ? `${entry.code} - ${desc}` : entry.code;
        lines.push(`${codeAndDesc} | ${start} - ${end}${nextDay} | ${duration}`);
      });
    }
    lines.push('');
    lines.push('RESUMO DA PRODUÇÃO (KM)');
    if (!productions || productions.length === 0) {
      lines.push('Nenhum trecho de KM registrado.');
    } else {
      productions.forEach((prod) => {
        const sb = String(prod.sb || '').trim() || 'SB';
        lines.push(
          `${sb} | ${formatKm(prod.kmInitial)} → ${formatKm(prod.kmFinal)} | ${formatKmTotal(prod.kmTotal)} km`
        );
      });
    }
    lines.push(`PRODUÇÃO TOTAL (KM): ${formatKmTotal(totalProductionKm)} km`);
    return lines.join('\n');
  }

  const api = {
    round3,
    calculateDuration,
    formatMinutesAsClock,
    formatDurationAsClock,
    formatDurationCompact,
    parseClockInput,
    parseKmInput,
    calculateKmTotal,
    formatKm,
    formatKmTotal,
    kmToRawDigits,
    formatKmDigitsForDisplay,
    todayDateIso,
    shiftDateIso,
    formatDateNumeric,
    formatDateFriendly,
    draftToDailyEntryOrNull,
    summarizeByCode,
    formatProductionShareText
  };

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = api;
  } else {
    root.FieldCalculations = api;
  }
})(typeof window !== 'undefined' ? window : globalThis);
