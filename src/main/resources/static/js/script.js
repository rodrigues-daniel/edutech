/* =====================================================
   EDUTECH — script.js
   ===================================================== */

/* --- Storage helpers --- */
const store = {
  get: (k) => localStorage.getItem(k),
  set: (k, v) => localStorage.setItem(k, v),
};

/* --- Theme --- */
const Theme = {
  init() {
    this.apply(store.get('et-theme') || 'light');
  },
  toggle() {
    const next = document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark';
    this.apply(next);
  },
  apply(t) {
    document.documentElement.dataset.theme = t;
    document.getElementById('theme-link').href = '/css/' + t + '.css';
    store.set('et-theme', t);
    const btn = document.getElementById('btn-theme');
    if (btn) btn.textContent = t === 'light' ? '◑' : '◐';
  },
};

/* --- Identity --- */
const Identity = {
  userId() {
    let v = store.get('et-uid');
    if (!v) { v = 'u' + Date.now(); store.set('et-uid', v); }
    return v;
  },
  sessionId() {
    let v = store.get('et-sid');
    if (!v) { v = 's' + Date.now() + Math.random().toString(36).slice(2, 6); store.set('et-sid', v); }
    return v;
  },
};

/* --- HTTP --- */
const Http = {
  async request(path, opts = {}) {
    const r = await fetch('/api' + path, {
      headers: { 'Content-Type': 'application/json' },
      ...opts,
    });
    if (!r.ok) {
      const e = await r.json().catch(() => ({}));
      throw new Error(e.message || r.statusText);
    }
    return r.json();
  },
  get:    (p)    => Http.request(p),
  post:   (p, b) => Http.request(p, { method: 'POST',   body: JSON.stringify(b) }),
  delete: (p)    => Http.request(p, { method: 'DELETE' }),
};

/* --- Router --- */
const Router = {
  _routes: {},
  register(hash, fn) { this._routes[hash] = fn; },
  go(hash) { location.hash = hash; },
  handle() {
    const hash = location.hash.replace('#', '') || 'dashboard';
    const view = document.getElementById('view');
    if (!view) return;
    const fn = this._routes[hash];
    if (fn) fn(view);
    else view.innerHTML = '<p class="empty-state">Página não encontrada.</p>';
    document.querySelectorAll('[data-route]').forEach(el =>
      el.classList.toggle('active', el.dataset.route === hash));
    const label = document.querySelector('[data-route="' + hash + '"]')?.textContent.trim() || hash;
    const title = document.getElementById('page-title');
    if (title) title.textContent = label;
  },
};

window.addEventListener('hashchange', () => Router.handle());

/* --- Toast --- */
const Toast = {
  show(msg, type = 'info') {
    let c = document.querySelector('.toast-container');
    if (!c) {
      c = document.createElement('div');
      c.className = 'toast-container';
      document.body.appendChild(c);
    }
    const t = document.createElement('div');
    t.className = 'toast ' + type;
    t.textContent = msg;
    c.appendChild(t);
    requestAnimationFrame(() => t.classList.add('in'));
    setTimeout(() => {
      t.classList.remove('in');
      setTimeout(() => t.remove(), 250);
    }, 3500);
  },
};

/* --- Helpers --- */
function esc(s) {
  return String(s ?? '').replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
}

function fmtDate(s) {
  if (!s) return '—';
  return new Date(s).toLocaleDateString('pt-BR', { day: '2-digit', month: 'short', year: 'numeric' });
}

function diffBadge(d) {
  const map = { EASY: ['Fácil', 'ok'], MEDIUM: ['Médio', 'warn'], HARD: ['Difícil', 'err'] };
  const [l, c] = map[d] || ['—', 'neu'];
  return `<span class="badge badge-${c}">${l}</span>`;
}

function spinner(el) {
  el.innerHTML = '<div class="spinner-wrap"><div class="spinner"></div></div>';
}

/* --- Streaming SSE --- */
function streamChat(sessionId, message, { onToken, onDone, onError }) {
  const url = '/api/ai/chat/stream?sessionId=' + encodeURIComponent(sessionId) +
              '&message=' + encodeURIComponent(message);
  const es = new EventSource(url);
  es.onmessage = e => {
    if (e.data === '[DONE]') { es.close(); onDone?.(); }
    else onToken?.(e.data);
  };
  es.onerror = err => { es.close(); onError?.(err); };
  return () => es.close();
}

/* --- Chat Widget --- */
function mountChat(container, sessionId) {
  container.innerHTML = `
    <div class="chat-messages" id="cm-${sessionId}"></div>
    <div class="chat-input-row">
      <textarea class="chat-textarea" id="ct-${sessionId}" rows="1"
        placeholder="Pergunte sobre o conteúdo do edital…"></textarea>
      <button class="chat-send" id="cs-${sessionId}" aria-label="Enviar">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none"
          stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
          <line x1="22" y1="2" x2="11" y2="13"/>
          <polygon points="22 2 15 22 11 13 2 9 22 2"/>
        </svg>
      </button>
    </div>`;

  const box = document.getElementById('cm-' + sessionId);
  const inp = document.getElementById('ct-' + sessionId);
  const btn = document.getElementById('cs-' + sessionId);

  function addMsg(role, text, typing) {
    const d = document.createElement('div');
    d.className = 'chat-msg ' + role + (typing ? ' typing' : '');
    d.innerHTML = `<div class="chat-bubble">${esc(text)}</div>`;
    box.appendChild(d);
    box.scrollTop = box.scrollHeight;
    return d.querySelector('.chat-bubble');
  }

  function send() {
    const text = inp.value.trim();
    if (!text || btn.disabled) return;
    inp.value = '';
    inp.style.height = 'auto';
    btn.disabled = true;
    addMsg('user', text);
    const bubble = addMsg('assistant', '', true);
    let acc = '';
    streamChat(sessionId, text, {
      onToken: tk => {
        acc += tk;
        bubble.textContent = acc;
        box.scrollTop = box.scrollHeight;
      },
      onDone: () => {
        bubble.closest('.chat-msg').classList.remove('typing');
        btn.disabled = false;
        inp.focus();
      },
      onError: () => {
        bubble.textContent = 'Erro ao obter resposta. Tente novamente.';
        bubble.style.color = 'var(--c-err)';
        btn.disabled = false;
      },
    });
  }

  btn.addEventListener('click', send);
  inp.addEventListener('keydown', e => {
    if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); send(); }
  });
  inp.addEventListener('input', () => {
    inp.style.height = 'auto';
    inp.style.height = Math.min(inp.scrollHeight, 130) + 'px';
  });
}

/* --- Generator Widget --- */
function mountGenerator(container) {
  const tabs = ['Flashcard', 'Mnemônico', 'Resumo', 'Questão'];
  const forms = [
    `<div class="field"><div class="field-label">Tema</div>
      <input id="g0" class="inp" placeholder="Ex: Direito Administrativo — Ato Administrativo"></div>`,
    `<div class="field"><div class="field-label">Conteúdo para memorizar</div>
      <textarea id="g0" class="inp" rows="3" placeholder="Ex: Princípios LIMPE"></textarea></div>`,
    `<div class="field"><div class="field-label">Texto para resumir</div>
      <textarea id="g0" class="inp" rows="4" placeholder="Cole o conteúdo aqui…"></textarea></div>`,
    `<div class="field"><div class="field-label">Disciplina</div>
       <input id="g0" class="inp" placeholder="Direito Constitucional" style="margin-bottom:8px"></div>
     <div class="field" style="margin-top:8px"><div class="field-label">Tema</div>
       <input id="g1" class="inp" placeholder="Direitos Fundamentais" style="margin-bottom:8px"></div>
     <div class="field" style="margin-top:8px"><div class="field-label">Dificuldade</div>
       <select id="g2" class="inp">
         <option value="EASY">Fácil</option>
         <option value="MEDIUM" selected>Médio</option>
         <option value="HARD">Difícil</option>
       </select></div>`,
  ];

  let cur = 0;

  container.innerHTML = `
    <div class="gen-tabs" id="gtabs">
      ${tabs.map((t, i) => `<button class="gen-tab${i === 0 ? ' active' : ''}" data-i="${i}">${t}</button>`).join('')}
    </div>
    <div id="gbody"></div>
    <div class="gen-output" id="gout"></div>`;

  function renderForm(i) {
    cur = i;
    document.getElementById('gout').style.display = 'none';
    document.getElementById('gbody').innerHTML =
      forms[i] + `<button class="btn btn-primary" id="gbtn" style="margin-top:14px">Gerar</button>`;

    document.getElementById('gbtn').addEventListener('click', async () => {
      const gbtn = document.getElementById('gbtn');
      gbtn.disabled = true;
      gbtn.textContent = 'Gerando…';
      try {
        let res;
        const endpoints = ['/ai/generate/flashcard', '/ai/generate/mnemonic', '/ai/generate/summary', '/ai/generate/question'];
        if (cur === 0) res = await Http.post(endpoints[0], { topic: document.getElementById('g0').value });
        else if (cur === 1) res = await Http.post(endpoints[1], { content: document.getElementById('g0').value });
        else if (cur === 2) res = await Http.post(endpoints[2], { content: document.getElementById('g0').value });
        else res = await Http.post(endpoints[3], {
          subject:    document.getElementById('g0').value,
          topic:      document.getElementById('g1').value,
          difficulty: document.getElementById('g2').value,
        });
        const out = document.getElementById('gout');
        out.style.display = 'block';
        out.textContent = res.result || JSON.stringify(res);
      } catch (e) {
        Toast.show(e.message, 'err');
      } finally {
        const b = document.getElementById('gbtn');
        if (b) { b.disabled = false; b.textContent = 'Gerar'; }
      }
    });
  }

  document.getElementById('gtabs').addEventListener('click', e => {
    const t = e.target.closest('.gen-tab');
    if (!t) return;
    document.querySelectorAll('.gen-tab').forEach(x => x.classList.remove('active'));
    t.classList.add('active');
    renderForm(+t.dataset.i);
  });

  renderForm(0);
}

/* --- Pomodoro --- */
const Pom = {
  _timer: null, _left: 0, _sid: null,
  start(userId, subject, min) {
    this._left = min * 60;
    Http.post('/pomodoro/start', { userId, subject, durationMin: min })
      .then(r => { this._sid = r.sessionId; this._tick(); })
      .catch(e => Toast.show(e.message, 'err'));
  },
  _tick() {
    this._update();
    if (this._left <= 0) { this._done(); return; }
    this._timer = setTimeout(() => { this._left--; this._tick(); }, 1000);
  },
  _done() {
    clearTimeout(this._timer);
    if (this._sid) {
      Http.request('/pomodoro/' + this._sid + '/finish', { method: 'POST' }).catch(() => {});
      this._sid = null;
    }
    Toast.show('Pomodoro concluído!', 'ok');
    this._update();
  },
  stop() {
    clearTimeout(this._timer);
    if (this._sid) {
      Http.request('/pomodoro/' + this._sid + '/finish', { method: 'POST' }).catch(() => {});
      this._sid = null;
    }
  },
  _update() {
    const el = document.getElementById('pom-time');
    if (!el) return;
    const m = String(Math.floor(this._left / 60)).padStart(2, '0');
    const s = String(this._left % 60).padStart(2, '0');
    el.textContent = m + ':' + s;
    const f = document.querySelector('.pom-fill');
    if (f) f.style.strokeDashoffset = 283 * (1 - this._left / (25 * 60));
  },
};

function mountPom(container) {
  container.innerHTML = `
    <div class="pom-wrap">
      <div class="pom-ring-wrap">
        <svg width="120" height="120" viewBox="0 0 100 100">
          <circle class="pom-track" cx="50" cy="50" r="45"/>
          <circle class="pom-fill"  cx="50" cy="50" r="45"/>
        </svg>
        <div class="pom-time" id="pom-time">25:00</div>
      </div>
      <div class="pom-btns">
        <button class="btn btn-primary" id="pom-start">Iniciar</button>
        <button class="btn btn-ghost"   id="pom-stop">Parar</button>
      </div>
    </div>`;

  document.getElementById('pom-start').addEventListener('click', () => {
    const sub = document.getElementById('pom-sub')?.value || '';
    const dur = parseInt(document.getElementById('pom-dur')?.value || '25');
    Pom.start(Identity.userId(), sub, dur);
    Toast.show('Pomodoro iniciado!', 'ok');
  });

  document.getElementById('pom-stop').addEventListener('click', () => {
    Pom.stop();
    const el = document.getElementById('pom-time');
    if (el) el.textContent = '25:00';
    const f = document.querySelector('.pom-fill');
    if (f) f.style.strokeDashoffset = 0;
    Toast.show('Pomodoro interrompido.', 'info');
  });
}

/* --- Question helpers --- */
function buildQCard(q) {
  return `
    <div class="q-item">
      <div class="q-meta">
        <span class="badge badge-info">${esc(q.subject || '')}</span>
        ${q.topic ? `<span class="badge badge-neu">${esc(q.topic)}</span>` : ''}
        ${diffBadge(q.difficulty)}
      </div>
      <div class="q-body">${esc(q.content)}</div>
      <div class="alt-list">
        ${(q.alternatives || []).map(a => `
          <button class="alt-btn"
            data-l="${esc(a.letter)}"
            data-c="${esc(q.correctAlternativeId)}"
            data-e="${esc(q.explanation || '')}">
            <span class="alt-letter">${esc(a.letter)}</span>
            <span>${esc(a.content)}</span>
          </button>`).join('')}
      </div>
      <div class="q-exp" id="qexp-${q.id}"></div>
    </div>`;
}

function bindQCards(container) {
  container.querySelectorAll('.alt-btn').forEach(btn => {
    btn.addEventListener('click', () => {
      const card = btn.closest('.q-item');
      card.querySelectorAll('.alt-btn').forEach(b => {
        b.disabled = true;
        if (b.dataset.l === b.dataset.c) b.classList.add('correct');
        else if (b === btn) b.classList.add('wrong');
      });
      const exp = card.querySelector('.q-exp');
      if (btn.dataset.e && exp) {
        exp.textContent = btn.dataset.e;
        exp.classList.add('show');
      }
    });
  });
}

/* =====================================================
   PAGES
   ===================================================== */

Router.register('dashboard', async el => {
  spinner(el);
  try {
    const dash = await Http.get('/admin/dashboard').catch(() => ({}));
    const stats = [
      { v: dash.totalQuestions  || 0, l: 'Questões' },
      { v: dash.totalSimulados  || 0, l: 'Simulados' },
      { v: dash.totalAiSessions || 0, l: 'Sessões IA' },
      { v: dash.totalPalaces    || 0, l: 'Palácios' },
    ];
    el.innerHTML = `
      <div class="stats-grid section-gap">
        ${stats.map(s => `
          <div class="stat-card">
            <div class="stat-val">${s.v}</div>
            <div class="stat-lbl">${s.l}</div>
          </div>`).join('')}
      </div>
      <div class="grid-2 section-gap">
        <div class="card">
          <div class="card-label">Desempenho por disciplina</div>
          <div class="prog-list" id="prog-list">
            <div class="empty-state">Responda questões para ver seu progresso.</div>
          </div>
        </div>
        <div class="card">
          <div class="card-label">Pomodoro</div>
          <div id="pom-dash"></div>
          <div style="margin-top:14px">
            <div class="field section-gap">
              <div class="field-label">Disciplina</div>
              <input id="pom-sub" class="inp" placeholder="Ex: Direito Administrativo">
            </div>
            <div class="field">
              <div class="field-label">Duração (min)</div>
              <input id="pom-dur" class="inp" type="number" value="25" min="1" max="60">
            </div>
          </div>
        </div>
      </div>
      <div class="card">
        <div class="card-label">Chat rápido</div>
        <div id="chat-dash"></div>
      </div>`;

    mountPom(document.getElementById('pom-dash'));
    mountChat(document.getElementById('chat-dash'), Identity.sessionId() + '-dash');
  } catch (e) {
    el.innerHTML = `<div class="empty-state" style="color:var(--c-err)">${esc(e.message)}</div>`;
  }
});

Router.register('questions', async el => {
  el.innerHTML = `
    <div class="card section-gap">
      <div class="row">
        <div class="field" style="flex:1;min-width:150px">
          <div class="field-label">Disciplina</div>
          <input id="qsub" class="inp" placeholder="Todas">
        </div>
        <div class="field" style="min-width:130px">
          <div class="field-label">Dificuldade</div>
          <select id="qdif" class="inp">
            <option value="">Todas</option>
            <option value="EASY">Fácil</option>
            <option value="MEDIUM">Médio</option>
            <option value="HARD">Difícil</option>
          </select>
        </div>
        <button class="btn btn-primary" id="qfbtn" style="flex-shrink:0">Filtrar</button>
      </div>
    </div>
    <div id="qlist"></div>`;

  async function loadQ() {
    const list = document.getElementById('qlist');
    if (!list) return;
    spinner(list);
    const p = new URLSearchParams({ limit: 10, offset: 0 });
    const s = document.getElementById('qsub')?.value;
    const d = document.getElementById('qdif')?.value;
    if (s) p.set('subject', s);
    if (d) p.set('difficulty', d);
    try {
      const qs = await Http.get('/questions?' + p);
      if (!qs.length) { list.innerHTML = '<div class="empty-state">Nenhuma questão encontrada.</div>'; return; }
      list.innerHTML = qs.map(q => buildQCard(q)).join('');
      bindQCards(list);
    } catch (e) {
      list.innerHTML = `<div class="empty-state" style="color:var(--c-err)">${esc(e.message)}</div>`;
    }
  }

  document.getElementById('qfbtn')?.addEventListener('click', loadQ);
  loadQ();
});

Router.register('simulados', async el => {
  el.innerHTML = `
    <div class="card section-gap">
      <div class="card-label">Novo simulado</div>
      <div class="row">
        <div class="field" style="flex:1;min-width:150px">
          <div class="field-label">Título</div>
          <input id="stit" class="inp" placeholder="Simulado CESPE 2024">
        </div>
        <div class="field" style="flex:1;min-width:140px">
          <div class="field-label">Disciplina</div>
          <input id="ssub" class="inp" placeholder="Opcional">
        </div>
        <div class="field" style="width:90px">
          <div class="field-label">Questões</div>
          <input id="sqtd" class="inp" type="number" value="10" min="1" max="50">
        </div>
        <button class="btn btn-primary" id="scbtn" style="flex-shrink:0">Criar</button>
      </div>
    </div>
    <div class="card">
      <div class="card-label">Seus simulados</div>
      <div id="slist"></div>
    </div>`;

  async function loadS() {
    const l = document.getElementById('slist');
    if (!l) return;
    spinner(l);
    try {
      const ss = await Http.get('/simulados?userId=' + Identity.userId());
      if (!ss.length) { l.innerHTML = '<div class="empty-state">Nenhum simulado ainda.</div>'; return; }
      l.innerHTML = `
        <div class="table-wrap">
          <table class="tbl">
            <thead><tr>
              <th>Título</th><th>Disciplina</th><th>Status</th><th>Data</th>
            </tr></thead>
            <tbody>
              ${ss.map(s => `<tr>
                <td>${esc(s.title)}</td>
                <td>${esc(s.subject || '—')}</td>
                <td>${s.status === 'FINISHED'
                  ? '<span class="badge badge-ok">Concluído</span>'
                  : '<span class="badge badge-warn">Pendente</span>'}</td>
                <td style="color:var(--c-text-3)">${fmtDate(s.createdAt)}</td>
              </tr>`).join('')}
            </tbody>
          </table>
        </div>`;
    } catch (e) {
      l.innerHTML = `<div class="empty-state" style="color:var(--c-err)">${esc(e.message)}</div>`;
    }
  }

  document.getElementById('scbtn')?.addEventListener('click', async () => {
    const btn = document.getElementById('scbtn');
    btn.disabled = true; btn.textContent = 'Criando…';
    try {
      await Http.post('/simulados', {
        userId:         Identity.userId(),
        title:          document.getElementById('stit').value || 'Simulado',
        subject:        document.getElementById('ssub').value || null,
        totalQuestions: parseInt(document.getElementById('sqtd').value) || 10,
      });
      Toast.show('Simulado criado!', 'ok');
      loadS();
    } catch (e) {
      Toast.show(e.message, 'err');
    } finally {
      btn.disabled = false; btn.textContent = 'Criar';
    }
  });

  loadS();
});

Router.register('revision', async el => {
  spinner(el);
  try {
    const items = await Http.get('/questions/review?userId=' + Identity.userId() + '&subject=').catch(() => []);
    if (!items.length) {
      el.innerHTML = '<div class="card"><div class="empty-state">Nada para revisar hoje. Volte amanhã!</div></div>';
      return;
    }
    el.innerHTML = '<div class="card-label section-gap">Questões para revisar hoje</div>' + items.map(q => buildQCard(q)).join('');
    bindQCards(el);
  } catch (e) {
    el.innerHTML = `<div class="empty-state" style="color:var(--c-err)">${esc(e.message)}</div>`;
  }
});

Router.register('theory', async el => {
  spinner(el);
  try {
    const items = await Http.get('/theory?limit=20&offset=0');
    if (!items.length) {
      el.innerHTML = '<div class="card"><div class="empty-state">Nenhum conteúdo teórico cadastrado.</div></div>';
      return;
    }
    el.innerHTML = items.map(t => `
      <div class="card section-gap">
        <div class="q-meta">
          <span class="badge badge-info">${esc(t.subject)}</span>
          ${t.topic ? `<span class="badge badge-neu">${esc(t.topic)}</span>` : ''}
        </div>
        <div style="font-size:15px;font-weight:600;margin-bottom:9px">${esc(t.title)}</div>
        <div style="font-size:13.5px;line-height:1.7;color:var(--c-text-2)">
          ${esc((t.body || '').slice(0, 300))}${(t.body || '').length > 300 ? '…' : ''}
        </div>
      </div>`).join('');
  } catch (e) {
    el.innerHTML = `<div class="empty-state" style="color:var(--c-err)">${esc(e.message)}</div>`;
  }
});

Router.register('palace', async el => {
  spinner(el);
  try {
    const ps = await Http.get('/memory/palaces?userId=' + Identity.userId());
    el.innerHTML = `
      <div class="card section-gap">
        <div class="card-label">Criar novo palácio</div>
        <div class="row">
          <div class="field" style="flex:1;min-width:160px">
            <div class="field-label">Nome</div>
            <input id="pname" class="inp" placeholder="Minha casa de infância">
          </div>
          <div class="field" style="flex:2;min-width:200px">
            <div class="field-label">Descrição</div>
            <input id="pdesc" class="inp" placeholder="Ambiente familiar e seguro">
          </div>
          <button class="btn btn-primary" id="pcbtn" style="flex-shrink:0">Criar</button>
        </div>
      </div>
      <div class="card">
        <div class="card-label">Seus palácios (${ps.length})</div>
        ${ps.length === 0
          ? '<div class="empty-state">Nenhum palácio criado ainda.</div>'
          : ps.map(p => `
            <div style="padding:12px 0;border-bottom:1px solid var(--c-border)">
              <div style="font-weight:600;font-size:14px">${esc(p.name)}</div>
              ${p.description ? `<div style="font-size:12.5px;color:var(--c-text-3);margin-top:3px">${esc(p.description)}</div>` : ''}
            </div>`).join('')}
      </div>`;

    document.getElementById('pcbtn')?.addEventListener('click', async () => {
      const btn = document.getElementById('pcbtn');
      btn.disabled = true; btn.textContent = 'Criando…';
      try {
        await Http.post('/memory/palaces', {
          userId:      Identity.userId(),
          name:        document.getElementById('pname').value,
          description: document.getElementById('pdesc').value,
          rooms:       [],
        });
        Toast.show('Palácio criado!', 'ok');
        Router.go('palace');
      } catch (e) {
        Toast.show(e.message, 'err');
      } finally {
        btn.disabled = false; btn.textContent = 'Criar';
      }
    });
  } catch (e) {
    el.innerHTML = `<div class="empty-state" style="color:var(--c-err)">${esc(e.message)}</div>`;
  }
});

Router.register('pomodoro', el => {
  el.innerHTML = `
    <div class="card" style="max-width:380px;margin:0 auto">
      <div class="card-label">Técnica Pomodoro</div>
      <div id="pom-main"></div>
      <div class="field" style="margin-top:16px">
        <div class="field-label">Disciplina</div>
        <input id="pom-sub" class="inp" placeholder="Direito Administrativo">
      </div>
      <div class="field" style="margin-top:10px">
        <div class="field-label">Duração (minutos)</div>
        <input id="pom-dur" class="inp" type="number" value="25" min="1" max="60">
      </div>
    </div>`;
  mountPom(document.getElementById('pom-main'));
});

Router.register('chat', el => {
  el.innerHTML = `
    <div class="card">
      <div class="card-label">Chat com IA local (Ollama)</div>
      <div id="chat-main"></div>
    </div>`;
  mountChat(document.getElementById('chat-main'), Identity.sessionId());
});

Router.register('generate', el => {
  el.innerHTML = `
    <div class="card">
      <div class="card-label">Gerador de conteúdo com IA</div>
      <div id="gen-main"></div>
    </div>`;
  mountGenerator(document.getElementById('gen-main'));
});

Router.register('agent', el => {
  el.innerHTML = `
    <div class="grid-2">
      <div class="card">
        <div class="card-label">Análise de desempenho</div>
        <p style="font-size:13px;color:var(--c-text-2);margin-bottom:14px;line-height:1.6">
          O agente analisa seu histórico e identifica pontos fracos.
        </p>
        <button class="btn btn-primary" id="ev-btn">Analisar</button>
        <div id="ev-res" style="margin-top:14px;font-size:13px;line-height:1.7;
          white-space:pre-wrap;color:var(--c-text-2)"></div>
      </div>
      <div class="card">
        <div class="card-label">Plano de estudos</div>
        <div class="field">
          <div class="field-label">Data da prova</div>
          <input type="date" id="pl-date" class="inp">
        </div>
        <div class="field" style="margin-top:10px">
          <div class="field-label">Foco do edital</div>
          <input id="pl-focus" class="inp" placeholder="Ex: Analista — TRF">
        </div>
        <button class="btn btn-primary" id="pl-btn" style="margin-top:14px">Gerar plano</button>
        <div id="pl-res" style="margin-top:14px;font-size:13px;line-height:1.7;
          white-space:pre-wrap;color:var(--c-text-2)"></div>
      </div>
    </div>`;

  document.getElementById('ev-btn')?.addEventListener('click', async () => {
    const btn = document.getElementById('ev-btn');
    const res = document.getElementById('ev-res');
    btn.disabled = true; btn.textContent = 'Analisando…';
    res.textContent = '';
    try {
      const d = await Http.get('/agents/evaluate?userId=' + encodeURIComponent(Identity.userId()));
      res.textContent = d.evaluation || JSON.stringify(d);
    } catch (e) {
      Toast.show(e.message, 'err');
    } finally {
      btn.disabled = false; btn.textContent = 'Analisar';
    }
  });

  document.getElementById('pl-btn')?.addEventListener('click', async () => {
    const btn   = document.getElementById('pl-btn');
    const res   = document.getElementById('pl-res');
    const date  = document.getElementById('pl-date').value;
    const focus = document.getElementById('pl-focus').value;
    if (!date || !focus) { Toast.show('Preencha a data e o foco.', 'info'); return; }
    btn.disabled = true; btn.textContent = 'Gerando…';
    res.textContent = '';
    try {
      const d = await Http.get(
        '/agents/study-plan?userId='   + encodeURIComponent(Identity.userId()) +
        '&examDate='  + encodeURIComponent(date) +
        '&examFocus=' + encodeURIComponent(focus)
      );
      res.textContent = d.plan || JSON.stringify(d);
    } catch (e) {
      Toast.show(e.message, 'err');
    } finally {
      btn.disabled = false; btn.textContent = 'Gerar plano';
    }
  });
});

/* =====================================================
   BOOT
   ===================================================== */

document.addEventListener('DOMContentLoaded', () => {
  Theme.init();
  document.getElementById('btn-theme')?.addEventListener('click', () => Theme.toggle());

  const uid = Identity.userId();
  const av  = document.getElementById('sb-av');
  const ulo = document.getElementById('sb-uid');
  if (av)  av.textContent  = uid.charAt(0).toUpperCase();
  if (ulo) ulo.textContent = uid.slice(0, 14);

  Router.handle();
});