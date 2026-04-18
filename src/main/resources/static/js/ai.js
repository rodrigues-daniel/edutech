function streamChat(sessionId, message, { onToken, onDone, onError }) {
  const url = `/api/ai/chat/stream?sessionId=${encodeURIComponent(sessionId)}&message=${encodeURIComponent(message)}`;
  const es  = new EventSource(url);
  es.onmessage = e => {
    if (e.data === '[DONE]') { es.close(); onDone?.(); }
    else onToken?.(e.data);
  };
  es.onerror = err => { es.close(); onError?.(err); };
  return () => es.close();
}

async function chatOnce(sessionId, message) {
  return POST('/ai/chat', { sessionId, message });
}
async function rag(question) {
  return POST('/ai/rag', { question });
}
async function genFlashcard(topic) {
  return POST('/ai/generate/flashcard', { topic });
}
async function genMnemonic(content) {
  return POST('/ai/generate/mnemonic', { content });
}
async function genQuestion(subject, topic, difficulty) {
  return POST('/ai/generate/question', { subject, topic, difficulty });
}
async function genSummary(content) {
  return POST('/ai/generate/summary', { content });
}
async function agentQuery(userId, input) {
  return POST('/agents/query', { userId, input });
}
async function studyPlan(userId, examDate, examFocus) {
  return api(`/agents/study-plan?userId=${encodeURIComponent(userId)}&examDate=${encodeURIComponent(examDate)}&examFocus=${encodeURIComponent(examFocus)}`);
}
async function evaluate(userId) {
  return api(`/agents/evaluate?userId=${encodeURIComponent(userId)}`);
}

function mountChat(container, sessionId) {
  container.innerHTML = `
    <div class="chat-box" id="msgs-${sessionId}"></div>
    <div class="chat-row">
      <textarea class="chat-input" id="inp-${sessionId}" rows="1" placeholder="Pergunte algo…"></textarea>
      <button class="chat-send" id="snd-${sessionId}">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><line x1="22" y1="2" x2="11" y2="13"/><polygon points="22 2 15 22 11 13 2 9 22 2"/></svg>
      </button>
    </div>`;

  const box  = document.getElementById('msgs-' + sessionId);
  const inp  = document.getElementById('inp-'  + sessionId);
  const btn  = document.getElementById('snd-'  + sessionId);

  function addMsg(role, text, streaming) {
    const d = document.createElement('div');
    d.className = 'msg msg-' + role + (streaming ? ' streaming' : '');
    d.innerHTML = `<div class="bubble">${esc(text)}</div>`;
    box.appendChild(d);
    box.scrollTop = box.scrollHeight;
    return d.querySelector('.bubble');
  }

  async function send() {
    const text = inp.value.trim();
    if (!text || btn.disabled) return;
    inp.value = ''; inp.style.height = 'auto'; btn.disabled = true;
    addMsg('user', text);
    const bubble = addMsg('assistant', '', true);
    let acc = '';
    streamChat(sessionId, text, {
      onToken: tk => { acc += tk; bubble.textContent = acc; box.scrollTop = box.scrollHeight; },
      onDone:  ()  => { bubble.closest('.msg').classList.remove('streaming'); btn.disabled = false; inp.focus(); },
      onError: ()  => { bubble.textContent = 'Erro ao obter resposta.'; bubble.style.color = 'var(--danger)'; btn.disabled = false; }
    });
  }

  btn.addEventListener('click', send);
  inp.addEventListener('keydown', e => { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); send(); } });
  inp.addEventListener('input', () => { inp.style.height = 'auto'; inp.style.height = Math.min(inp.scrollHeight, 130) + 'px'; });
}

function mountGenerator(container) {
  const types = ['Flashcard','Mnemônico','Resumo','Questão'];
  container.innerHTML = `
    <div class="gen-tabs">${types.map((t,i) => `<button class="gen-tab${i===0?' active':''}" data-i="${i}">${t}</button>`).join('')}</div>
    <div class="gen-body" id="gen-body"></div>
    <div class="gen-out" id="gen-out" style="display:none"></div>`;

  const forms = [
    `<label>Tema</label><input id="g0" class="inp" placeholder="Ex: Direito Administrativo — Ato Administrativo">`,
    `<label>Conteúdo</label><textarea id="g0" class="inp" rows="3" placeholder="Ex: Princípios LIMPE"></textarea>`,
    `<label>Texto para resumir</label><textarea id="g0" class="inp" rows="4" placeholder="Cole o conteúdo aqui…"></textarea>`,
    `<label>Disciplina</label><input id="g0" class="inp" placeholder="Direito Constitucional" style="margin-bottom:8px">
     <label>Tema</label><input id="g1" class="inp" placeholder="Direitos Fundamentais" style="margin-bottom:8px">
     <label>Dificuldade</label>
     <select id="g2" class="inp"><option value="EASY">Fácil</option><option value="MEDIUM" selected>Médio</option><option value="HARD">Difícil</option></select>`
  ];

  let cur = 0;
  function renderForm(i) {
    cur = i;
    const out = document.getElementById('gen-out');
    if (out) out.style.display = 'none';
    document.getElementById('gen-body').innerHTML =
      forms[i] + `<button class="btn-accent" id="gen-btn" style="margin-top:12px">Gerar</button>`;
    document.getElementById('gen-btn').addEventListener('click', async () => {
      const btn = document.getElementById('gen-btn');
      btn.disabled = true; btn.textContent = 'Gerando…';
      try {
        let res;
        if (cur === 0) res = await genFlashcard(document.getElementById('g0').value);
        else if (cur === 1) res = await genMnemonic(document.getElementById('g0').value);
        else if (cur === 2) res = await genSummary(document.getElementById('g0').value);
        else res = await genQuestion(
          document.getElementById('g0').value,
          document.getElementById('g1').value,
          document.getElementById('g2').value
        );
        const out = document.getElementById('gen-out');
        out.style.display = 'block';
        out.innerHTML = `<pre class="gen-pre">${esc(res.result)}</pre>`;
      } catch(e) { toast(e.message, 'danger'); }
      finally { if (document.getElementById('gen-btn')) { document.getElementById('gen-btn').disabled = false; document.getElementById('gen-btn').textContent = 'Gerar'; } }
    });
  }

  container.querySelectorAll('.gen-tab').forEach(t => {
    t.addEventListener('click', () => {
      container.querySelectorAll('.gen-tab').forEach(x => x.classList.remove('active'));
      t.classList.add('active');
      renderForm(+t.dataset.i);
    });
  });
  renderForm(0);
}