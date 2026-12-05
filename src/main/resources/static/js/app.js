/*
 * Bibliotecar — Biblioteca Aurora do Saber
 * Painel SPA com ícones vetoriais SVG, feedback visual e alta affordance.
 */
(() => {
    const STORAGE_TOKEN = 'biblio_jwt';
    const STORAGE_USER = 'biblio_user';

    // Biblioteca enxuta de ícones SVG lineares (consistência visual sem emojis)
    const ICON = {
        grid: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/></svg>',
        plusBook: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/><path d="M12 7v6M9 10h6"/></svg>',
        arrows: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><path d="M17 2l4 4-4 4"/><path d="M3 11V9a4 4 0 0 1 4-4h14"/><path d="M7 22l-4-4 4-4"/><path d="M21 13v2a4 4 0 0 1-4 4H3"/></svg>',
        book: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><path d="M2 4h6a4 4 0 0 1 4 4v13a3 3 0 0 0-3-3H2z"/><path d="M22 4h-6a4 4 0 0 0-4 4v13a3 3 0 0 1 3-3h7z"/></svg>',
        users: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>',
        bookmark: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><path d="m19 21-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z"/></svg>',
        ban: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><circle cx="12" cy="12" r="9"/><path d="m5.7 5.7 12.6 12.6"/></svg>',
        sliders: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><line x1="4" y1="21" x2="4" y2="14"/><line x1="4" y1="10" x2="4" y2="3"/><line x1="12" y1="21" x2="12" y2="12"/><line x1="12" y1="8" x2="12" y2="3"/><line x1="20" y1="21" x2="20" y2="16"/><line x1="20" y1="12" x2="20" y2="3"/><line x1="2" y1="14" x2="6" y2="14"/><line x1="10" y1="8" x2="14" y2="8"/><line x1="18" y1="16" x2="22" y2="16"/></svg>',
        chart: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9"><path d="M3 3v18h18"/><path d="m19 9-5 5-4-4-3 3"/></svg>',
        search: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>',
        alert: '<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2"><path d="m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3Z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/></svg>',
        coin: '<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="9"/><path d="M14.5 9a2.5 2.5 0 0 0-5 0c0 2.5 5 2 5 5a2.5 2.5 0 0 1-5 0"/><path d="M12 6v12"/></svg>',
        file: '<svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>',
        inbox: '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8"><polyline points="22 12 16 12 14 15 10 15 8 12 2 12"/><path d="M5.45 5.11 2 12v6a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-6l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z"/></svg>'
    };

    const state = {
        token: localStorage.getItem(STORAGE_TOKEN),
        user: JSON.parse(localStorage.getItem(STORAGE_USER) || 'null'),
        view: null,
        balcao: { leitorSituacao: null, carrinho: [] }
    };

    const el = {
        loginScreen: document.getElementById('loginScreen'),
        loginForm: document.getElementById('loginForm'),
        loginInput: document.getElementById('loginInput'),
        senhaInput: document.getElementById('senhaInput'),
        toggleSenhaBtn: document.getElementById('toggleSenhaBtn'),
        appShell: document.getElementById('appShell'),
        navList: document.getElementById('navList'),
        loggedAvatar: document.getElementById('loggedAvatar'),
        loggedName: document.getElementById('loggedName'),
        loggedRole: document.getElementById('loggedRole'),
        logoutBtn: document.getElementById('logoutBtn'),
        view: document.getElementById('viewContainer'),
        modalBackdrop: document.getElementById('modalBackdrop'),
        modalTitle: document.getElementById('modalTitle'),
        modalBody: document.getElementById('modalBody'),
        modalClose: document.getElementById('modalClose'),
        toastStack: document.getElementById('toastStack')
    };

    // ==================== UTILITÁRIOS ====================

    function esc(v) {
        if (v === null || v === undefined) return '';
        return String(v)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;');
    }

    function fmtData(iso) {
        if (!iso) return '—';
        const [a, m, d] = iso.substring(0, 10).split('-');
        return `${d}/${m}/${a}`;
    }

    function fmtDataHora(iso) {
        if (!iso) return '—';
        return `${fmtData(iso)} às ${iso.substring(11, 16)}`;
    }

    function fmtMoeda(valor) {
        return Number(valor || 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
    }

    function iniciais(nome) {
        return String(nome || 'U')
            .trim()
            .split(/\s+/)
            .slice(0, 2)
            .map(p => p[0].toUpperCase())
            .join('');
    }

    function emptyHtml(msg) {
        return `<div class="empty"><div class="empty-icon">${ICON.inbox}</div><div>${esc(msg)}</div></div>`;
    }

    function debounce(fn, ms = 260) {
        let t;
        return (...args) => {
            clearTimeout(t);
            t = setTimeout(() => fn(...args), ms);
        };
    }

    function toast(msg, tipo = 'success') {
        const div = document.createElement('div');
        div.className = `toast ${tipo}`;
        div.textContent = msg;
        el.toastStack.appendChild(div);
        setTimeout(() => div.remove(), 4000);
    }

    function abrirModal(titulo, html) {
        el.modalTitle.textContent = titulo;
        el.modalBody.innerHTML = html;
        el.modalBackdrop.classList.remove('hidden');
    }

    function fecharModal() {
        el.modalBackdrop.classList.add('hidden');
        el.modalBody.innerHTML = '';
    }

    /** Modal de confirmação customizado (substitui o window.confirm nativo). */
    function confirmarAcao(titulo, mensagem, textoBotao = 'Confirmar', onConfirm) {
        abrirModal(titulo, `
            <p style="margin:0;color:var(--text-secondary);">${esc(mensagem)}</p>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline" id="btnConfCancel">Cancelar</button>
                <button type="button" class="btn btn-danger-solid" id="btnConfOk">${esc(textoBotao)}</button>
            </div>`);
        document.getElementById('btnConfCancel').onclick = fecharModal;
        document.getElementById('btnConfOk').onclick = async () => {
            fecharModal();
            await onConfirm();
        };
    }

    function isAdmin() {
        return state.user && state.user.perfil === 'ADMIN';
    }

    function isFuncionario() {
        return state.user && (state.user.perfil === 'ADMIN' || state.user.perfil === 'BIBLIOTECARIO');
    }

    async function api(path, options = {}) {
        const headers = { ...(options.headers || {}) };
        if (state.token) headers['Authorization'] = `Bearer ${state.token}`;
        if (options.body && !(options.body instanceof FormData)) {
            headers['Content-Type'] = 'application/json';
            options.body = JSON.stringify(options.body);
        }
        const resp = await fetch(path, { ...options, headers });
        if (resp.status === 401 && path !== '/api/auth/login') {
            encerrarSessao();
            toast('Sua sessão expirou. Faça login novamente.', 'error');
            throw new Error('Não autenticado');
        }
        if (resp.status === 204) return null;
        const data = await resp.json().catch(() => ({}));
        if (!resp.ok) {
            throw new Error(data.detail || data.message || 'Falha ao processar a operação.');
        }
        return data;
    }

    async function abrirArquivoAutenticado(url, nomeDownload = null) {
        try {
            const resp = await fetch(url, { headers: { Authorization: `Bearer ${state.token}` } });
            if (!resp.ok) {
                const erro = await resp.json().catch(() => ({}));
                throw new Error(erro.detail || 'Não foi possível gerar o arquivo.');
            }
            const blob = await resp.blob();
            const objUrl = URL.createObjectURL(blob);
            if (nomeDownload) {
                const a = document.createElement('a');
                a.href = objUrl;
                a.download = nomeDownload;
                a.click();
            } else {
                window.open(objUrl, '_blank');
            }
        } catch (e) {
            toast(e.message, 'error');
        }
    }

    // ==================== SESSÃO & MENU AGRUPADO ====================

    function iniciarSessao(tokenResp) {
        state.token = tokenResp.token;
        state.user = tokenResp.usuario;
        state.view = null;
        localStorage.setItem(STORAGE_TOKEN, state.token);
        localStorage.setItem(STORAGE_USER, JSON.stringify(state.user));
        mostrarApp();
    }

    function encerrarSessao() {
        state.token = null;
        state.user = null;
        localStorage.removeItem(STORAGE_TOKEN);
        localStorage.removeItem(STORAGE_USER);
        el.appShell.classList.add('hidden');
        el.loginScreen.classList.remove('hidden');
    }

    function montarMenuPorPerfil() {
        if (!isFuncionario()) {
            el.navList.innerHTML = `
                <div class="nav-section-label">Área do Leitor</div>
                <button class="nav-btn" data-view="portal-painel">${ICON.grid}<span>Meus Empréstimos</span></button>
                <button class="nav-btn" data-view="portal-catalogo">${ICON.book}<span>Consultar Catálogo</span></button>
                <button class="nav-btn" data-view="portal-reservas">${ICON.bookmark}<span>Minhas Reservas</span></button>`;
            return 'portal-painel';
        }

        el.navList.innerHTML = `
            <div class="nav-section-label">Atendimento</div>
            <button class="nav-btn" data-view="dashboard">${ICON.grid}<span>Visão Geral</span></button>
            <button class="nav-btn" data-view="balcao">${ICON.plusBook}<span>Registrar Empréstimo</span></button>
            <button class="nav-btn" data-view="circulacao">${ICON.arrows}<span>Devoluções e Multas</span></button>
            <button class="nav-btn" data-view="reservas">${ICON.bookmark}<span>Fila de Reservas</span></button>

            <div class="nav-section-label">Cadastros</div>
            <button class="nav-btn" data-view="acervo">${ICON.book}<span>Gerenciar Livros</span></button>
            <button class="nav-btn" data-view="usuarios">${ICON.users}<span>Gerenciar Usuários</span></button>
            <button class="nav-btn" data-view="bloqueios">${ICON.ban}<span>Bloqueios</span></button>

            <div class="nav-section-label">Administração</div>
            <button class="nav-btn" data-view="regras">${ICON.sliders}<span>Regras e Multas</span></button>
            ${isAdmin() ? `<button class="nav-btn" data-view="relatorios">${ICON.chart}<span>Relatórios</span></button>` : ''}`;
        return 'dashboard';
    }

    function mostrarApp() {
        el.loginScreen.classList.add('hidden');
        el.appShell.classList.remove('hidden');
        el.loggedAvatar.textContent = iniciais(state.user.nome);
        el.loggedName.textContent = state.user.nome;
        el.loggedRole.textContent = state.user.perfil;
        const rotaInicial = montarMenuPorPerfil();
        navegar(state.view || rotaInicial);
    }

    function navegar(view) {
        state.view = view;
        el.navList.querySelectorAll('.nav-btn').forEach(b => {
            b.classList.toggle('active', b.dataset.view === view);
        });
        const rotas = {
            dashboard: renderDashboard,
            balcao: renderBalcao,
            circulacao: renderCirculacao,
            acervo: renderAcervo,
            usuarios: renderUsuarios,
            reservas: renderReservas,
            bloqueios: renderBloqueios,
            regras: renderRegras,
            relatorios: renderRelatorios,
            'portal-painel': renderPortalPainel,
            'portal-catalogo': renderPortalCatalogo,
            'portal-reservas': renderPortalReservas
        };
        (rotas[view] || (isFuncionario() ? renderDashboard : renderPortalPainel))();
    }

    // ==================== PORTAL DO ALUNO / LEITOR ====================

    async function renderPortalPainel() {
        el.view.innerHTML = emptyHtml('Carregando seus dados...');
        const p = await api('/api/portal/painel');
        el.view.innerHTML = `
            <div class="page-header">
                <div>
                    <h2>Olá, ${esc(state.user.nome)}</h2>
                    <p>Acompanhe seus livros emprestados, prazos de devolução e reservas na Biblioteca Aurora do Saber.</p>
                </div>
                <button class="btn btn-primary" id="btnIrCatalogo">${ICON.search}<span>Consultar Catálogo</span></button>
            </div>

            ${p.notificacoesPrazo.map(n => `<div class="status-banner ${n.startsWith('Atenção') ? 'blocked' : 'warn'}" style="margin-bottom:12px;margin-top:0;"><strong>Aviso de prazo:</strong> ${esc(n)}</div>`).join('')}
            ${p.bloqueado ? `<div class="status-banner blocked" style="margin-bottom:12px;margin-top:0;"><strong>Cadastro bloqueado:</strong> procure o balcão da biblioteca para regularização.</div>` : ''}

            <div class="stats-grid">
                <div class="stat-card">
                    <div class="stat-head"><span class="stat-label">Livros Comigo</span><span class="stat-icon">${ICON.book}</span></div>
                    <div class="stat-value">${p.emprestimosAtivos.length} <span style="font-size:0.95rem;color:var(--muted);font-weight:600;">/ 3</span></div>
                    <div class="stat-foot"><span>Limite simultâneo do perfil</span></div>
                </div>
                <div class="stat-card ${Number(p.multasPendentes) > 0 ? 'alert' : ''}">
                    <div class="stat-head"><span class="stat-label">Multas em Aberto</span><span class="stat-icon">${ICON.coin}</span></div>
                    <div class="stat-value">${fmtMoeda(p.multasPendentes)}</div>
                    <div class="stat-foot"><span>${Number(p.multasPendentes) > 0 ? 'Quite no balcão de atendimento' : 'Nenhuma pendência financeira'}</span></div>
                </div>
                <div class="stat-card clickable" id="cardIrReservasAluno">
                    <div class="stat-head"><span class="stat-label">Reservas Ativas</span><span class="stat-icon">${ICON.bookmark}</span></div>
                    <div class="stat-value">${p.reservas.filter(r => r.status === 'ATIVA').length} <span style="font-size:0.95rem;color:var(--muted);font-weight:600;">/ 3</span></div>
                    <div class="stat-foot"><span>Fila de espera</span><span class="stat-link-hint">Ver fila →</span></div>
                </div>
            </div>

            <div class="card">
                <h3 class="card-title">Meus Empréstimos Ativos</h3>
                ${p.emprestimosAtivos.length === 0
                    ? emptyHtml('Você não possui livros emprestados no momento.')
                    : `<div class="table-wrap"><table>
                        <thead><tr><th>Livro</th><th>Autor</th><th>Retirada</th><th>Devolver até</th><th>Situação</th></tr></thead>
                        <tbody>${p.emprestimosAtivos.map(i => `
                            <tr>
                                <td><strong>${esc(i.livroTitulo)}</strong></td>
                                <td>${esc(i.livroAutor)}</td>
                                <td>${fmtData(i.dataEmprestimo)}</td>
                                <td><strong>${fmtData(i.dataDevolucaoPrevista)}</strong></td>
                                <td>${i.atrasado
                                    ? `<span class="badge badge-red">Atrasado (${i.diasAtraso}d)</span>`
                                    : `<span class="badge badge-green">Em dia</span>`}</td>
                            </tr>`).join('')}</tbody>
                    </table></div>`}
            </div>

            <div class="card">
                <h3 class="card-title">Histórico de Devoluções</h3>
                ${p.historicoDevolucoes.length === 0
                    ? emptyHtml('Nenhuma devolução anterior registrada.')
                    : `<div class="table-wrap"><table>
                        <thead><tr><th>Livro</th><th>Devolvido em</th><th>Multa</th></tr></thead>
                        <tbody>${p.historicoDevolucoes.map(i => `
                            <tr>
                                <td><strong>${esc(i.livroTitulo)}</strong></td>
                                <td>${fmtData(i.dataDevolucaoReal)}</td>
                                <td>${Number(i.multaGerada) > 0
                                    ? `${fmtMoeda(i.multaGerada)} ${i.multaPaga ? '<span class="badge badge-green">Paga</span>' : '<span class="badge badge-red">Pendente</span>'}`
                                    : '<span style="color:var(--muted);">Sem multa</span>'}</td>
                            </tr>`).join('')}</tbody>
                    </table></div>`}
            </div>`;
        document.getElementById('btnIrCatalogo').onclick = () => navegar('portal-catalogo');
        document.getElementById('cardIrReservasAluno').onclick = () => navegar('portal-reservas');
    }

    async function renderPortalCatalogo() {
        let pagina = 0;
        const categorias = await api('/api/livros/categorias').catch(() => []);
        el.view.innerHTML = `
            <div class="page-header">
                <div>
                    <h2>Catálogo do Acervo</h2>
                    <p>Pesquise obras disponíveis ou entre na fila de reserva dos livros emprestados.</p>
                </div>
            </div>
            <div class="card">
                <div class="toolbar">
                    <div class="field" style="flex:2;">
                        <label for="pBuscaLivro">Pesquisar obra</label>
                        <div class="search-box">${ICON.search}<input id="pBuscaLivro" placeholder="Título, autor ou ISBN..." /></div>
                    </div>
                    <div class="field">
                        <label for="pCatLivro">Categoria</label>
                        <select id="pCatLivro">
                            <option value="">Todas as categorias</option>
                            ${categorias.map(c => `<option value="${esc(c)}">${esc(c)}</option>`).join('')}
                        </select>
                    </div>
                    <div class="field">
                        <label for="pStatusLivro">Disponibilidade</label>
                        <select id="pStatusLivro">
                            <option value="">Todos</option>
                            <option value="DISPONIVEL">Disponível na estante</option>
                            <option value="INDISPONIVEL">Emprestado (permite reserva)</option>
                        </select>
                    </div>
                </div>
                <div id="boxCatalogo"></div>
            </div>`;

        async function carregar() {
            const params = new URLSearchParams({
                pagina, tamanho: 12,
                busca: document.getElementById('pBuscaLivro').value,
                categoria: document.getElementById('pCatLivro').value,
                status: document.getElementById('pStatusLivro').value
            });
            const page = await api(`/api/livros?${params}`);
            const box = document.getElementById('boxCatalogo');
            if (!page.conteudo.length) {
                box.innerHTML = emptyHtml('Nenhum livro encontrado para o critério informado.');
                return;
            }
            box.innerHTML = `
                <div class="table-wrap"><table>
                    <thead><tr><th>Cód.</th><th>Título</th><th>Autor</th><th>Categoria</th><th>Disponibilidade</th><th class="col-actions">Ações</th></tr></thead>
                    <tbody>${page.conteudo.map(l => `
                        <tr>
                            <td style="color:var(--muted);">#${l.codigo}</td>
                            <td><strong>${esc(l.titulo)}</strong><span class="cell-sub">${esc(l.editora || '')} ${l.anoPublicacao ? '• ' + l.anoPublicacao : ''}</span></td>
                            <td>${esc(l.autor)}</td>
                            <td>${esc(l.categoria || '—')}</td>
                            <td>${l.status === 'DISPONIVEL'
                                ? `<span class="badge badge-green">${l.exemplaresDisponiveis} disponível(is)</span>`
                                : l.status === 'INDISPONIVEL'
                                    ? `<span class="badge badge-amber">Emprestado</span>`
                                    : `<span class="badge badge-gray">Em manutenção</span>`}</td>
                            <td class="col-actions">
                                <div class="actions-cell">
                                    <button class="btn btn-outline btn-sm" data-det-livro='${esc(JSON.stringify(l))}'>Ver ficha</button>
                                    ${l.status === 'INDISPONIVEL'
                                        ? `<button class="btn btn-primary btn-sm" data-res-portal="${l.codigo}">Reservar</button>`
                                        : ''}
                                </div>
                            </td>
                        </tr>`).join('')}</tbody>
                </table></div>
                ${paginacaoHtml(page)}`;
            ligarPaginacao(box, page, n => { pagina = n; carregar(); });
            box.querySelectorAll('[data-det-livro]').forEach(b => b.onclick = () => {
                const l = JSON.parse(b.dataset.detLivro);
                abrirModal(l.titulo, `
                    <div class="form-grid" style="font-size:0.9rem;">
                        <div><small style="color:var(--muted);">Autor</small><div><strong>${esc(l.autor)}</strong></div></div>
                        <div><small style="color:var(--muted);">Categoria</small><div><strong>${esc(l.categoria || '—')}</strong></div></div>
                        <div><small style="color:var(--muted);">Editora / Ano</small><div>${esc(l.editora || '—')} (${l.anoPublicacao || '—'})</div></div>
                        <div><small style="color:var(--muted);">ISBN</small><div>${esc(l.isbn || '—')}</div></div>
                        <div class="full"><small style="color:var(--muted);">Exemplares no acervo</small><div><strong>${l.exemplaresDisponiveis}</strong> livre(s) de ${l.quantidadeExemplares} exemplar(es)</div></div>
                    </div>`);
            });
            box.querySelectorAll('[data-res-portal]').forEach(b => b.onclick = async () => {
                try {
                    const r = await api('/api/portal/reservas', { method: 'POST', body: { livroId: Number(b.dataset.resPortal) } });
                    toast(`Reserva confirmada! Posição na fila: ${r.posicaoFila}º.`);
                } catch (err) { toast(err.message, 'error'); }
            });
        }

        const recarregar = debounce(() => { pagina = 0; carregar(); });
        document.getElementById('pBuscaLivro').oninput = recarregar;
        document.getElementById('pCatLivro').onchange = () => { pagina = 0; carregar(); };
        document.getElementById('pStatusLivro').onchange = () => { pagina = 0; carregar(); };
        carregar();
    }

    async function renderPortalReservas() {
        const p = await api('/api/portal/painel');
        el.view.innerHTML = `
            <div class="page-header">
                <div>
                    <h2>Minhas Reservas</h2>
                    <p>Acompanhe sua posição na fila de espera (máximo de 3 reservas ativas simultâneas).</p>
                </div>
                <button class="btn btn-outline" id="btnIrCatRes">Buscar obra no catálogo</button>
            </div>
            <div class="card">
                ${p.reservas.length === 0
                    ? emptyHtml('Você ainda não possui reservas registradas.')
                    : `<div class="table-wrap"><table>
                        <thead><tr><th>#</th><th>Livro</th><th>Solicitada em</th><th>Posição na Fila</th><th>Status</th><th class="col-actions">Ação</th></tr></thead>
                        <tbody>${p.reservas.map(r => `
                            <tr>
                                <td style="color:var(--muted);">#${r.codigoReserva}</td>
                                <td><strong>${esc(r.livroTitulo)}</strong></td>
                                <td>${fmtDataHora(r.dataReserva)}</td>
                                <td>${r.posicaoFila ? `<strong>${r.posicaoFila}º lugar</strong>` : '—'}</td>
                                <td>${r.status === 'ATIVA'
                                    ? '<span class="badge badge-amber">Aguardando</span>'
                                    : r.status === 'ATENDIDA'
                                        ? '<span class="badge badge-green">Concluída</span>'
                                        : '<span class="badge badge-gray">Cancelada</span>'}</td>
                                <td class="col-actions">${r.status === 'ATIVA'
                                    ? `<button class="btn btn-danger btn-sm" data-canc-minha="${r.codigoReserva}">Cancelar</button>`
                                    : '—'}</td>
                            </tr>`).join('')}</tbody>
                    </table></div>`}
            </div>`;
        document.getElementById('btnIrCatRes').onclick = () => navegar('portal-catalogo');
        el.view.querySelectorAll('[data-canc-minha]').forEach(b => b.onclick = async () => {
            try {
                await api(`/api/portal/reservas/${b.dataset.cancMinha}/cancelamento`, { method: 'POST' });
                toast('Reserva cancelada.');
                renderPortalReservas();
            } catch (err) { toast(err.message, 'error'); }
        });
    }

    // ==================== 1. VISÃO GERAL (DASHBOARD) ====================

    async function renderDashboard() {
        el.view.innerHTML = emptyHtml('Carregando indicadores...');
        try {
            const d = await api('/api/dashboard');
            const pctDisp = d.totalExemplares > 0 ? Math.round((d.exemplaresDisponiveis / d.totalExemplares) * 100) : 0;

            el.view.innerHTML = `
                <div class="page-header">
                    <div>
                        <h2>Visão Geral</h2>
                        <p>Resumo operacional em tempo real da Biblioteca Aurora do Saber.</p>
                    </div>
                    <button class="btn btn-primary" id="atalhoNovoEmp">${ICON.plusBook}<span>Novo Empréstimo</span></button>
                </div>

                <div class="stats-grid">
                    <div class="stat-card clickable" data-nav="acervo">
                        <div class="stat-head"><span class="stat-label">Acervo Disponível</span><span class="stat-icon">${ICON.book}</span></div>
                        <div class="stat-value">${d.exemplaresDisponiveis} <span style="font-size:0.95rem;color:var(--muted);font-weight:600;">/ ${d.totalExemplares}</span></div>
                        <div class="progress-track"><div class="progress-bar" style="width:${pctDisp}%"></div></div>
                        <div class="stat-foot"><span>${d.totalTitulos} títulos catalogados</span><span class="stat-link-hint">Acervo →</span></div>
                    </div>

                    <div class="stat-card clickable" data-nav="circulacao">
                        <div class="stat-head"><span class="stat-label">Em Circulação</span><span class="stat-icon">${ICON.arrows}</span></div>
                        <div class="stat-value">${d.emprestimosAtivos}</div>
                        <div class="stat-foot"><span>${d.leitoresAtivos} leitores ativos</span><span class="stat-link-hint">Gerenciar →</span></div>
                    </div>

                    <div class="stat-card clickable ${d.emprestimosAtrasados > 0 ? 'alert' : ''}" data-nav="circulacao">
                        <div class="stat-head"><span class="stat-label">Itens em Atraso</span><span class="stat-icon">${ICON.alert}</span></div>
                        <div class="stat-value">${d.emprestimosAtrasados}</div>
                        <div class="stat-foot"><span>${d.bloqueiosVigentes} bloqueio(s) vigente(s)</span><span class="stat-link-hint">Regularizar →</span></div>
                    </div>

                    <div class="stat-card clickable ${Number(d.multasPendentes) > 0 ? 'alert' : ''}" data-nav="circulacao">
                        <div class="stat-head"><span class="stat-label">Multas em Aberto</span><span class="stat-icon">${ICON.coin}</span></div>
                        <div class="stat-value">${fmtMoeda(d.multasPendentes)}</div>
                        <div class="stat-foot"><span>${d.reservasAtivas} reserva(s) na fila</span><span class="stat-link-hint">Receber →</span></div>
                    </div>
                </div>

                <div class="two-cols">
                    <div class="card">
                        <h3 class="card-title">
                            <span>Devoluções em Atraso</span>
                            <button class="btn btn-outline btn-sm" data-nav="circulacao">Ver circulação</button>
                        </h3>
                        ${d.atrasados.length === 0
                            ? emptyHtml('Nenhum empréstimo em atraso no momento.')
                            : `<div class="table-wrap"><table>
                                <thead><tr><th>Livro / Leitor</th><th>Vencimento</th><th class="col-actions">Ação rápida</th></tr></thead>
                                <tbody>${d.atrasados.map(i => `
                                    <tr>
                                        <td><strong>${esc(i.livroTitulo)}</strong><span class="cell-sub">${esc(i.usuarioNome)}</span></td>
                                        <td><span class="badge badge-red">${fmtData(i.dataDevolucaoPrevista)} (${i.diasAtraso}d)</span></td>
                                        <td class="col-actions"><button class="btn btn-success btn-sm" data-devolver="${i.codigoItem}">Registrar devolução</button></td>
                                    </tr>`).join('')}</tbody>
                            </table></div>`}
                    </div>

                    <div class="card">
                        <h3 class="card-title"><span>Últimos Empréstimos Registrados</span></h3>
                        ${d.recentes.length === 0
                            ? emptyHtml('Nenhum empréstimo registrado.')
                            : `<div class="table-wrap"><table>
                                <thead><tr><th>Protocolo / Leitor</th><th>Qtd.</th><th class="col-actions">Recibo</th></tr></thead>
                                <tbody>${d.recentes.map(e => `
                                    <tr>
                                        <td><strong>#${e.codigoEmprestimo} — ${esc(e.usuarioNome)}</strong><span class="cell-sub">${fmtDataHora(e.dataEmprestimo)}</span></td>
                                        <td>${e.itens.length} ex.</td>
                                        <td class="col-actions"><button class="btn btn-outline btn-sm" data-pdf="${e.codigoEmprestimo}">${ICON.file}<span>PDF</span></button></td>
                                    </tr>`).join('')}</tbody>
                            </table></div>`}
                    </div>
                </div>`;

            document.getElementById('atalhoNovoEmp').onclick = () => navegar('balcao');
            el.view.querySelectorAll('[data-nav]').forEach(c => c.onclick = () => navegar(c.dataset.nav));
            el.view.querySelectorAll('[data-pdf]').forEach(b => b.onclick = () => abrirArquivoAutenticado(`/api/emprestimos/${b.dataset.pdf}/comprovante.pdf`));
            el.view.querySelectorAll('[data-devolver]').forEach(b => b.onclick = async () => {
                try {
                    const r = await api(`/api/itens-emprestimo/${b.dataset.devolver}/devolucao`, { method: 'POST' });
                    toast(Number(r.multaGerada) > 0
                        ? `Devolvido! Multa calculada por atraso: ${fmtMoeda(r.multaGerada)}.`
                        : 'Devolução registrada com sucesso!');
                    renderDashboard();
                } catch (err) { toast(err.message, 'error'); }
            });
        } catch (err) {
            el.view.innerHTML = `<div class="card">${esc(err.message)}</div>`;
        }
    }

    // ==================== 2. BALCÃO DE EMPRÉSTIMO (ALTA AFFORDANCE) ====================

    function renderBalcao() {
        state.balcao = { leitorSituacao: null, carrinho: [] };
        el.view.innerHTML = `
            <div class="page-header">
                <div>
                    <h2>Balcão de Empréstimo</h2>
                    <p>Siga os dois passos abaixo para validar o leitor, separar os exemplares e emitir o comprovante.</p>
                </div>
            </div>

            <div class="two-cols">
                <div class="card">
                    <div class="step-header">
                        <span class="step-num">1</span>
                        <h3>Selecionar Leitor</h3>
                    </div>
                    <div class="search-box">
                        ${ICON.search}
                        <input id="buscaLeitorInput" placeholder="Digite nome, CPF ou matrícula para filtrar..." />
                    </div>
                    <div id="listaLeitores" class="pick-list"></div>
                    <div id="painelSituacao"></div>
                </div>

                <div class="card">
                    <div class="step-header">
                        <span class="step-num">2</span>
                        <h3>Adicionar Exemplares Disponíveis</h3>
                    </div>
                    <div class="search-box">
                        ${ICON.search}
                        <input id="buscaLivroBalcao" placeholder="Digite título, autor ou ISBN..." />
                    </div>
                    <div id="listaLivrosBalcao" class="pick-list"></div>

                    <div style="margin-top:20px;padding-top:16px;border-top:1px solid var(--border);">
                        <h3 class="card-title" style="margin-bottom:10px;">
                            <span>Cesta do Empréstimo</span>
                            <small id="contadorCesta" style="color:var(--muted);font-weight:600;">0 selecionados</small>
                        </h3>
                        <div id="cestaContainer"></div>
                        <button id="btnConfirmarEmprestimo" class="btn btn-primary btn-lg" style="width:100%;margin-top:10px;" disabled>
                            Confirmar Empréstimo e Gerar PDF
                        </button>
                    </div>
                </div>
            </div>`;

        let ultimosLivros = [];

        const buscarLeitores = async () => {
            const q = document.getElementById('buscaLeitorInput').value;
            const page = await api(`/api/usuarios?busca=${encodeURIComponent(q)}&tamanho=8`);
            const box = document.getElementById('listaLeitores');
            if (!page.conteudo.length) {
                box.innerHTML = emptyHtml('Aluno não encontrado.');
                return;
            }
            const selId = state.balcao.leitorSituacao?.usuario.codigoUsuario;
            box.innerHTML = page.conteudo.map(u => `
                <div class="pick-item ${selId === u.codigoUsuario ? 'selected' : ''}" data-sel-leitor="${u.codigoUsuario}">
                    <div>
                        <strong>${esc(u.nome)}</strong> <span class="badge badge-gray">${u.tipoUsuario}</span>
                        <span class="cell-sub">CPF: ${esc(u.cpf)} ${u.matricula ? '• Mat.: ' + esc(u.matricula) : ''}</span>
                    </div>
                    <span class="btn ${selId === u.codigoUsuario ? 'btn-primary' : 'btn-outline'} btn-sm">
                        ${selId === u.codigoUsuario ? '✓ Selecionado' : 'Selecionar'}
                    </span>
                </div>`).join('');
            box.querySelectorAll('[data-sel-leitor]').forEach(row => row.onclick = async () => {
                state.balcao.leitorSituacao = await api(`/api/usuarios/${row.dataset.selLeitor}/situacao`);
                buscarLeitores();
                atualizarSituacaoECesta();
            });
        };

        const desenharLivros = () => {
            const box = document.getElementById('listaLivrosBalcao');
            if (!ultimosLivros.length) {
                box.innerHTML = emptyHtml('Nenhum livro disponível para este filtro.');
                return;
            }
            box.innerHTML = ultimosLivros.map(l => {
                const naCesta = state.balcao.carrinho.some(x => x.codigo === l.codigo);
                return `
                    <div class="pick-item ${naCesta ? 'selected' : ''}" data-add-id="${l.codigo}">
                        <div>
                            <strong>#${l.codigo} — ${esc(l.titulo)}</strong>
                            <span class="cell-sub">${esc(l.autor)} • ${l.exemplaresDisponiveis} exemplar(es) livre(s)</span>
                        </div>
                        <button type="button" class="btn ${naCesta ? 'btn-outline' : 'btn-primary'} btn-sm" ${naCesta ? 'disabled' : ''}>
                            ${naCesta ? '✓ Na cesta' : '+ Incluir'}
                        </button>
                    </div>`;
            }).join('');
            box.querySelectorAll('[data-add-id]').forEach(row => row.onclick = () => {
                const livro = ultimosLivros.find(x => x.codigo === Number(row.dataset.addId));
                if (!livro || state.balcao.carrinho.some(x => x.codigo === livro.codigo)) return;
                state.balcao.carrinho.push(livro);
                desenharLivros();
                atualizarSituacaoECesta();
            });
        };

        const buscarLivros = async () => {
            const q = document.getElementById('buscaLivroBalcao').value;
            const page = await api(`/api/livros?busca=${encodeURIComponent(q)}&status=DISPONIVEL&tamanho=8`);
            ultimosLivros = page.conteudo;
            desenharLivros();
        };

        function atualizarSituacaoECesta() {
            const sit = state.balcao.leitorSituacao;
            const sitEl = document.getElementById('painelSituacao');
            if (!sit) {
                sitEl.innerHTML = `<div class="status-banner warn">Clique em um leitor da lista acima para verificar sua situação.</div>`;
            } else if (sit.apto) {
                sitEl.innerHTML = `
                    <div class="status-banner ok">
                        <strong>✓ ${esc(sit.usuario.nome)} está apto(a) para empréstimo</strong><br>
                        Emprestados: <b>${sit.emprestimosAtivos} de ${sit.limiteEmprestimos}</b> • Prazo padrão: <b>${sit.prazoDias} dias úteis</b>
                    </div>`;
            } else {
                sitEl.innerHTML = `
                    <div class="status-banner blocked">
                        <strong>Empréstimo bloqueado para ${esc(sit.usuario.nome)}:</strong>
                        <ul style="margin:6px 0 0 18px;padding:0;">
                            ${sit.impedimentos.map(i => `<li>${esc(i)}</li>`).join('')}
                        </ul>
                    </div>`;
            }

            document.getElementById('contadorCesta').textContent = `${state.balcao.carrinho.length} selecionado(s)`;
            const cestaEl = document.getElementById('cestaContainer');
            if (!state.balcao.carrinho.length) {
                cestaEl.innerHTML = `<div style="padding:14px;text-align:center;color:var(--muted);font-size:0.86rem;border:1px dashed var(--border-strong);border-radius:10px;">Clique em "+ Incluir" nos livros acima para montar o empréstimo.</div>`;
            } else {
                cestaEl.innerHTML = state.balcao.carrinho.map(l => `
                    <div class="cart-chip">
                        <div><strong>#${l.codigo} — ${esc(l.titulo)}</strong><span class="cell-sub">${esc(l.autor)}</span></div>
                        <button class="btn btn-danger btn-sm" data-rem-livro="${l.codigo}">Remover</button>
                    </div>`).join('');
                cestaEl.querySelectorAll('[data-rem-livro]').forEach(b => b.onclick = () => {
                    state.balcao.carrinho = state.balcao.carrinho.filter(x => x.codigo !== Number(b.dataset.remLivro));
                    desenharLivros();
                    atualizarSituacaoECesta();
                });
            }

            document.getElementById('btnConfirmarEmprestimo').disabled =
                !(sit && sit.apto && state.balcao.carrinho.length > 0);
        }

        document.getElementById('buscaLeitorInput').oninput = debounce(buscarLeitores);
        document.getElementById('buscaLivroBalcao').oninput = debounce(buscarLivros);

        document.getElementById('btnConfirmarEmprestimo').onclick = async () => {
            try {
                const emp = await api('/api/emprestimos', {
                    method: 'POST',
                    body: {
                        usuarioId: state.balcao.leitorSituacao.usuario.codigoUsuario,
                        livrosIds: state.balcao.carrinho.map(l => l.codigo)
                    }
                });
                toast('Empréstimo registrado com sucesso.');
                abrirModal('Empréstimo Registrado', `
                    <div class="status-banner ok" style="margin-top:0;margin-bottom:14px;">
                        Protocolo <strong>#${emp.codigoEmprestimo}</strong> confirmado! Devolução prevista para <strong>${fmtData(emp.dataDevolucaoPrevista)}</strong>.
                    </div>
                    <p style="margin:6px 0;font-size:0.9rem;"><strong>Leitor:</strong> ${esc(emp.usuarioNome)} (${esc(emp.usuarioCpf)})</p>
                    <p style="margin:6px 0;font-size:0.9rem;"><strong>Atendente:</strong> ${esc(emp.bibliotecarioResponsavel)}</p>
                    <div class="modal-footer">
                        <button class="btn btn-outline" id="fecharRecibo">Concluir</button>
                        <button class="btn btn-primary" id="abrirPdfRecibo">${ICON.file}<span>Abrir Comprovante PDF</span></button>
                    </div>`);
                document.getElementById('fecharRecibo').onclick = fecharModal;
                document.getElementById('abrirPdfRecibo').onclick = () => abrirArquivoAutenticado(`/api/emprestimos/${emp.codigoEmprestimo}/comprovante.pdf`);
                renderBalcao();
            } catch (err) { toast(err.message, 'error'); }
        };

        buscarLeitores();
        buscarLivros();
        atualizarSituacaoECesta();
    }

    // ==================== 3. DEVOLUÇÕES, RENOVAÇÕES & MULTAS ====================

    function renderCirculacao() {
        let aba = 'ativos';
        let pagina = 0;

        el.view.innerHTML = `
            <div class="page-header">
                <div>
                    <h2>Devoluções e Multas</h2>
                    <p>Controle os exemplares emprestados, renove prazos e registre quitação de multas.</p>
                </div>
            </div>
            <div class="card">
                <div class="segmented" id="abasCirculacao">
                    <button class="seg-btn active" data-aba="ativos">Em andamento</button>
                    <button class="seg-btn" data-aba="atrasados">Em atraso</button>
                    <button class="seg-btn" data-aba="multas">Multas abertas</button>
                    <button class="seg-btn" data-aba="devolvidos">Histórico devolvido</button>
                </div>
                <div class="toolbar">
                    <div class="field">
                        <div class="search-box">${ICON.search}<input id="buscaCirc" placeholder="Filtrar por nome do leitor, CPF ou título do livro..." /></div>
                    </div>
                </div>
                <div id="tabelaCirc"></div>
            </div>`;

        async function carregar() {
            const busca = document.getElementById('buscaCirc').value;
            const params = new URLSearchParams({ pagina, tamanho: 12, busca });
            if (aba === 'ativos') params.set('status', 'EMPRESTADO');
            if (aba === 'atrasados') params.set('apenasAtrasados', 'true');
            if (aba === 'multas') params.set('apenasMultas', 'true');
            if (aba === 'devolvidos') params.set('status', 'DEVOLVIDO');

            const page = await api(`/api/itens-emprestimo?${params}`);
            const box = document.getElementById('tabelaCirc');
            if (!page.conteudo.length) {
                box.innerHTML = emptyHtml('Nenhum registro encontrado para este filtro.');
                return;
            }
            box.innerHTML = `
                <div class="table-wrap"><table>
                    <thead><tr><th>Livro</th><th>Leitor</th><th>Vencimento</th><th>Situação</th><th>Multa</th><th class="col-actions">Ações</th></tr></thead>
                    <tbody>${page.conteudo.map(i => {
                        let badge = `<span class="badge badge-blue">Em dia</span>`;
                        if (i.status === 'DEVOLVIDO') badge = `<span class="badge badge-green">Devolvido (${fmtData(i.dataDevolucaoReal)})</span>`;
                        else if (i.atrasado) badge = `<span class="badge badge-red">Atrasado (${i.diasAtraso}d)</span>`;

                        const multaTxt = Number(i.multaGerada) > 0
                            ? `<strong>${fmtMoeda(i.multaGerada)}</strong> ${i.multaPaga ? '<span class="badge badge-green">Paga</span>' : '<span class="badge badge-red">Aberta</span>'}`
                            : '<span style="color:var(--muted);">—</span>';

                        return `<tr>
                            <td><strong>${esc(i.livroTitulo)}</strong><span class="cell-sub">Emp. #${i.codigoEmprestimo} • Renovações: ${i.renovacoes}</span></td>
                            <td>${esc(i.usuarioNome)}<span class="cell-sub">${esc(i.usuarioCpf)}</span></td>
                            <td>${fmtData(i.dataDevolucaoPrevista)}</td>
                            <td>${badge}</td>
                            <td>${multaTxt}</td>
                            <td class="col-actions">
                                <div class="actions-cell">
                                    ${i.status === 'EMPRESTADO' ? `<button class="btn btn-success btn-sm" data-dev="${i.codigoItem}">Devolver</button>` : ''}
                                    ${i.status === 'EMPRESTADO' && !i.atrasado ? `<button class="btn btn-outline btn-sm" data-ren="${i.codigoItem}">Renovar</button>` : ''}
                                    ${Number(i.multaGerada) > 0 && !i.multaPaga ? `<button class="btn btn-primary btn-sm" data-quitar="${i.codigoItem}">Quitar multa</button>` : ''}
                                    <button class="btn btn-outline btn-sm" data-pdf="${i.codigoEmprestimo}" title="Abrir comprovante PDF">${ICON.file}</button>
                                </div>
                            </td>
                        </tr>`;
                    }).join('')}</tbody>
                </table></div>
                ${paginacaoHtml(page)}`;

            ligarPaginacao(box, page, nova => { pagina = nova; carregar(); });
            box.querySelectorAll('[data-pdf]').forEach(b => b.onclick = () => abrirArquivoAutenticado(`/api/emprestimos/${b.dataset.pdf}/comprovante.pdf`));
            box.querySelectorAll('[data-dev]').forEach(b => b.onclick = () => acaoItem(`/api/itens-emprestimo/${b.dataset.dev}/devolucao`,
                r => Number(r.multaGerada) > 0 ? `Devolvido com multa de ${fmtMoeda(r.multaGerada)}.` : 'Exemplar devolvido ao acervo!'));
            box.querySelectorAll('[data-ren]').forEach(b => b.onclick = () => acaoItem(`/api/itens-emprestimo/${b.dataset.ren}/renovacao`,
                r => `Prazo renovado até ${fmtData(r.dataDevolucaoPrevista)}.`));
            box.querySelectorAll('[data-quitar]').forEach(b => b.onclick = () => acaoItem(`/api/itens-emprestimo/${b.dataset.quitar}/quitar-multa`,
                () => 'Multa quitada com sucesso!'));
        }

        async function acaoItem(url, msgFn) {
            try {
                const r = await api(url, { method: 'POST' });
                toast(msgFn(r));
                carregar();
            } catch (err) { toast(err.message, 'error'); }
        }

        document.getElementById('abasCirculacao').querySelectorAll('.seg-btn').forEach(p => p.onclick = () => {
            document.querySelectorAll('#abasCirculacao .seg-btn').forEach(x => x.classList.remove('active'));
            p.classList.add('active');
            aba = p.dataset.aba;
            pagina = 0;
            carregar();
        });
        document.getElementById('buscaCirc').oninput = debounce(() => { pagina = 0; carregar(); });
        carregar();
    }

    // ==================== 4. GERENCIAR LIVROS (UC007) ====================

    async function renderAcervo() {
        let pagina = 0;
        const categorias = await api('/api/livros/categorias').catch(() => []);

        el.view.innerHTML = `
            <div class="page-header">
                <div>
                    <h2>Acervo de Livros</h2>
                    <p>Cadastre títulos, ajuste a quantidade de exemplares e controle obras em manutenção.</p>
                </div>
                <button class="btn btn-primary" id="btnNovoLivro">+ Cadastrar Livro</button>
            </div>
            <div class="card">
                <div class="toolbar">
                    <div class="field" style="flex:2;">
                        <label for="fLivroBusca">Pesquisar</label>
                        <div class="search-box">${ICON.search}<input id="fLivroBusca" placeholder="Título, autor ou ISBN..." /></div>
                    </div>
                    <div class="field">
                        <label for="fLivroCat">Categoria</label>
                        <select id="fLivroCat">
                            <option value="">Todas</option>
                            ${categorias.map(c => `<option value="${esc(c)}">${esc(c)}</option>`).join('')}
                        </select>
                    </div>
                    <div class="field">
                        <label for="fLivroStatus">Situação</label>
                        <select id="fLivroStatus">
                            <option value="">Todas</option>
                            <option value="DISPONIVEL">Disponível</option>
                            <option value="INDISPONIVEL">Emprestado / Esgotado</option>
                            <option value="EM_MANUTENCAO">Em manutenção</option>
                        </select>
                    </div>
                </div>
                <div id="tabelaLivros"></div>
            </div>`;

        async function carregar() {
            const params = new URLSearchParams({
                pagina, tamanho: 12,
                busca: document.getElementById('fLivroBusca').value,
                categoria: document.getElementById('fLivroCat').value,
                status: document.getElementById('fLivroStatus').value
            });
            const page = await api(`/api/livros?${params}`);
            const box = document.getElementById('tabelaLivros');
            if (!page.conteudo.length) {
                box.innerHTML = emptyHtml('Nenhum livro encontrado para o critério informado.');
                return;
            }
            const statusBadge = s => ({
                DISPONIVEL: '<span class="badge badge-green">Disponível</span>',
                INDISPONIVEL: '<span class="badge badge-amber">Emprestado</span>',
                EM_MANUTENCAO: '<span class="badge badge-gray">Manutenção</span>'
            }[s] || s);

            box.innerHTML = `
                <div class="table-wrap"><table>
                    <thead><tr><th>Cód.</th><th>Título / ISBN</th><th>Autor</th><th>Categoria</th><th>Disponíveis</th><th>Status</th><th class="col-actions">Ações</th></tr></thead>
                    <tbody>${page.conteudo.map(l => `
                        <tr>
                            <td style="color:var(--muted);">#${l.codigo}</td>
                            <td><strong>${esc(l.titulo)}</strong><span class="cell-sub">${esc(l.isbn || 'Sem ISBN')} ${l.anoPublicacao ? '• ' + l.anoPublicacao : ''}</span></td>
                            <td>${esc(l.autor)}</td>
                            <td>${esc(l.categoria || '—')}</td>
                            <td><strong>${l.exemplaresDisponiveis}</strong> de ${l.quantidadeExemplares}</td>
                            <td>${statusBadge(l.status)}</td>
                            <td class="col-actions">
                                <div class="actions-cell">
                                    <button class="btn btn-outline btn-sm" data-edit-livro='${esc(JSON.stringify(l))}'>Editar</button>
                                    <button class="btn btn-danger btn-sm" data-del-livro="${l.codigo}" data-titulo="${esc(l.titulo)}">Excluir</button>
                                </div>
                            </td>
                        </tr>`).join('')}</tbody>
                </table></div>
                ${paginacaoHtml(page)}`;

            ligarPaginacao(box, page, nova => { pagina = nova; carregar(); });
            box.querySelectorAll('[data-edit-livro]').forEach(b => b.onclick = () => abrirModalLivro(JSON.parse(b.dataset.editLivro), carregar));
            box.querySelectorAll('[data-del-livro]').forEach(b => b.onclick = () => {
                confirmarAcao('Excluir Livro', `Deseja realmente excluir "${b.dataset.titulo}" do acervo?`, 'Excluir Livro', async () => {
                    try {
                        await api(`/api/livros/${b.dataset.delLivro}`, { method: 'DELETE' });
                        toast('Livro excluído com sucesso.');
                        carregar();
                    } catch (err) { toast(err.message, 'error'); }
                });
            });
        }

        document.getElementById('btnNovoLivro').onclick = () => abrirModalLivro(null, carregar);
        document.getElementById('fLivroBusca').oninput = debounce(() => { pagina = 0; carregar(); });
        document.getElementById('fLivroCat').onchange = () => { pagina = 0; carregar(); };
        document.getElementById('fLivroStatus').onchange = () => { pagina = 0; carregar(); };
        carregar();
    }

    function abrirModalLivro(livro, onSaved) {
        abrirModal(livro ? 'Editar Livro' : 'Cadastrar Livro', `
            <form id="formLivro" class="form-grid">
                <div class="field full"><label>Título da obra *</label><input name="titulo" value="${esc(livro?.titulo)}" required /></div>
                <div class="field"><label>Autor *</label><input name="autor" value="${esc(livro?.autor)}" required /></div>
                <div class="field"><label>ISBN</label><input name="isbn" value="${esc(livro?.isbn)}" placeholder="978-..." /></div>
                <div class="field"><label>Categoria</label><input name="categoria" value="${esc(livro?.categoria)}" placeholder="Ex.: Computação" /></div>
                <div class="field"><label>Editora</label><input name="editora" value="${esc(livro?.editora)}" /></div>
                <div class="field"><label>Ano de Publicação</label><input name="anoPublicacao" type="number" value="${livro?.anoPublicacao ?? ''}" /></div>
                <div class="field"><label>Total de Exemplares *</label><input name="quantidadeExemplares" type="number" min="1" value="${livro?.quantidadeExemplares ?? 1}" required /></div>
                <div class="field full">
                    <label style="display:flex;align-items:center;gap:8px;cursor:pointer;margin-top:4px;">
                        <input type="checkbox" name="emManutencao" style="width:18px;height:18px;" ${livro?.status === 'EM_MANUTENCAO' ? 'checked' : ''} />
                        <span>Marcar exemplar como "Em manutenção" (bloqueia empréstimo)</span>
                    </label>
                </div>
                <div class="modal-footer full">
                    <button type="button" class="btn btn-outline" id="cancelLivro">Cancelar</button>
                    <button type="submit" class="btn btn-primary">Salvar Livro</button>
                </div>
            </form>`);
        document.getElementById('cancelLivro').onclick = fecharModal;
        document.getElementById('formLivro').onsubmit = async e => {
            e.preventDefault();
            const fd = new FormData(e.target);
            const body = {
                titulo: fd.get('titulo'),
                autor: fd.get('autor'),
                isbn: fd.get('isbn'),
                categoria: fd.get('categoria'),
                editora: fd.get('editora'),
                anoPublicacao: fd.get('anoPublicacao') ? Number(fd.get('anoPublicacao')) : null,
                quantidadeExemplares: Number(fd.get('quantidadeExemplares')),
                emManutencao: fd.get('emManutencao') === 'on'
            };
            try {
                if (livro) await api(`/api/livros/${livro.codigo}`, { method: 'PUT', body });
                else await api('/api/livros', { method: 'POST', body });
                toast(livro ? 'Livro atualizado!' : 'Livro cadastrado!');
                fecharModal();
                onSaved();
            } catch (err) { toast(err.message, 'error'); }
        };
    }

    // ==================== 5. GERENCIAR USUÁRIOS (UC006) ====================

    function renderUsuarios() {
        let pagina = 0;
        el.view.innerHTML = `
            <div class="page-header">
                <div>
                    <h2>Usuários e Leitores</h2>
                    <p>Gerencie alunos, professores, coordenadores e membros da equipe.</p>
                </div>
                <button class="btn btn-primary" id="btnNovoUsuario">+ Cadastrar Usuário</button>
            </div>
            <div class="card">
                <div class="toolbar">
                    <div class="field" style="flex:2;">
                        <label for="fUsuBusca">Pesquisar</label>
                        <div class="search-box">${ICON.search}<input id="fUsuBusca" placeholder="Nome, CPF, matrícula ou e-mail..." /></div>
                    </div>
                    <div class="field">
                        <label for="fUsuTipo">Perfil</label>
                        <select id="fUsuTipo">
                            <option value="">Todos</option>
                            <option value="ALUNO">Aluno</option>
                            <option value="PROFESSOR">Professor</option>
                            <option value="COORDENADOR">Coordenador</option>
                            <option value="BIBLIOTECARIO">Bibliotecário</option>
                            <option value="ADMIN">Administrador</option>
                        </select>
                    </div>
                    <div class="field">
                        <label for="fUsuStatus">Status</label>
                        <select id="fUsuStatus">
                            <option value="">Todos</option>
                            <option value="ATIVO">Ativo</option>
                            <option value="INATIVO">Inativo</option>
                        </select>
                    </div>
                </div>
                <div id="tabelaUsuarios"></div>
            </div>`;

        async function carregar() {
            const params = new URLSearchParams({
                pagina, tamanho: 12,
                busca: document.getElementById('fUsuBusca').value,
                tipo: document.getElementById('fUsuTipo').value,
                status: document.getElementById('fUsuStatus').value
            });
            const page = await api(`/api/usuarios?${params}`);
            const box = document.getElementById('tabelaUsuarios');
            if (!page.conteudo.length) {
                box.innerHTML = emptyHtml('Nenhum usuário encontrado.');
                return;
            }
            box.innerHTML = `
                <div class="table-wrap"><table>
                    <thead><tr><th>Nome / E-mail</th><th>CPF / Matrícula</th><th>Perfil</th><th>Status</th><th class="col-actions">Ações</th></tr></thead>
                    <tbody>${page.conteudo.map(u => `
                        <tr>
                            <td><strong>${esc(u.nome)}</strong><span class="cell-sub">${esc(u.email)}</span></td>
                            <td>${esc(u.cpf)}<span class="cell-sub">${esc(u.matricula || 'Sem matrícula')}</span></td>
                            <td><span class="badge badge-blue">${u.tipoUsuario}</span></td>
                            <td>${u.status === 'ATIVO' ? '<span class="badge badge-green">Ativo</span>' : '<span class="badge badge-gray">Inativo</span>'}</td>
                            <td class="col-actions">
                                <div class="actions-cell">
                                    <button class="btn btn-outline btn-sm" data-ficha="${u.codigoUsuario}">Situação</button>
                                    <button class="btn btn-outline btn-sm" data-edit-usu='${esc(JSON.stringify(u))}'>Editar</button>
                                    <button class="btn btn-danger btn-sm" data-del-usu="${u.codigoUsuario}" data-nome="${esc(u.nome)}">Excluir</button>
                                </div>
                            </td>
                        </tr>`).join('')}</tbody>
                </table></div>
                ${paginacaoHtml(page)}`;

            ligarPaginacao(box, page, nova => { pagina = nova; carregar(); });
            box.querySelectorAll('[data-ficha]').forEach(b => b.onclick = async () => {
                const s = await api(`/api/usuarios/${b.dataset.ficha}/situacao`);
                abrirModal(`Situação de ${s.usuario.nome}`, `
                    <div class="form-grid" style="font-size:0.9rem;margin-bottom:12px;">
                        <div><small style="color:var(--muted);">Perfil / CPF</small><div><strong>${s.usuario.tipoUsuario}</strong> • ${esc(s.usuario.cpf)}</div></div>
                        <div><small style="color:var(--muted);">Empréstimos ativos</small><div><strong>${s.emprestimosAtivos}</strong> de ${s.limiteEmprestimos ?? '—'}</div></div>
                        <div><small style="color:var(--muted);">Multas em aberto</small><div><strong>${fmtMoeda(s.multasPendentes)}</strong></div></div>
                        <div><small style="color:var(--muted);">Itens atrasados</small><div><strong>${s.itensAtrasados}</strong></div></div>
                    </div>
                    <div class="status-banner ${s.apto ? 'ok' : 'blocked'}">
                        ${s.apto ? '✓ Usuário apto para novos empréstimos.' : s.impedimentos.map(esc).join('<br>')}
                    </div>`);
            });
            box.querySelectorAll('[data-edit-usu]').forEach(b => b.onclick = () => abrirModalUsuario(JSON.parse(b.dataset.editUsu), carregar));
            box.querySelectorAll('[data-del-usu]').forEach(b => b.onclick = () => {
                confirmarAcao('Excluir ou Inativar Usuário',
                    `Confirma a baixa do cadastro de "${b.dataset.nome}"? Caso possua histórico anterior sem pendências, ele será marcado como INATIVO.`,
                    'Confirmar',
                    async () => {
                        try {
                            await api(`/api/usuarios/${b.dataset.delUsu}`, { method: 'DELETE' });
                            toast('Cadastro atualizado.');
                            carregar();
                        } catch (err) { toast(err.message, 'error'); }
                    });
            });
        }

        document.getElementById('btnNovoUsuario').onclick = () => abrirModalUsuario(null, carregar);
        document.getElementById('fUsuBusca').oninput = debounce(() => { pagina = 0; carregar(); });
        document.getElementById('fUsuTipo').onchange = () => { pagina = 0; carregar(); };
        document.getElementById('fUsuStatus').onchange = () => { pagina = 0; carregar(); };
        carregar();
    }

    function abrirModalUsuario(u, onSaved) {
        const opcoesPerfis = ['ALUNO', 'PROFESSOR', 'COORDENADOR', ...(isAdmin() ? ['BIBLIOTECARIO', 'ADMIN'] : [])];
        abrirModal(u ? 'Editar Usuário' : 'Cadastrar Usuário', `
            <form id="formUsuario" class="form-grid">
                <div class="field full"><label>Nome completo *</label><input name="nome" value="${esc(u?.nome)}" required /></div>
                <div class="field"><label>CPF *</label><input name="cpf" value="${esc(u?.cpf)}" placeholder="000.000.000-00" required /></div>
                <div class="field"><label>Matrícula / SIAPE</label><input name="matricula" value="${esc(u?.matricula)}" /></div>
                <div class="field"><label>E-mail (credencial de login) *</label><input name="email" type="email" value="${esc(u?.email)}" required /></div>
                <div class="field"><label>Telefone</label><input name="telefone" value="${esc(u?.telefone)}" placeholder="(34) 99999-0000" /></div>
                <div class="field full"><label>Endereço</label><input name="endereco" value="${esc(u?.endereco)}" /></div>
                <div class="field">
                    <label>Perfil *</label>
                    <select name="tipoUsuario">
                        ${opcoesPerfis.map(p => `<option value="${p}" ${u?.tipoUsuario === p ? 'selected' : ''}>${p}</option>`).join('')}
                    </select>
                </div>
                <div class="field">
                    <label>Status</label>
                    <select name="status">
                        <option value="ATIVO" ${u?.status !== 'INATIVO' ? 'selected' : ''}>ATIVO</option>
                        <option value="INATIVO" ${u?.status === 'INATIVO' ? 'selected' : ''}>INATIVO</option>
                    </select>
                </div>
                <div class="field full">
                    <label>Senha ${u ? '(deixe em branco para manter)' : '(em branco usa padrão aluno123 para leitores)'}</label>
                    <input name="senha" type="password" placeholder="Mínimo de 6 caracteres" />
                </div>
                <div class="modal-footer full">
                    <button type="button" class="btn btn-outline" id="cancelUsu">Cancelar</button>
                    <button type="submit" class="btn btn-primary">Salvar Cadastro</button>
                </div>
            </form>`);
        document.getElementById('cancelUsu').onclick = fecharModal;
        document.getElementById('formUsuario').onsubmit = async e => {
            e.preventDefault();
            const fd = new FormData(e.target);
            const body = Object.fromEntries(fd.entries());
            if (!body.senha) delete body.senha;
            try {
                if (u) await api(`/api/usuarios/${u.codigoUsuario}`, { method: 'PUT', body });
                else await api('/api/usuarios', { method: 'POST', body });
                toast(u ? 'Usuário atualizado!' : 'Usuário cadastrado!');
                fecharModal();
                onSaved();
            } catch (err) { toast(err.message, 'error'); }
        };
    }

    // ==================== 6. RESERVAS (UC009) ====================

    function renderReservas() {
        el.view.innerHTML = `
            <div class="page-header">
                <div>
                    <h2>Fila de Reservas</h2>
                    <p>Ordem de espera para livros emprestados (máximo de 3 reservas ativas por leitor).</p>
                </div>
                <button class="btn btn-primary" id="btnNovaReserva">+ Nova Reserva</button>
            </div>
            <div class="card"><div id="tabelaReservas"></div></div>`;

        async function carregar() {
            const page = await api('/api/reservas?tamanho=15');
            const box = document.getElementById('tabelaReservas');
            if (!page.conteudo.length) {
                box.innerHTML = emptyHtml('Nenhuma reserva registrada.');
                return;
            }
            const badge = s => ({
                ATIVA: '<span class="badge badge-amber">Aguardando</span>',
                ATENDIDA: '<span class="badge badge-green">Concluída</span>',
                CANCELADA: '<span class="badge badge-gray">Cancelada</span>'
            }[s]);
            box.innerHTML = `
                <div class="table-wrap"><table>
                    <thead><tr><th>#</th><th>Livro</th><th>Leitor</th><th>Data</th><th>Fila</th><th>Status</th><th class="col-actions">Ação</th></tr></thead>
                    <tbody>${page.conteudo.map(r => `
                        <tr>
                            <td style="color:var(--muted);">#${r.codigoReserva}</td>
                            <td><strong>${esc(r.livroTitulo)}</strong></td>
                            <td>${esc(r.usuarioNome)}</td>
                            <td>${fmtDataHora(r.dataReserva)}</td>
                            <td>${r.posicaoFila ? `<strong>${r.posicaoFila}º lugar</strong>` : '—'}</td>
                            <td>${badge(r.status)}</td>
                            <td class="col-actions">${r.status === 'ATIVA' ? `<button class="btn btn-danger btn-sm" data-canc-res="${r.codigoReserva}">Cancelar</button>` : '—'}</td>
                        </tr>`).join('')}</tbody>
                </table></div>`;
            box.querySelectorAll('[data-canc-res]').forEach(b => b.onclick = async () => {
                try {
                    await api(`/api/reservas/${b.dataset.cancRes}/cancelamento`, { method: 'POST' });
                    toast('Reserva cancelada.');
                    carregar();
                } catch (err) { toast(err.message, 'error'); }
            });
        }

        document.getElementById('btnNovaReserva').onclick = async () => {
            const [leitores, livros] = await Promise.all([
                api('/api/usuarios?status=ATIVO&tamanho=50'),
                api('/api/livros?status=INDISPONIVEL&tamanho=50')
            ]);
            abrirModal('Nova Reserva', `
                <form id="formReserva" class="form-grid">
                    <div class="field full">
                        <label>Leitor *</label>
                        <select name="usuarioId" required>
                            ${leitores.conteudo.map(u => `<option value="${u.codigoUsuario}">${esc(u.nome)} (${esc(u.cpf)})</option>`).join('')}
                        </select>
                    </div>
                    <div class="field full">
                        <label>Livro emprestado *</label>
                        ${livros.conteudo.length === 0
                            ? `<div class="status-banner ok">Todos os livros estão disponíveis na estante para empréstimo imediato.</div>`
                            : `<select name="livroId" required>
                                ${livros.conteudo.map(l => `<option value="${l.codigo}">${esc(l.titulo)} — ${esc(l.autor)}</option>`).join('')}
                               </select>`}
                    </div>
                    <div class="modal-footer full">
                        <button type="button" class="btn btn-outline" id="cancelRes">Fechar</button>
                        ${livros.conteudo.length ? `<button type="submit" class="btn btn-primary">Confirmar Reserva</button>` : ''}
                    </div>
                </form>`);
            document.getElementById('cancelRes').onclick = fecharModal;
            document.getElementById('formReserva').onsubmit = async e => {
                e.preventDefault();
                const fd = new FormData(e.target);
                try {
                    const r = await api('/api/reservas', {
                        method: 'POST',
                        body: { usuarioId: Number(fd.get('usuarioId')), livroId: Number(fd.get('livroId')) }
                    });
                    toast(`Reserva registrada! Posição na fila: ${r.posicaoFila}º.`);
                    fecharModal();
                    carregar();
                } catch (err) { toast(err.message, 'error'); }
            };
        };

        carregar();
    }

    // ==================== 7. BLOQUEIOS (UC005) ====================

    function renderBloqueios() {
        el.view.innerHTML = `
            <div class="page-header">
                <div>
                    <h2>Controle de Bloqueios</h2>
                    <p>Suspensões disciplinares que impedem empréstimos, renovações e reservas até a regularização.</p>
                </div>
                <button class="btn btn-primary" id="btnNovoBloq">+ Bloquear Usuário</button>
            </div>
            <div class="card"><div id="tabelaBloqueios"></div></div>`;

        async function carregar() {
            const lista = await api('/api/bloqueios');
            const box = document.getElementById('tabelaBloqueios');
            if (!lista.length) {
                box.innerHTML = emptyHtml('Nenhum bloqueio registrado.');
                return;
            }
            box.innerHTML = `
                <div class="table-wrap"><table>
                    <thead><tr><th>Usuário</th><th>Motivo</th><th>Início</th><th>Desbloqueio</th><th>Situação</th><th class="col-actions">Ação</th></tr></thead>
                    <tbody>${lista.map(b => `
                        <tr>
                            <td><strong>${esc(b.usuarioNome)}</strong></td>
                            <td>${esc(b.motivo)}</td>
                            <td>${fmtData(b.dataInicio)}</td>
                            <td>${b.dataFim ? fmtData(b.dataFim) : 'Indeterminado'}</td>
                            <td>${b.vigente ? '<span class="badge badge-red">Bloqueado</span>' : '<span class="badge badge-gray">Encerrado</span>'}</td>
                            <td class="col-actions">${b.vigente ? `<button class="btn btn-outline btn-sm" data-revogar="${b.codigoBloqueio}">Desbloquear</button>` : '—'}</td>
                        </tr>`).join('')}</tbody>
                </table></div>`;
            box.querySelectorAll('[data-revogar]').forEach(b => b.onclick = async () => {
                try {
                    await api(`/api/bloqueios/${b.dataset.revogar}/revogacao`, { method: 'POST' });
                    toast('Usuário desbloqueado.');
                    carregar();
                } catch (err) { toast(err.message, 'error'); }
            });
        }

        document.getElementById('btnNovoBloq').onclick = async () => {
            const leitores = await api('/api/usuarios?tamanho=50');
            abrirModal('Bloquear Usuário', `
                <form id="formBloq" class="form-grid">
                    <div class="field full">
                        <label>Usuário *</label>
                        <select name="usuarioId" required>
                            ${leitores.conteudo.map(u => `<option value="${u.codigoUsuario}">${esc(u.nome)} (${u.tipoUsuario})</option>`).join('')}
                        </select>
                    </div>
                    <div class="field full"><label>Motivo do bloqueio *</label><input name="motivo" maxlength="100" placeholder="Ex.: Atraso recorrente / dano ao exemplar" required /></div>
                    <div class="field"><label>Data de desbloqueio (opcional)</label><input name="dataFim" type="date" /></div>
                    <div class="modal-footer full">
                        <button type="button" class="btn btn-outline" id="cancelBloq">Cancelar</button>
                        <button type="submit" class="btn btn-danger-solid">Confirmar Bloqueio</button>
                    </div>
                </form>`);
            document.getElementById('cancelBloq').onclick = fecharModal;
            document.getElementById('formBloq').onsubmit = async e => {
                e.preventDefault();
                const fd = new FormData(e.target);
                try {
                    await api('/api/bloqueios', {
                        method: 'POST',
                        body: {
                            usuarioId: Number(fd.get('usuarioId')),
                            motivo: fd.get('motivo'),
                            dataFim: fd.get('dataFim') || null
                        }
                    });
                    toast('Usuário bloqueado.');
                    fecharModal();
                    carregar();
                } catch (err) { toast(err.message, 'error'); }
            };
        };

        carregar();
    }

    // ==================== 8. REGRAS DE EMPRÉSTIMO E MULTA (UC004) ====================

    async function renderRegras() {
        const regras = await api('/api/regras');
        el.view.innerHTML = `
            <div class="page-header">
                <div>
                    <h2>Regras de Empréstimo e Multa</h2>
                    <p>${isAdmin() ? 'Defina prazos em dias úteis, limites simultâneos, renovações e valores de multa.' : 'Modo leitura — somente Administradores podem editar as regras.'}</p>
                </div>
            </div>
            <div class="card">
                <div class="table-wrap"><table>
                    <thead><tr><th>Categoria</th><th>Prazo</th><th>Limite simultâneo</th><th>Máx. renovações</th><th>Multa diária</th><th>Teto da multa</th><th>Status</th>${isAdmin() ? '<th class="col-actions">Ação</th>' : ''}</tr></thead>
                    <tbody>${regras.map(r => `
                        <tr>
                            <td><span class="badge badge-blue">${r.tipoUsuario}</span></td>
                            <td><strong>${r.prazoDias}</strong> dias úteis</td>
                            <td>${r.limiteEmprestimos} livro(s)</td>
                            <td>Até ${r.limiteRenovacoes}x</td>
                            <td>${fmtMoeda(r.multaPorDia)}</td>
                            <td>${fmtMoeda(r.multaMax)}</td>
                            <td>${r.ativa ? '<span class="badge badge-green">Ativa</span>' : '<span class="badge badge-gray">Inativa</span>'}</td>
                            ${isAdmin() ? `<td class="col-actions"><button class="btn btn-outline btn-sm" data-edit-regra='${esc(JSON.stringify(r))}'>Configurar</button></td>` : ''}
                        </tr>`).join('')}</tbody>
                </table></div>
            </div>`;

        el.view.querySelectorAll('[data-edit-regra]').forEach(b => b.onclick = () => {
            const r = JSON.parse(b.dataset.editRegra);
            abrirModal(`Configurar Regra — ${r.tipoUsuario}`, `
                <form id="formRegra" class="form-grid">
                    <div class="field"><label>Prazo (dias úteis) *</label><input name="prazoDias" type="number" min="1" value="${r.prazoDias}" required /></div>
                    <div class="field"><label>Limite de livros *</label><input name="limiteEmprestimos" type="number" min="1" value="${r.limiteEmprestimos}" required /></div>
                    <div class="field"><label>Máximo de renovações *</label><input name="limiteRenovacoes" type="number" min="1" value="${Math.max(1, r.limiteRenovacoes)}" required /></div>
                    <div class="field"><label>Multa por dia (R$) *</label><input name="multaPorDia" type="number" step="0.10" min="0" value="${r.multaPorDia}" required /></div>
                    <div class="field"><label>Multa máxima (R$) *</label><input name="multaMax" type="number" step="1.00" min="0" value="${r.multaMax}" required /></div>
                    <div class="field"><label>Regra ativa</label>
                        <select name="ativa">
                            <option value="true" ${r.ativa ? 'selected' : ''}>Sim</option>
                            <option value="false" ${!r.ativa ? 'selected' : ''}>Não</option>
                        </select>
                    </div>
                    <div class="modal-footer full">
                        <button type="button" class="btn btn-outline" id="cancelRegra">Cancelar</button>
                        <button type="submit" class="btn btn-primary">Salvar Alterações</button>
                    </div>
                </form>`);
            document.getElementById('cancelRegra').onclick = fecharModal;
            document.getElementById('formRegra').onsubmit = async e => {
                e.preventDefault();
                const fd = new FormData(e.target);
                try {
                    await api(`/api/regras/${r.codigo}`, {
                        method: 'PUT',
                        body: {
                            prazoDias: Number(fd.get('prazoDias')),
                            limiteEmprestimos: Number(fd.get('limiteEmprestimos')),
                            limiteRenovacoes: Number(fd.get('limiteRenovacoes')),
                            multaPorDia: Number(fd.get('multaPorDia')),
                            multaMax: Number(fd.get('multaMax')),
                            ativa: fd.get('ativa') === 'true'
                        }
                    });
                    toast('Regra atualizada com sucesso!');
                    fecharModal();
                    renderRegras();
                } catch (err) { toast(err.message, 'error'); }
            };
        });
    }

    // ==================== 9. RELATÓRIOS GERENCIAIS (UC008) ====================

    function renderRelatorios() {
        el.view.innerHTML = `
            <div class="page-header">
                <div>
                    <h2>Relatórios Gerenciais</h2>
                    <p>Pré-visualize os dados por período e exporte em PDF ou planilha Excel (usuários bloqueados são omitidos).</p>
                </div>
                <div style="display:flex;gap:8px;">
                    <button class="btn btn-outline" id="btnRelXls">Exportar Excel (.xls)</button>
                    <button class="btn btn-primary" id="btnRelPdf">${ICON.file}<span>Exportar PDF</span></button>
                </div>
            </div>
            <div class="card">
                <div class="toolbar">
                    <div class="field" style="flex:1.5;">
                        <label for="relTipo">Tipo de relatório</label>
                        <select id="relTipo">
                            <option value="MOVIMENTACOES">Movimentações (Empréstimos e Devoluções)</option>
                            <option value="LIVROS">Acervo Geral de Livros</option>
                            <option value="USUARIOS">Usuários Cadastrados</option>
                        </select>
                    </div>
                    <div class="field"><label for="relIni">Data inicial</label><input id="relIni" type="date" /></div>
                    <div class="field"><label for="relFim">Data final</label><input id="relFim" type="date" /></div>
                    <button class="btn btn-outline" id="btnPreviaRel">Atualizar prévia</button>
                </div>
                <div id="boxPreviaRel"></div>
            </div>`;

        const queryRel = () => {
            const p = new URLSearchParams({ tipo: document.getElementById('relTipo').value });
            const ini = document.getElementById('relIni').value;
            const fim = document.getElementById('relFim').value;
            if (ini) p.set('inicio', ini);
            if (fim) p.set('fim', fim);
            return p.toString();
        };

        const carregarPrevia = async () => {
            const box = document.getElementById('boxPreviaRel');
            try {
                const d = await api(`/api/relatorios?${queryRel()}`);
                box.innerHTML = `
                    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;font-size:0.84rem;color:var(--muted);">
                        <span><strong style="color:var(--text);">${esc(d.titulo)}</strong> • Emitido por ${esc(d.operador)}</span>
                        <span>${fmtDataHora(d.geradoEm)} • <strong>${d.linhas.length}</strong> registro(s)</span>
                    </div>
                    <div class="table-wrap"><table>
                        <thead><tr>${d.colunas.map(c => `<th>${esc(c)}</th>`).join('')}</tr></thead>
                        <tbody>${d.linhas.map(l => `<tr>${l.map(v => `<td>${esc(v)}</td>`).join('')}</tr>`).join('')}</tbody>
                    </table></div>`;
            } catch (err) {
                box.innerHTML = emptyHtml(err.message);
            }
        };

        document.getElementById('relTipo').onchange = carregarPrevia;
        document.getElementById('btnPreviaRel').onclick = carregarPrevia;
        document.getElementById('btnRelPdf').onclick = () => abrirArquivoAutenticado(`/api/relatorios/exportar.pdf?${queryRel()}`);
        document.getElementById('btnRelXls').onclick = () => {
            const tipo = document.getElementById('relTipo').value.toLowerCase();
            abrirArquivoAutenticado(`/api/relatorios/exportar.xls?${queryRel()}`, `relatorio-${tipo}.xls`);
        };
        carregarPrevia();
    }

    // ==================== PAGINAÇÃO ====================

    function paginacaoHtml(page) {
        return `
            <div class="pagination">
                <span>Exibindo <strong>${page.conteudo.length}</strong> de <strong>${page.totalElementos}</strong> registro(s)</span>
                <div style="display:flex;gap:8px;align-items:center;">
                    <button class="btn btn-outline btn-sm" data-pg="prev" ${page.pagina === 0 ? 'disabled' : ''}>← Anterior</button>
                    <span>Página ${page.pagina + 1} de ${Math.max(1, page.totalPaginas)}</span>
                    <button class="btn btn-outline btn-sm" data-pg="next" ${page.pagina + 1 >= page.totalPaginas ? 'disabled' : ''}>Próxima →</button>
                </div>
            </div>`;
    }

    function ligarPaginacao(container, page, onChange) {
        const prev = container.querySelector('[data-pg="prev"]');
        const next = container.querySelector('[data-pg="next"]');
        if (prev) prev.onclick = () => onChange(page.pagina - 1);
        if (next) next.onclick = () => onChange(page.pagina + 1);
    }

    // ==================== EVENTOS GLOBAIS ====================

    el.toggleSenhaBtn.onclick = () => {
        el.senhaInput.type = el.senhaInput.type === 'password' ? 'text' : 'password';
        el.senhaInput.focus();
    };

    el.loginForm.onsubmit = async e => {
        e.preventDefault();
        try {
            const resp = await api('/api/auth/login', {
                method: 'POST',
                body: { login: el.loginInput.value, senha: el.senhaInput.value }
            });
            iniciarSessao(resp);
            toast(`Sessão iniciada como ${resp.usuario.nome}.`);
        } catch (err) {
            el.senhaInput.value = '';
            toast(err.message, 'error');
        }
    };

    document.querySelectorAll('[data-demo-login]').forEach(btn => {
        btn.onclick = () => {
            el.loginInput.value = btn.dataset.demoLogin;
            el.senhaInput.value = btn.dataset.demoPass;
            el.loginForm.requestSubmit();
        };
    });

    el.navList.addEventListener('click', e => {
        const btn = e.target.closest('[data-view]');
        if (btn) navegar(btn.dataset.view);
    });

    el.logoutBtn.onclick = encerrarSessao;
    el.modalClose.onclick = fecharModal;
    el.modalBackdrop.onclick = e => { if (e.target === el.modalBackdrop) fecharModal(); };
    document.addEventListener('keydown', e => {
        if (e.key === 'Escape' && !el.modalBackdrop.classList.contains('hidden')) fecharModal();
    });

    if (state.token && state.user) {
        api('/api/auth/me').then(() => mostrarApp()).catch(() => encerrarSessao());
    }
})();
