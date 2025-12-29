// Exam Stress Analyzer - Web UI (Pure JS)
// Mirrors the logic from StressCalculator.java without altering Java code

// Student session management
let currentStudent = null;

function loadStudentSession() {
  try {
    const stored = localStorage.getItem('currentStudent');
    if (stored) {
      const parsed = JSON.parse(stored);
      if (parsed && parsed.name && parsed.roll) {
        currentStudent = parsed;
        return true;
      } else {
        // Invalid session data, clear it
        clearStudentSession();
      }
    }
  } catch (e) {
    // Corrupted data, clear it
    clearStudentSession();
  }
  return false;
}

function saveStudentSession(name, roll, email) {
  currentStudent = { name, roll, email, loginTime: new Date().toISOString() };
  localStorage.setItem('currentStudent', JSON.stringify(currentStudent));
}

function clearStudentSession() {
  currentStudent = null;
  localStorage.removeItem('currentStudent');
}

const weights = {
  sleep: 25,
  workload: 20,
  preparation: 30,
  anxiety: 20,
  recovery: 5,
};

// Optional backend detection: when served from WebServer (http://localhost:8080)
const backend = {
  base: window.location.origin,
  enabled: false,
};
// Probe backend health to auto-enable server mode
function initBackendDetection() {
  try {
    if (backendStatusEl) {
      backendStatusEl.textContent = 'Checking…';
    }
    fetch(backend.base + '/health')
      .then(r => {
        backend.enabled = !!r.ok;
        if (backendStatusEl) {
          backendStatusEl.classList.remove('status','connected','disconnected');
          backendStatusEl.classList.add('status', backend.enabled ? 'connected' : 'disconnected');
          backendStatusEl.textContent = backend.enabled ? 'Connected' : 'Disconnected';
        }
      })
      .catch(() => {
        backend.enabled = false;
        if (backendStatusEl) {
          backendStatusEl.classList.remove('status','connected');
          backendStatusEl.classList.add('status','disconnected');
          backendStatusEl.textContent = 'Disconnected';
        }
      });
  } catch (_) {}
}

const form = document.getElementById('stressForm');
const inputs = {
  name: document.getElementById('name'),
  roll: document.getElementById('roll'),
  sleep: document.getElementById('sleep'),
  exams: document.getElementById('exams'),
  days: document.getElementById('days'),
  syllabus: document.getElementById('syllabus'),
  study: document.getElementById('study'),
  anxiety: document.getElementById('anxiety'),
  breaks: document.getElementById('breaks'),
};

const scoreEls = {
  liveScore: document.getElementById('liveScore'),
  liveLevel: document.getElementById('liveLevel'),
  score: document.getElementById('score'),
  level: document.getElementById('level'),
};

const barsContainer = document.getElementById('factorBars');
const triggersContainer = document.getElementById('triggers');
const suggestionsList = document.getElementById('suggestions');
const historyContainer = document.getElementById('history');
const timestampEl = document.getElementById('timestamp');
const trendPill = document.getElementById('trendPill');
const backendStatusEl = document.getElementById('backendStatus');
const loadingEl = document.getElementById('loading');
const noticeEl = document.getElementById('notice');

const loginPanel = document.getElementById('loginPanel');
const appPanel = document.getElementById('appPanel');
const loginForm = document.getElementById('loginForm');
const loginNameInput = document.getElementById('loginName');
const loginRollInput = document.getElementById('loginRoll');
const loginEmailInput = document.getElementById('loginEmail');
const studentGreeting = document.getElementById('studentGreeting');
const logoutBtn = document.getElementById('logoutBtn');

const resetBtn = document.getElementById('resetBtn');
const saveSample = document.getElementById('saveSample');
const analyzeBtnTop = document.getElementById('analyzeBtnTop');
const clearHistoryBtn = document.getElementById('clearHistory');
const themeToggleBtn = document.getElementById('themeToggle');

// History stored in localStorage only for the web UI (does not affect Java data)
const HISTORY_KEY = 'stress-history-local';

function format(val, unit = '') {
  return `${parseFloat(val).toFixed(1)}${unit}`;
}

function classify(score) {
  if (score <= 30) return 'LOW';
  if (score <= 55) return 'MODERATE';
  if (score <= 75) return 'HIGH';
  return 'CRITICAL';
}

function setLevelPill(el, level) {
  el.classList.remove('low', 'mod', 'high', 'crit');
  const map = { LOW: 'low', MODERATE: 'mod', HIGH: 'high', CRITICAL: 'crit' };
  el.classList.add(map[level] || 'low');
  el.textContent = level;
}

// Factor calculations mirror the Java logic
function calcSleepImpact(sleep) {
  if (sleep >= 7) return Math.min(5, 2 + (sleep - 7) * 0.5);
  if (sleep >= 5) return 5 + (7 - sleep) * 5;
  if (sleep >= 4) {
    const deficit = 5 - sleep;
    return 15 + deficit * deficit * 2.5;
  }
  const deficit = 4 - sleep;
  return Math.min(22 + deficit * 1.5, weights.sleep);
}

function calcWorkloadImpact(exams, days, study) {
  const examDensity = days === 0 ? exams * 2 : exams / (days + 1);
  let densityImpact;
  if (examDensity <= 0.2) densityImpact = examDensity * 15;
  else if (examDensity <= 0.5) densityImpact = 3 + (examDensity - 0.2) * 20;
  else densityImpact = Math.min(9 + (examDensity - 0.5) * 6, 12);

  let studyImpact;
  if (study <= 6) studyImpact = (6 - study) * 0.8;
  else {
    const excess = study - 6;
    studyImpact = 2 + excess * excess * 0.3;
  }
  studyImpact = Math.min(studyImpact, 8);
  return Math.min(densityImpact + studyImpact, weights.workload);
}

function calcPreparationImpact(syllabus, days) {
  const remaining = 100 - syllabus;
  const incompletionImpact = (remaining / 100) * 15;

  let urgency;
  if (days === 0) urgency = 2.5;
  else if (days <= 3) urgency = 2.0;
  else if (days <= 7) urgency = 1.5;
  else if (days <= 14) urgency = 1.2;
  else urgency = 1.0;

  const requiredDaily = days > 0 ? remaining / days : remaining;
  let gapImpact;
  if (requiredDaily <= 5) gapImpact = requiredDaily * 1.0;
  else if (requiredDaily <= 10) gapImpact = 5 + (requiredDaily - 5) * 1.5;
  else if (requiredDaily <= 20) gapImpact = 12.5 + (requiredDaily - 10) * 0.25;
  else gapImpact = 15;

  return Math.min((incompletionImpact + gapImpact) * urgency, weights.preparation);
}

function calcAnxietyImpact(anxiety) {
  if (anxiety <= 3) return anxiety * 1.5;
  if (anxiety <= 6) return 4.5 + (anxiety - 3) * 2.5;
  if (anxiety <= 8) return 12 + (anxiety - 6) * 3.0;
  return Math.min(18 + (anxiety - 8) * 1.0, weights.anxiety);
}

function calcRecoveryImpact(breaks) {
  if (breaks >= 3 && breaks <= 5) return 0.5;
  if (breaks < 3) return Math.min((3 - breaks) * 1.5, weights.recovery);
  return Math.min(0.5 + (breaks - 5) * 0.5, weights.recovery);
}

function calcInteractionMultiplier({ sleep, anxiety, syllabus, days, study, breaks }) {
  let m = 1.0;
  if (sleep < 5.5 && anxiety >= 7) m += 0.15;
  if (syllabus < 50 && days <= 3) m += 0.10;
  if (study > 8 && breaks < 2) m += 0.05;
  return Math.min(m, 1.3);
}

function detectTriggers(data) {
  const triggers = [];
  const remaining = 100 - data.syllabus;
  if (data.sleep < 5.5) triggers.push('Severe sleep deprivation (<5.5h).');
  if (data.exams > 5 && data.days <= 7) triggers.push('Heavy exam load in short timeframe.');
  if (remaining > 40 && data.days <= 5) triggers.push('Critical preparation gap (>40% incomplete with limited time).');
  if (data.anxiety >= 8) triggers.push('High anxiety (≥8/10).');
  if (data.study > 10) triggers.push('Excessive study hours (>10h).');
  else if (data.study < 2 && remaining > 30) triggers.push('Insufficient study time for remaining syllabus.');
  if (data.breaks < 2 && data.study > 5) triggers.push('Poor recovery (too few breaks).');
  if (data.sleep < 6 && data.study > 8 && data.anxiety >= 7) triggers.push('Burnout risk combo (low sleep + high study + high anxiety).');
  return triggers;
}

function buildSuggestions(data) {
  const out = [];
  const remaining = 100 - data.syllabus;

  if (data.sleep < 6) out.push('Prioritize sleep to at least 7h for memory consolidation.');
  else if (data.sleep > 9) out.push('Optimize sleep; very long sleep may signal low-quality rest.');

  if (data.study > 8) out.push('Cap study at 6-8h; quality over quantity to avoid burnout.');
  else if (data.study < 3 && remaining > 20) out.push('Increase focused study to 4-5h to close the syllabus gap.');

  if (remaining > 30) {
    if (data.days <= 3) out.push('Focus on high-weightage topics; full coverage unlikely.');
    else if (data.days <= 7) out.push(`Plan ~${(remaining / data.days).toFixed(1)}% syllabus per day with active recall.`);
    else out.push('Maintain steady progress; you have room for thorough coverage.');
  }

  if (data.breaks < 3) out.push('Take 5-10 min breaks hourly (Pomodoro 25/5).');
  else if (data.breaks > 6) out.push('Reduce breaks; too many interruptions hurt focus.');

  if (data.anxiety >= 7) {
    out.push('Do 5-minute breathing/meditation before study blocks.');
    out.push('Avoid negative peer talk; keep focus on your plan.');
  }

  if (data.days <= 3 && remaining > 40) {
    out.push('Triage topics: must-know first, skip low priority.');
    out.push('Use active recall and timed practice instead of passive reading.');
  }

  if (data.exams > 4) out.push('Prioritize exams by date and weight; allocate time proportionally.');

  if (data.sleep >= 7 && data.sleep <= 8.5) out.push('Great sleep hygiene—keep it up.');
  if (data.syllabus >= 80 && data.days >= 3) out.push('Strong prep progress—shift focus to revision and practice.');

  return out;
}

function compute(data) {
  const sleepImpact = calcSleepImpact(data.sleep);
  const workloadImpact = calcWorkloadImpact(data.exams, data.days, data.study);
  const prepImpact = calcPreparationImpact(data.syllabus, data.days);
  const anxietyImpact = calcAnxietyImpact(data.anxiety);
  const recoveryImpact = calcRecoveryImpact(data.breaks);

  const base = sleepImpact + workloadImpact + prepImpact + anxietyImpact + recoveryImpact;
  const multiplier = calcInteractionMultiplier(data);
  const score = Math.min(100, base * multiplier);
  const level = classify(score);

  return {
    score,
    level,
    impacts: {
      sleep: sleepImpact,
      workload: workloadImpact,
      preparation: prepImpact,
      anxiety: anxietyImpact,
      recovery: recoveryImpact,
    },
    triggers: detectTriggers(data),
    suggestions: buildSuggestions(data),
  };
}

function renderBars(impacts) {
  barsContainer.innerHTML = '';
  const configs = [
    { key: 'sleep', label: 'Sleep Impact', max: weights.sleep, color: 'linear-gradient(135deg,#3b82f6,#60a5fa)' },
    { key: 'workload', label: 'Workload Impact', max: weights.workload, color: 'linear-gradient(135deg,#06b6d4,#22d3ee)' },
    { key: 'preparation', label: 'Preparation Impact', max: weights.preparation, color: 'linear-gradient(135deg,#f59e0b,#f97316)' },
    { key: 'anxiety', label: 'Anxiety Impact', max: weights.anxiety, color: 'linear-gradient(135deg,#ef4444,#f87171)' },
    { key: 'recovery', label: 'Recovery Impact', max: weights.recovery, color: 'linear-gradient(135deg,#22c55e,#4ade80)' },
  ];

  configs.forEach(cfg => {
    const row = document.createElement('div');
    row.className = 'bar-row';
    const label = document.createElement('span');
    label.textContent = cfg.label;
    const track = document.createElement('div');
    track.className = 'bar-track';
    const fill = document.createElement('div');
    fill.className = 'bar-fill';
    fill.style.width = `${Math.min(100, (impacts[cfg.key] / cfg.max) * 100)}%`;
    fill.style.background = cfg.color;
    track.appendChild(fill);
    const value = document.createElement('span');
    value.textContent = `${impacts[cfg.key].toFixed(2)} / ${cfg.max}`;
    row.append(label, track, value);
    barsContainer.appendChild(row);
  });
}

function renderTriggers(triggers) {
  triggersContainer.innerHTML = '';
  if (!triggers.length) {
    const chip = document.createElement('div');
    chip.className = 'chip green';
    chip.textContent = 'No critical triggers detected.';
    triggersContainer.appendChild(chip);
    return;
  }
  triggers.forEach(t => {
    const chip = document.createElement('div');
    chip.className = 'chip';
    chip.textContent = t;
    triggersContainer.appendChild(chip);
  });
}

function renderSuggestions(list) {
  suggestionsList.innerHTML = '';
  if (!list.length) {
    const li = document.createElement('li');
    li.textContent = 'You are in a stable zone—maintain your current habits.';
    suggestionsList.appendChild(li);
    return;
  }
  list.slice(0, 8).forEach(s => {
    const li = document.createElement('li');
    li.textContent = s;
    suggestionsList.appendChild(li);
  });
}

function saveHistory(entry) {
  const current = JSON.parse(localStorage.getItem(HISTORY_KEY) || '[]');
  // Add current student roll if logged in
  if (currentStudent) entry.roll = currentStudent.roll;
  current.push(entry);
  localStorage.setItem(HISTORY_KEY, JSON.stringify(current.slice(-12))); // keep last 12
}

function loadHistory() {
  const all = JSON.parse(localStorage.getItem(HISTORY_KEY) || '[]');
  // Filter to current student only
  if (currentStudent) {
    return all.filter(h => h.roll === currentStudent.roll);
  }
  return all;
}

function renderHistory() {
  const history = loadHistory();
  historyContainer.innerHTML = '';
  if (!history.length) {
    const p = document.createElement('p');
    p.className = 'muted';
    p.textContent = 'No local attempts yet.';
    historyContainer.appendChild(p);
    trendPill.textContent = 'No history';
    trendPill.className = 'pill outline';
    // Even if local is empty, try backend trend if available
    if (backend.enabled && inputs.roll.value.trim()) {
      updateTrendFromBackend(inputs.roll.value.trim());
    }
    return;
  }

  history.forEach(h => {
    const card = document.createElement('div');
    card.className = 'history-card';
    const levelClass = { LOW: 'low', MODERATE: 'mod', HIGH: 'high', CRITICAL: 'crit' }[h.level] || 'low';
    card.innerHTML = `
      <div class="score-row">
        <span class="score" style="font-size:28px">${h.score.toFixed(1)}</span>
        <span class="denom">/100</span>
      </div>
      <p class="pill ${levelClass}" style="display:inline-flex;">${h.level}</p>
      <p class="muted" style="margin-top:6px;">${h.name || 'Student'} · ${h.roll || ''}</p>
      <p class="muted" style="font-size:12px;">${h.time}</p>
    `;
    historyContainer.appendChild(card);
  });

  // Trend vs previous
  if (history.length >= 2) {
    const prev = history[history.length - 2].score;
    const curr = history[history.length - 1].score;
    const delta = curr - prev;
    trendPill.className = 'pill';
    if (delta > 2) { trendPill.classList.add('high'); trendPill.textContent = `Stress Increasing (+${delta.toFixed(1)})`; }
    else if (delta < -2) { trendPill.classList.add('low'); trendPill.textContent = `Stress Decreasing (${delta.toFixed(1)})`; }
    else { trendPill.classList.add('mod'); trendPill.textContent = 'Stress Stable'; }
  } else {
    // With only one local entry, attempt backend trend for more context
    if (backend.enabled && inputs.roll.value.trim()) {
      updateTrendFromBackend(inputs.roll.value.trim());
    } else {
      trendPill.textContent = 'Need at least 2 attempts for trend';
      trendPill.className = 'pill outline';
    }
  }
}

function updateTimestamp() {
  const now = new Date();
  timestampEl.textContent = now.toLocaleString();
}

function handleCompute(e) {
  e?.preventDefault();
  const data = {
    name: inputs.name.value.trim(),
    roll: inputs.roll.value.trim(),
    sleep: parseFloat(inputs.sleep.value),
    exams: parseInt(inputs.exams.value, 10),
    days: parseInt(inputs.days.value, 10),
    syllabus: parseFloat(inputs.syllabus.value),
    study: parseFloat(inputs.study.value),
    anxiety: parseInt(inputs.anxiety.value, 10),
    breaks: parseInt(inputs.breaks.value, 10),
  };
  // If backend is available, use server analysis; else compute locally
  if (backend.enabled) {
    analyzeViaApi(data);
  } else {
    const result = compute(data);
    const { score, level, impacts, triggers, suggestions } = result;

    // Live mirrors
    scoreEls.liveScore.textContent = score.toFixed(1);
    setLevelPill(scoreEls.liveLevel, level);

    // pulse score
    scoreEls.score.classList.add('pulse');
    setTimeout(() => scoreEls.score.classList.remove('pulse'), 600);
    scoreEls.score.textContent = score.toFixed(1);
    setLevelPill(scoreEls.level, level);

    renderBars(impacts);
    renderTriggers(triggers);
    renderSuggestions(suggestions);
    updateTimestamp();

    const entry = {
      name: data.name,
      roll: data.roll,
      score,
      level,
      time: new Date().toLocaleString(),
    };
    saveHistory(entry);
    renderHistory();
  }
}

function resetForm() {
  form.reset();
  inputs.sleep.value = 7;
  inputs.exams.value = 4;
  inputs.days.value = 7;
  inputs.syllabus.value = 50;
  inputs.study.value = 6;
  inputs.anxiety.value = 5;
  inputs.breaks.value = 3;
  handleCompute(new Event('submit'));
}

function loadSampleHigh() {
  inputs.name.value = 'Sample High Stress';
  inputs.roll.value = 'DEMO-HIGH';
  inputs.sleep.value = 4.5;
  inputs.exams.value = 6;
  inputs.days.value = 4;
  inputs.syllabus.value = 55;
  inputs.study.value = 9;
  inputs.anxiety.value = 8;
  inputs.breaks.value = 1;
  handleCompute(new Event('submit'));
}

let listenersAttached = false;

function attachEventListeners() {
  if (listenersAttached) return; // prevent duplicate listeners
  listenersAttached = true;

  // Theme toggle
  themeToggleBtn?.addEventListener('click', () => {
    const current = document.documentElement.classList.contains('theme-light') ? 'light' : 'dark';
    const next = current === 'dark' ? 'light' : 'dark';
    applyTheme(next);
    localStorage.setItem('theme', next);
  });

  // Number inputs - update computation in real-time
  Object.values(inputs).forEach(inp => {
    if (inp.type === 'number') {
      inp.addEventListener('input', () => {
        handleCompute(new Event('submit'));
      });
    }
  });

  // Form and buttons
  form.addEventListener('submit', (e) => { e.preventDefault(); handleCompute(e); });
  resetBtn.addEventListener('click', resetForm);
  saveSample.addEventListener('click', loadSampleHigh);
  analyzeBtnTop.addEventListener('click', () => handleCompute(new Event('submit')));
  clearHistoryBtn.addEventListener('click', () => { localStorage.removeItem(HISTORY_KEY); renderHistory(); });
  logoutBtn.addEventListener('click', () => { clearStudentSession(); showLogin(); });
  
  // Add keyboard shortcut for logout (Ctrl+Shift+L)
  document.addEventListener('keydown', (e) => {
    if (e.ctrlKey && e.shiftKey && e.key === 'L') {
      e.preventDefault();
      clearStudentSession();
      showLogin();
      console.log('Forced logout via keyboard shortcut');
    }
  });
}

// Attach login form listener immediately (not in attachEventListeners since it's always needed)
loginForm.addEventListener('submit', handleLogin);

function init() {
  console.log('Initializing Stress Analyzer...');
  const savedTheme = localStorage.getItem('theme') || 'dark';
  applyTheme(savedTheme);
  
  // Initialize backend detection after elements are defined
  initBackendDetection();
  
  // Check for URL parameter to force login
  const urlParams = new URLSearchParams(window.location.search);
  if (urlParams.get('login') === 'true') {
    console.log('Forcing login due to URL parameter');
    clearStudentSession();
  }
  
  if (loadStudentSession()) {
    console.log('Found existing session, showing app');
    showApp();
  } else {
    console.log('No session found, showing login');
    showLogin();
  }
}

function showLogin() {
  loginPanel.classList.remove('hidden');
  appPanel.classList.add('hidden');
  loginNameInput.focus();
}

function showApp() {
  loginPanel.classList.add('hidden');
  appPanel.classList.remove('hidden');
  if (currentStudent) {
    inputs.name.value = currentStudent.name;
    inputs.roll.value = currentStudent.roll;
    studentGreeting.textContent = `Welcome, ${currentStudent.name}`;
  }
  // Attach listeners only once
  attachEventListeners();
  renderHistory();
  handleCompute(new Event('submit'));
}

function handleLogin(e) {
  e.preventDefault();
  const name = loginNameInput.value.trim();
  const roll = loginRollInput.value.trim();
  const email = loginEmailInput.value.trim();
  
  if (!name || !roll) {
    alert('Please enter your name and roll number.');
    return;
  }
  
  console.log('Logging in user:', { name, roll, email });
  saveStudentSession(name, roll, email);
  showApp();
}

init();

// Fetch /history from backend and update trend pill when possible
async function updateTrendFromBackend(roll) {
  try {
    const res = await fetch(`${backend.base}/history?roll=${encodeURIComponent(roll)}`);
    if (!res.ok) return;
    const data = await res.json();
    const scores = Array.isArray(data.scores) ? data.scores.map(parseFloat) : [];
    if (scores.length >= 2) {
      const prev = scores[scores.length - 2];
      const curr = scores[scores.length - 1];
      const delta = curr - prev;
      trendPill.className = 'pill';
      if (delta > 2) { trendPill.classList.add('high'); trendPill.textContent = `Stress Increasing (+${delta.toFixed(1)})`; }
      else if (delta < -2) { trendPill.classList.add('low'); trendPill.textContent = `Stress Decreasing (${delta.toFixed(1)})`; }
      else { trendPill.classList.add('mod'); trendPill.textContent = 'Stress Stable'; }
    } else if (scores.length === 1) {
      trendPill.textContent = 'Only 1 backend record for this roll';
      trendPill.className = 'pill outline';
    } else {
      trendPill.textContent = 'No backend history for this roll';
      trendPill.className = 'pill outline';
    }
  } catch (_) {
    // Ignore backend errors silently
  }
}

// Call Java backend to compute and persist analysis
async function analyzeViaApi(data) {
  try {
    const payload = {
      name: data.name,
      roll: data.roll,
      sleep: data.sleep,
      exams: data.exams,
      days: data.days,
      syllabus: data.syllabus,
      study: data.study,
      anxiety: data.anxiety,
      breaks: data.breaks,
    };
    const res = await fetch(backend.base + '/analyze', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    });
    if (!res.ok) throw new Error('API error');
    const out = await res.json();

    const score = parseFloat(out.score);
    const level = out.level;
    const impacts = {
      sleep: parseFloat(out.impacts.sleep),
      workload: parseFloat(out.impacts.workload),
      preparation: parseFloat(out.impacts.preparation),
      anxiety: parseFloat(out.impacts.anxiety),
      recovery: parseFloat(out.impacts.recovery),
    };
    const triggers = Array.isArray(out.triggers) ? out.triggers : [];
    const suggestions = Array.isArray(out.suggestions) ? out.suggestions : [];

    scoreEls.liveScore.textContent = score.toFixed(1);
    setLevelPill(scoreEls.liveLevel, level);
    scoreEls.score.textContent = score.toFixed(1);
    setLevelPill(scoreEls.level, level);
    renderBars(impacts);
    renderTriggers(triggers);
    renderSuggestions(suggestions);
    timestampEl.textContent = out.timestamp || new Date().toLocaleString();

    const entry = {
      name: data.name,
      roll: data.roll,
      score,
      level,
      time: out.timestamp || new Date().toLocaleString(),
    };
    saveHistory(entry);
    renderHistory();
  } catch (err) {
    // Fallback to local compute if API fails
    const result = compute(data);
    const { score, level, impacts, triggers, suggestions } = result;
    scoreEls.liveScore.textContent = score.toFixed(1);
    setLevelPill(scoreEls.liveLevel, level);
    scoreEls.score.textContent = score.toFixed(1);
    setLevelPill(scoreEls.level, level);
    renderBars(impacts);
    renderTriggers(triggers);
    renderSuggestions(suggestions);
    updateTimestamp();
    const entry = { name: data.name, roll: data.roll, score, level, time: new Date().toLocaleString() };
    saveHistory(entry);
    renderHistory();
  }
}

function applyTheme(mode) {
  const root = document.documentElement;
  if (mode === 'light') {
    root.classList.add('theme-light');
    themeToggleBtn && (themeToggleBtn.textContent = '☀️ Light');
  } else {
    root.classList.remove('theme-light');
    themeToggleBtn && (themeToggleBtn.textContent = '🌙 Dark');
  }
}
