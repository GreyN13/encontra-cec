// Encontra CEC — Front-end integrado à API REST Spring Boot
// HTML, CSS e JavaScript puros, organizados por responsabilidade.

// ============================================================
// 1. CONFIGURAÇÃO E ESTADO DA APLICAÇÃO
// ============================================================

const API_BASE_URL = (window.ENCONTRA_CEC_API_URL || (window.location.protocol.startsWith("http") ? window.location.origin : "http://localhost:8080")).replace(/\/+$/, "");
const TAMANHO_PAGINA = 6;

const CHAVE_FILTROS = "encontraCEC_filtros_v3";
const CHAVE_SALVOS = "encontraCEC_saved_v2";
const CHAVE_TEMA = "encontraCEC_theme";

const $ = (seletor, raiz = document) => raiz.querySelector(seletor);
const $$ = (seletor, raiz = document) => [...raiz.querySelectorAll(seletor)];

let itensResumo = [];
let itensCatalogo = [];
let itensDisponiveis = [];
let historicoDevolucoes = [];
let itensSalvos = [];
let categorias = [];
let locais = [];
let ultimoDetalheItem = null;

let salvos = lerSalvosStorage();
let paginaAtual = 0;
let totalPaginas = 0;
let totalElementos = 0;
let apiDisponivel = false;
let ultimoElementoFocado = null;
let timerBusca = null;

// ============================================================
// 2. FUNÇÕES AUXILIARES (DATAS, ESCAPE E INTERFACE)
// ============================================================

function lerSalvosStorage() {
  try {
    const bruto = JSON.parse(localStorage.getItem(CHAVE_SALVOS) || "[]");
    if (!Array.isArray(bruto)) return new Set();
    return new Set(bruto.map((id) => String(id)).filter(Boolean));
  } catch {
    return new Set();
  }
}

function dataHoje() {
  const agora = new Date();
  const ajustada = new Date(agora.getTime() - agora.getTimezoneOffset() * 60000);
  return ajustada.toISOString().slice(0, 10);
}

function escaparHtml(valor = "") {
  const mapa = { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" };
  return String(valor).replace(/[&<>"']/g, (caractere) => mapa[caractere]);
}

function formatarData(valor) {
  if (!valor) return "—";
  const data = new Date(String(valor).slice(0, 10) + "T12:00:00");
  if (Number.isNaN(data.getTime())) return escaparHtml(valor);
  return new Intl.DateTimeFormat("pt-BR", {
    day: "2-digit",
    month: "short",
    year: "numeric"
  }).format(data).replace(".", "");
}

function rotuloStatus(statusApi) {
  return statusApi === "DEVOLVIDO" ? "Devolvido" : "Aguardando identificação";
}

function classeStatus(statusApi) {
  return statusApi === "DEVOLVIDO" ? "status-devolvido" : "";
}

function htmlStatus(statusApi) {
  return `<span class="status-tag ${classeStatus(statusApi)}">${escaparHtml(rotuloStatus(statusApi))}</span>`;
}

function htmlMidiaItem(item) {
  if (item.imagemUrl) {
    return `<img src="${escaparHtml(item.imagemUrl)}" alt="Foto de ${escaparHtml(item.nome)}" onerror="this.remove()">`
      + `<span class="emoji" aria-hidden="true">🔎</span>`;
  }
  return `<span class="emoji" aria-hidden="true">🔎</span>`;
}

function htmlEstadoVazio(titulo, mensagem, mostrarBotaoLimpar = false) {
  const botao = mostrarBotaoLimpar
    ? '<button class="secondary-button" id="emptyClearFilters" type="button">Limpar filtros</button>'
    : "";
  return `
    <div class="empty-state">
      <div class="empty-icon">⌕</div>
      <h3>${escaparHtml(titulo)}</h3>
      <p>${escaparHtml(mensagem)}</p>
      ${botao}
    </div>
  `;
}

function mostrarCarregando(elemento, mensagem = "Carregando…") {
  if (!elemento) return;
  elemento.innerHTML = `
    <div class="empty-state">
      <div class="empty-icon loading-spin">◌</div>
      <h3>${escaparHtml(mensagem)}</h3>
      <p>Aguarde um instante.</p>
    </div>
  `;
}

function mostrarToast(mensagem, tipo = "success") {
  const toast = document.createElement("div");
  toast.className = `toast ${tipo}`;
  toast.textContent = mensagem;
  $("#toastRegion").append(toast);
  setTimeout(() => toast.remove(), 4000);
}

function atualizarStatusApi(online, mensagem) {
  apiDisponivel = online;
  const barra = $("#apiStatus");
  barra.classList.toggle("api-online", online);
  barra.classList.toggle("api-offline", !online);
  $("#apiStatusText").textContent = mensagem;
  $("#retryApi").classList.toggle("hidden", online);
}

function buscarItemEmMemoria(id) {
  const listas = [itensCatalogo, itensResumo, itensDisponiveis, itensSalvos];
  for (const lista of listas) {
    const encontrado = lista.find((item) => String(item.id) === String(id));
    if (encontrado) return encontrado;
  }
  if (ultimoDetalheItem && String(ultimoDetalheItem.id) === String(id)) {
    return ultimoDetalheItem;
  }
  return null;
}

// ============================================================
// 3. COMUNICAÇÃO COM A API (FETCH + ASYNC/AWAIT)
// ============================================================

async function api(caminho, { method = "GET", body } = {}) {
  const opcoes = {
    method,
    headers: { Accept: "application/json" }
  };

  if (body !== undefined) {
    opcoes.headers["Content-Type"] = "application/json";
    opcoes.body = JSON.stringify(body);
  }

  let response;
  try {
    response = await fetch(`${API_BASE_URL}${caminho}`, opcoes);
  } catch {
    throw new Error("Não foi possível conectar ao servidor no momento.");
  }

  if (!response.ok) {
    let mensagem = "";
    if (response.status !== 204) {
      try {
        const erro = await response.json();
        if (Array.isArray(erro)) {
          mensagem = erro.map((e) => e.mensagem || e.message).filter(Boolean).join("; ");
        } else {
          mensagem = erro.mensagem || erro.message || erro.error || "";
        }
      } catch {
        // Sem JSON no corpo da resposta.
      }
    }

    let textoFinal = mensagem || `Erro do servidor (${response.status}).`;
    if (!mensagem && response.status === 400) {
      textoFinal = "Dados inválidos (400). Confira os campos preenchidos.";
    } else if (!mensagem && response.status === 404) {
      textoFinal = "Registro não encontrado (404).";
    } else if (!mensagem && response.status === 409) {
      textoFinal = "Conflito: este registro não pode ser alterado ou excluído (409).";
    }

    const erro = new Error(textoFinal);
    erro.status = response.status;
    throw erro;
  }

  if (response.status === 204) {
    return null;
  }

  const tipoConteudo = response.headers.get("content-type") || "";
  if (!tipoConteudo.includes("application/json")) {
    return null;
  }

  return response.json();
}

function extrairLista(resposta) {
  if (Array.isArray(resposta)) return resposta;
  if (resposta && Array.isArray(resposta.content)) return resposta.content;
  return [];
}

// ============================================================
// 4. CARREGAMENTO DE DADOS POR TELA
// ============================================================

async function montarResumoAlternativo(erro) {
  if (![400, 404, 405].includes(erro.status)) {
    throw erro;
  }
  const respostaItens = await api("/itens?size=200&sort=dataEncontrado,desc");
  const lista = extrairLista(respostaItens);
  const totalItens = typeof respostaItens?.totalElements === "number"
    ? respostaItens.totalElements
    : lista.length;
  const itensDevolvidos = lista.filter((item) => item.status === "DEVOLVIDO").length;
  const itensEncontrados = lista.filter((item) => item.status !== "DEVOLVIDO").length;

  return {
    totalItens,
    itensEncontrados,
    itensDevolvidos,
    totalCategorias: categorias.length,
    totalLocais: locais.length,
    recentes: lista.slice(0, 3)
  };
}

async function carregarTudo() {
  atualizarStatusApi(false, "Conectando…");
  mostrarCarregando($("#catalogGrid"), "Carregando catálogo…");

  try {
    const [respostaCategorias, respostaLocais, resumoBruto] = await Promise.all([
      api("/categorias"),
      api("/locais"),
      api("/itens/resumo").catch((erro) => ({ __erroResumo: erro }))
    ]);

    categorias = extrairLista(respostaCategorias);
    locais = extrairLista(respostaLocais);

    const resumo = resumoBruto && resumoBruto.__erroResumo
      ? await montarResumoAlternativo(resumoBruto.__erroResumo)
      : resumoBruto;

    itensResumo = Array.isArray(resumo?.recentes) ? resumo.recentes : [];

    atualizarStatusApi(true, "Online");
    renderizarResumo(resumo);
    preencherSelectsAuxiliares();
    restaurarFiltros();
    renderizarAuxiliares();

    await Promise.all([
      carregarCatalogo(),
      carregarDisponiveisDevolucao(),
      carregarHistoricoDevolucoes(),
      carregarSalvos()
    ]);
  } catch (erro) {
    itensResumo = [];
    itensCatalogo = [];
    itensDisponiveis = [];
    historicoDevolucoes = [];
    itensSalvos = [];
    categorias = [];
    locais = [];

    atualizarStatusApi(false, "Sem conexão");
    renderizarResumo(null);
    preencherSelectsAuxiliares();
    renderizarCatalogo();
    renderizarDevolucoes();
    renderizarHistoricoDevolucoes();
    renderizarAuxiliares();
    renderizarSalvos();
    mostrarToast(erro.message, "error");
  }
}

function renderizarResumo(resumo) {
  if (!resumo || !apiDisponivel) {
    $("#statTotal").textContent = "—";
    $("#statOpen").textContent = "—";
    $("#statReturned").textContent = "—";
    $("#statAux").textContent = "—";
    $("#auxSummaryText").textContent = "Categorias e espaços ativos da escola.";
    $("#recentList").innerHTML = '<div class="recent-empty">Sem conexão no momento para carregar os itens recentes.</div>';
    return;
  }

  $("#statTotal").textContent = resumo.totalItens;
  $("#statOpen").textContent = resumo.itensEncontrados;
  $("#statReturned").textContent = resumo.itensDevolvidos;
  $("#statAux").textContent = Number(resumo.totalCategorias) + Number(resumo.totalLocais);
  $("#auxSummaryText").textContent = `${resumo.totalCategorias} categorias e ${resumo.totalLocais} locais ativos.`;

  if (itensResumo.length === 0) {
    $("#recentList").innerHTML = '<div class="recent-empty">Nenhum item cadastrado ainda.</div>';
    return;
  }

  $("#recentList").innerHTML = itensResumo.map((item) => {
    const localTexto = item.localBloco ? `${item.localNome} (${item.localBloco})` : item.localNome;
    return `
      <button class="recent-row" type="button" data-detail="${escaparHtml(item.id)}">
        <div>
          <strong>${escaparHtml(item.nome)}</strong>
          <small>${escaparHtml(localTexto || "Local não informado")} · ${formatarData(item.dataEncontrado)}</small>
        </div>
        ${htmlStatus(item.status)}
      </button>
    `;
  }).join("");
}

function montarParametrosCatalogo() {
  const params = new URLSearchParams();

  const texto = $("#catalogSearch").value.trim();
  const status = $("#statusFilter").value;
  const categoriaId = $("#categoryFilter").value;
  const localId = $("#locationFilter").value;
  const dataInicial = $("#dateStartFilter").value;
  const dataFinal = $("#dateEndFilter").value;
  const ordenacao = $("#sortFilter").value;

  if (texto) params.set("texto", texto);
  if (status) params.set("status", status);
  if (categoriaId) params.set("categoriaId", categoriaId);
  if (localId) params.set("localId", localId);
  if (dataInicial) params.set("dataInicial", dataInicial);
  if (dataFinal) params.set("dataFinal", dataFinal);

  params.set("page", String(paginaAtual));
  params.set("size", String(TAMANHO_PAGINA));

  if (ordenacao === "antigos") {
    params.set("sort", "dataEncontrado,asc");
  } else if (ordenacao === "az") {
    params.set("sort", "nome,asc");
  } else {
    params.set("sort", "dataEncontrado,desc");
  }

  return params;
}

async function carregarCatalogo() {
  if (!apiDisponivel) {
    renderizarCatalogo();
    return;
  }

  mostrarCarregando($("#catalogGrid"), "Consultando catálogo…");
  $("#catalogPagination").innerHTML = "";

  try {
    const params = montarParametrosCatalogo();
    const resposta = await api(`/itens?${params.toString()}`);

    itensCatalogo = extrairLista(resposta);
    totalElementos = typeof resposta?.totalElements === "number" ? resposta.totalElements : itensCatalogo.length;
    totalPaginas = typeof resposta?.totalPages === "number" ? resposta.totalPages : 1;
    paginaAtual = typeof resposta?.number === "number" ? resposta.number : 0;

    renderizarCatalogo();
  } catch (erro) {
    itensCatalogo = [];
    totalElementos = 0;
    totalPaginas = 0;
    $("#catalogResults").textContent = "Erro na consulta";
    $("#catalogGrid").innerHTML = htmlEstadoVazio("Não foi possível filtrar", erro.message);
    $("#catalogPagination").innerHTML = "";
    mostrarToast(erro.message, "error");
  }
}

async function carregarDisponiveisDevolucao() {
  if (!apiDisponivel) {
    itensDisponiveis = [];
    renderizarDevolucoes();
    return;
  }

  try {
    const resposta = await api("/itens?status=ENCONTRADO&size=100&sort=dataEncontrado,desc");
    itensDisponiveis = extrairLista(resposta);
    renderizarDevolucoes();
  } catch (erro) {
    itensDisponiveis = [];
    renderizarDevolucoes();
    mostrarToast(erro.message, "error");
  }
}

async function carregarHistoricoDevolucoes() {
  if (!apiDisponivel) {
    historicoDevolucoes = [];
    renderizarHistoricoDevolucoes();
    return;
  }

  try {
    const resposta = await api("/devolucoes");
    historicoDevolucoes = extrairLista(resposta);
  } catch {
    historicoDevolucoes = [];
  }
  renderizarHistoricoDevolucoes();
}

async function carregarSalvos() {
  if (!apiDisponivel || salvos.size === 0) {
    itensSalvos = [];
    renderizarSalvos();
    return;
  }

  const ids = [...salvos];
  const resultados = await Promise.all(
    ids.map(async (id) => {
      try {
        return await api(`/itens/${encodeURIComponent(id)}`);
      } catch (erro) {
        if (erro.status === 404) {
          salvos.delete(id);
        }
        return null;
      }
    })
  );

  localStorage.setItem(CHAVE_SALVOS, JSON.stringify([...salvos]));
  itensSalvos = resultados.filter(Boolean);
  renderizarSalvos();
}

// ============================================================
// 5. RENDERIZAÇÃO DAS TELAS E CARDS
// ============================================================

function htmlCardItem(item) {
  const estaSalvo = salvos.has(String(item.id));
  const localTexto = item.localBloco
    ? `${item.localNome} (${item.localBloco})`
    : (item.localNome || "Local não informado");

  return `
    <article class="item-card">
      <div class="item-art">
        ${htmlMidiaItem(item)}
        <span class="art-tag">${htmlStatus(item.status)}</span>
        <button class="save-button ${estaSalvo ? "saved" : ""}" type="button" data-save="${escaparHtml(item.id)}" aria-label="Salvar item">
          ${estaSalvo ? "♥" : "♡"}
        </button>
      </div>
      <div class="item-info">
        <h3>${escaparHtml(item.nome)}</h3>
        <p class="item-description">${escaparHtml(item.descricao || "Sem descrição.")}</p>
        <div class="item-meta">
          <span>⌖ ${escaparHtml(localTexto)}</span>
          <span>▦ ${escaparHtml(item.categoriaNome || "Sem categoria")}</span>
        </div>
        <div class="item-footer">
          <span class="item-date">${formatarData(item.dataEncontrado)}</span>
          <button class="card-open" type="button" data-detail="${escaparHtml(item.id)}">Ver detalhes →</button>
        </div>
      </div>
    </article>
  `;
}

function renderizarCatalogo() {
  const rotulo = totalElementos === 1 ? "item encontrado" : "itens encontrados";
  $("#catalogResults").textContent = apiDisponivel ? `${totalElementos} ${rotulo}` : "Sem conexão";

  if (itensCatalogo.length > 0) {
    $("#catalogGrid").innerHTML = itensCatalogo.map(htmlCardItem).join("");
  } else {
    $("#catalogGrid").innerHTML = htmlEstadoVazio(
      apiDisponivel ? "Nenhum item encontrado" : "Aguardando conexão",
      apiDisponivel ? "Tente outro termo ou limpe os filtros." : "Sem conexão no momento para exibir o catálogo.",
      apiDisponivel
    );
  }

  renderizarPaginacao();
}

function renderizarPaginacao() {
  const container = $("#catalogPagination");
  if (!apiDisponivel || totalPaginas <= 1) {
    container.innerHTML = "";
    return;
  }

  const desabilitarAnterior = paginaAtual <= 0 ? "disabled" : "";
  const desabilitarProxima = paginaAtual >= totalPaginas - 1 ? "disabled" : "";

  container.innerHTML = `
    <button class="secondary-button" id="btnPrevPage" type="button" ${desabilitarAnterior}>← Anterior</button>
    <span class="page-info">Página ${paginaAtual + 1} de ${totalPaginas}</span>
    <button class="secondary-button" id="btnNextPage" type="button" ${desabilitarProxima}>Próxima →</button>
  `;
}

function atualizarDestaqueDevolucao() {
  const selecionado = $("#returnItem").value;
  $$("#returnList .return-row").forEach((linha) => {
    const botao = linha.querySelector("[data-select-return]");
    linha.classList.toggle("selected", Boolean(botao && String(botao.dataset.selectReturn) === String(selecionado)));
  });
}

function renderizarDevolucoes() {
  preencherSelect(
    $("#returnItem"),
    itensDisponiveis,
    "Selecione um item disponível",
    (item) => `${item.nome} — ${item.localNome}`
  );
  $("#returnCount").textContent = String(itensDisponiveis.length);

  if (itensDisponiveis.length === 0) {
    $("#returnList").innerHTML = htmlEstadoVazio(
      apiDisponivel ? "Nenhum item pendente" : "Sem conexão",
      apiDisponivel ? "Todos os itens cadastrados já foram devolvidos." : "Não foi possível carregar os itens no momento."
    );
    return;
  }

  $("#returnList").innerHTML = itensDisponiveis.map((item) => `
    <div class="return-row">
      <button class="return-select-btn" type="button" data-select-return="${escaparHtml(item.id)}">
        <strong>${escaparHtml(item.nome)}</strong>
        <small>${escaparHtml(item.localNome)} · ${formatarData(item.dataEncontrado)}</small>
      </button>
      <button class="icon-chip" type="button" data-detail="${escaparHtml(item.id)}">Ver</button>
    </div>
  `).join("");

  atualizarDestaqueDevolucao();
}

function filtrarHistoricoEmMemoria() {
  const termo = ($("#historySearch")?.value || "").trim().toLowerCase();
  if (!termo) return historicoDevolucoes;

  return historicoDevolucoes.filter((registro) => {
    const campos = [
      registro.itemNome,
      registro.nomeRecebedor,
      registro.turmaOuSetor,
      registro.categoriaNome,
      registro.localNome,
      registro.observacao
    ];
    return campos.some((valor) => String(valor || "").toLowerCase().includes(termo));
  });
}

function renderizarHistoricoDevolucoes() {
  const listaEl = $("#returnHistoryList");
  const countEl = $("#returnHistoryCount");
  const exportBtn = $("#exportHistoryCsv");
  if (!listaEl || !countEl) return;

  const filtrados = filtrarHistoricoEmMemoria();
  countEl.textContent = String(filtrados.length);
  if (exportBtn) {
    exportBtn.disabled = filtrados.length === 0;
  }

  if (filtrados.length === 0) {
    listaEl.innerHTML = htmlEstadoVazio(
      apiDisponivel ? "Nenhuma devolução registrada" : "Sem conexão",
      apiDisponivel
        ? "As devoluções confirmadas aparecerão aqui com data e recebedor."
        : "O histórico será carregado quando houver conexão com a API."
    );
    return;
  }

  listaEl.innerHTML = filtrados.map((registro) => {
    const origem = [registro.categoriaNome, registro.localNome].filter(Boolean).join(" · ");
    const obsHtml = registro.observacao
      ? `<p class="history-obs">${escaparHtml(registro.observacao)}</p>`
      : "";
    return `
      <div class="history-row">
        <div class="history-row-main">
          <div class="history-row-top">
            <button class="history-item-btn" type="button" data-detail="${escaparHtml(registro.itemId)}">
              ${escaparHtml(registro.itemNome || `Item #${registro.itemId}`)}
            </button>
            <span class="status-tag status-devolvido">${formatarData(registro.dataDevolucao)}</span>
          </div>
          <p class="history-row-meta">
            <strong>Recebido por:</strong> ${escaparHtml(registro.nomeRecebedor)} (${escaparHtml(registro.turmaOuSetor)})
            ${origem ? ` · <span>${escaparHtml(origem)}</span>` : ""}
          </p>
          ${obsHtml}
        </div>
        <button class="icon-chip" type="button" data-detail="${escaparHtml(registro.itemId)}">Ver</button>
      </div>
    `;
  }).join("");
}

function escaparCsv(valor) {
  const texto = String(valor ?? "").replace(/"/g, '""');
  return `"${texto}"`;
}

function exportarHistoricoCsv() {
  const registros = filtrarHistoricoEmMemoria();
  if (registros.length === 0) {
    mostrarToast("Não há devoluções para exportar.", "error");
    return;
  }

  const cabecalho = ["ID", "Item", "Categoria", "Local", "Recebedor", "Turma/Setor", "Data da Devolucao", "Observacao"];
  const linhas = registros.map((r) => [
    r.id,
    r.itemNome || "",
    r.categoriaNome || "",
    r.localNome || "",
    r.nomeRecebedor || "",
    r.turmaOuSetor || "",
    r.dataDevolucao || "",
    r.observacao || ""
  ].map(escaparCsv).join(";"));

  const csv = "\uFEFF" + [cabecalho.map(escaparCsv).join(";"), ...linhas].join("\r\n");
  const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = `historico-devolucoes-cec-${dataHoje()}.csv`;
  document.body.append(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(url);
  mostrarToast("Relatório CSV exportado.");
}

function renderizarAuxiliares() {
  const listaCategorias = $("#categoryList");
  const listaLocais = $("#locationList");

  if (categorias.length > 0) {
    listaCategorias.innerHTML = categorias.map((cat) => `
      <div class="aux-list-row">
        <div class="aux-list-info">
          <strong>${escaparHtml(cat.nome)}</strong>
          <small>${escaparHtml(cat.descricao || "Sem descrição")}</small>
        </div>
        <div class="aux-row-actions">
          <button class="icon-chip" type="button" data-aux-edit="${escaparHtml(cat.id)}" data-aux-kind="categorias">Editar</button>
          <button class="icon-chip danger" type="button" data-aux-delete="${escaparHtml(cat.id)}" data-aux-kind="categorias" aria-label="Excluir ${escaparHtml(cat.nome)}">×</button>
        </div>
      </div>
    `).join("");
  } else {
    listaCategorias.innerHTML = htmlEstadoVazio(
      apiDisponivel ? "Nenhuma categoria" : "Sem conexão",
      apiDisponivel ? "Adicione a primeira categoria acima." : "Categorias serão carregadas quando houver conexão."
    );
  }

  if (locais.length > 0) {
    listaLocais.innerHTML = locais.map((loc) => `
      <div class="aux-list-row">
        <div class="aux-list-info">
          <strong>${escaparHtml(loc.nome)} · ${escaparHtml(loc.bloco)}</strong>
          <small>${escaparHtml(loc.descricao || "Sem descrição")}</small>
        </div>
        <div class="aux-row-actions">
          <button class="icon-chip" type="button" data-aux-edit="${escaparHtml(loc.id)}" data-aux-kind="locais">Editar</button>
          <button class="icon-chip danger" type="button" data-aux-delete="${escaparHtml(loc.id)}" data-aux-kind="locais" aria-label="Excluir ${escaparHtml(loc.nome)}">×</button>
        </div>
      </div>
    `).join("");
  } else {
    listaLocais.innerHTML = htmlEstadoVazio(
      apiDisponivel ? "Nenhum local" : "Sem conexão",
      apiDisponivel ? "Adicione o primeiro local acima." : "Locais serão carregados quando houver conexão."
    );
  }

  $("#auxApiNote").textContent = apiDisponivel
    ? "Cadastros auxiliares atualizados."
    : "Aguardando conexão com o servidor.";
}

function renderizarSalvos() {
  const quantidade = salvos.size;
  $$(".saved-count").forEach((badge) => {
    badge.textContent = String(quantidade);
    badge.classList.toggle("hidden", quantidade === 0);
  });
  $("#clearSavedBtn").classList.toggle("hidden", quantidade === 0);

  if (itensSalvos.length > 0) {
    $("#savedGrid").innerHTML = itensSalvos.map(htmlCardItem).join("");
  } else if (!apiDisponivel && quantidade > 0) {
    $("#savedGrid").innerHTML = htmlEstadoVazio(
      "Sem conexão",
      `Não foi possível carregar seus ${quantidade} itens salvos no momento.`
    );
  } else {
    $("#savedGrid").innerHTML = htmlEstadoVazio(
      "Nenhum item salvo",
      "Clique no coração de qualquer item para guardá-lo aqui."
    );
  }
}

function preencherSelect(selectEl, lista, textoPadrao, formatarRotulo) {
  const valorAtual = selectEl.value;
  const opcoes = [`<option value="">${escaparHtml(textoPadrao)}</option>`];
  lista.forEach((item) => {
    const rotulo = formatarRotulo ? formatarRotulo(item) : item.nome;
    opcoes.push(`<option value="${escaparHtml(item.id)}">${escaparHtml(rotulo)}</option>`);
  });
  selectEl.innerHTML = opcoes.join("");
  selectEl.value = valorAtual;
}

function preencherSelectsAuxiliares() {
  preencherSelect($("#itemCategory"), categorias, "Selecione uma categoria");
  preencherSelect($("#itemLocation"), locais, "Selecione o local", (l) => `${l.nome} (${l.bloco})`);
  preencherSelect($("#categoryFilter"), categorias, "Todas as categorias");
  preencherSelect($("#locationFilter"), locais, "Todos os locais", (l) => `${l.nome} (${l.bloco})`);
}

// ============================================================
// 6. NAVEGAÇÃO, MODAIS E DETALHE DO ITEM
// ============================================================

function mostrarTela(nomeTela) {
  $$(".content-view").forEach((secao) => {
    secao.classList.toggle("active", secao.id === `view-${nomeTela}`);
  });
  $$(".nav-link").forEach((link) => {
    link.classList.toggle("active", link.dataset.view === nomeTela);
  });
  fecharMenuMobile();
  window.scrollTo({ top: 0, behavior: "smooth" });
  agendarParallaxEasterEggs();
}

function fecharMenuMobile() {
  $("#navMenu").classList.remove("open");
  $("#mobileMenu").setAttribute("aria-expanded", "false");
}

function abrirModal(idModal) {
  const modal = $("#" + idModal);
  ultimoElementoFocado = document.activeElement;
  modal.classList.add("open");
  modal.setAttribute("aria-hidden", "false");
  document.body.style.overflow = "hidden";

  const primeiroCampo = modal.querySelector(
    "input:not([type=hidden]):not([disabled]), select:not([disabled]), textarea:not([disabled]), button:not([disabled])"
  );
  setTimeout(() => primeiroCampo?.focus(), 30);
}

function fecharModal(idModal) {
  const modal = $("#" + idModal);
  modal.classList.remove("open");
  modal.setAttribute("aria-hidden", "true");

  if (!$(".modal-backdrop.open")) {
    document.body.style.overflow = "";
  }
  if (ultimoElementoFocado && ultimoElementoFocado.isConnected) {
    ultimoElementoFocado.focus();
  }
}

function abrirFormularioItem(item = null) {
  $("#itemForm").reset();
  $("#editId").value = item ? item.id : "";
  $("#formError").textContent = "";
  $("#modalTitle").textContent = item ? "Editar objeto" : "Cadastrar objeto";

  $("#itemName").value = item ? item.nome : "";
  $("#itemCategory").value = item ? item.categoriaId : "";
  $("#itemLocation").value = item ? item.localId : "";
  $("#itemDate").value = item ? String(item.dataEncontrado || "").slice(0, 10) : dataHoje();
  $("#itemDescription").value = item ? item.descricao : "";
  $("#itemPhoto").value = item && item.imagemUrl ? item.imagemUrl : "";

  atualizarPreviaFoto($("#itemPhoto").value);
  abrirModal("itemModal");
}

function atualizarPreviaFoto(url) {
  const previa = $("#photoPreview");
  const valor = url.trim();
  if (!valor || !/^https?:\/\//i.test(valor)) {
    previa.style.display = "none";
    previa.innerHTML = "";
    return;
  }
  previa.innerHTML = `<img src="${escaparHtml(valor)}" alt="Prévia da foto" onerror="this.parentElement.style.display='none'">`;
  previa.style.display = "block";
}

async function abrirDetalhes(id) {
  const conteudo = $("#detailContent");
  mostrarCarregando(conteudo, "Carregando detalhes…");
  abrirModal("detailModal");

  try {
    const item = await api(`/itens/${encodeURIComponent(id)}`);
    ultimoDetalheItem = item;

    const disponivel = item.status !== "DEVOLVIDO";
    const localCompleto = item.localBloco
      ? `${item.localNome} (${item.localBloco})`
      : (item.localNome || "—");

    let blocoDevolucao = "";
    if (item.devolucao) {
      const dev = item.devolucao;
      blocoDevolucao = `
        <div class="devolucao-box">
          <h3>Histórico da devolução</h3>
          <p><strong>Recebido por:</strong> ${escaparHtml(dev.nomeRecebedor)}</p>
          <p><strong>Turma / Setor:</strong> ${escaparHtml(dev.turmaOuSetor)}</p>
          <p><strong>Data da devolução:</strong> ${formatarData(dev.dataDevolucao)}</p>
          ${dev.observacao ? `<p><strong>Observação:</strong> ${escaparHtml(dev.observacao)}</p>` : ""}
        </div>
      `;
    }

    const acoesGestao = disponivel
      ? `
        <button class="secondary-button" type="button" data-edit="${escaparHtml(item.id)}">Editar</button>
        <button class="secondary-button" type="button" data-delete="${escaparHtml(item.id)}">Excluir</button>
        <button class="green-button" type="button" data-start-return="${escaparHtml(item.id)}">Devolver →</button>
      `
      : `<p class="field-hint">Item já devolvido; o histórico foi preservado e não pode ser alterado.</p>`;

    conteudo.innerHTML = `
      <div class="detail-art">${htmlMidiaItem(item)}</div>
      <div class="detail-body">
        ${htmlStatus(item.status)}
        <h2 id="detailTitle">${escaparHtml(item.nome)}</h2>
        <p>${escaparHtml(item.descricao || "Sem descrição.")}</p>
        <div class="detail-facts">
          <div class="detail-fact"><small>CATEGORIA</small><b>${escaparHtml(item.categoriaNome || "—")}</b></div>
          <div class="detail-fact"><small>LOCAL</small><b>${escaparHtml(localCompleto)}</b></div>
          <div class="detail-fact"><small>DATA ENCONTRADO</small><b>${formatarData(item.dataEncontrado)}</b></div>
          <div class="detail-fact"><small>SITUAÇÃO</small><b>${escaparHtml(rotuloStatus(item.status))}</b></div>
        </div>
        ${blocoDevolucao}
        <div class="detail-actions">
          <button class="secondary-button" type="button" data-save="${escaparHtml(item.id)}">
            ${salvos.has(String(item.id)) ? "♥ Salvo" : "♡ Salvar"}
          </button>
          ${acoesGestao}
        </div>
      </div>
    `;
  } catch (erro) {
    conteudo.innerHTML = `
      <div class="detail-body">
        <h2 id="detailTitle">Não foi possível abrir o item</h2>
        <p>${escaparHtml(erro.message)}</p>
      </div>
    `;
    mostrarToast(erro.message, "error");
  }
}

// ============================================================
// 7. ARMAZENAMENTO LOCAL (FILTROS E SALVOS)
// ============================================================

function salvarFiltros() {
  const filtros = {
    texto: $("#catalogSearch").value,
    status: $("#statusFilter").value,
    categoriaId: $("#categoryFilter").value,
    localId: $("#locationFilter").value,
    dataInicial: $("#dateStartFilter").value,
    dataFinal: $("#dateEndFilter").value,
    ordenacao: $("#sortFilter").value
  };
  localStorage.setItem(CHAVE_FILTROS, JSON.stringify(filtros));
}

function restaurarFiltros() {
  try {
    const filtros = JSON.parse(localStorage.getItem(CHAVE_FILTROS) || "{}");
    const statusValido = ["", "ENCONTRADO", "DEVOLVIDO"].includes(filtros.status) ? filtros.status : "";
    const ordemValida = ["recentes", "antigos", "az"].includes(filtros.ordenacao) ? filtros.ordenacao : "recentes";
    const categoriaValida = categorias.some((c) => String(c.id) === String(filtros.categoriaId))
      ? String(filtros.categoriaId)
      : "";
    const localValido = locais.some((l) => String(l.id) === String(filtros.localId))
      ? String(filtros.localId)
      : "";
    const dataIso = /^\d{4}-\d{2}-\d{2}$/;
    let dataInicial = dataIso.test(filtros.dataInicial || "") ? filtros.dataInicial : "";
    let dataFinal = dataIso.test(filtros.dataFinal || "") ? filtros.dataFinal : "";
    if (dataInicial && dataFinal && dataInicial > dataFinal) {
      dataInicial = "";
      dataFinal = "";
    }

    $("#catalogSearch").value = typeof filtros.texto === "string" ? filtros.texto : "";
    $("#statusFilter").value = statusValido;
    $("#categoryFilter").value = categoriaValida;
    $("#locationFilter").value = localValido;
    $("#dateStartFilter").value = dataInicial;
    $("#dateEndFilter").value = dataFinal;
    $("#sortFilter").value = ordemValida;

    salvarFiltros();
  } catch {
    localStorage.removeItem(CHAVE_FILTROS);
  }
}

function limparFiltros() {
  $("#catalogSearch").value = "";
  $("#statusFilter").value = "";
  $("#categoryFilter").value = "";
  $("#locationFilter").value = "";
  $("#dateStartFilter").value = "";
  $("#dateEndFilter").value = "";
  $("#sortFilter").value = "recentes";
  paginaAtual = 0;

  salvarFiltros();
  carregarCatalogo();
}

function alternarSalvo(id) {
  const chave = String(id);
  if (salvos.has(chave)) {
    salvos.delete(chave);
    itensSalvos = itensSalvos.filter((item) => String(item.id) !== chave);
  } else {
    salvos.add(chave);
    const encontrado = buscarItemEmMemoria(id);
    if (encontrado && !itensSalvos.some((item) => String(item.id) === chave)) {
      itensSalvos.unshift(encontrado);
    }
  }

  localStorage.setItem(CHAVE_SALVOS, JSON.stringify([...salvos]));
  renderizarSalvos();
  renderizarCatalogo();

  if ($("#detailModal").classList.contains("open") && ultimoDetalheItem && String(ultimoDetalheItem.id) === chave) {
    const botaoDetalhe = $("#detailContent [data-save]");
    if (botaoDetalhe) {
      botaoDetalhe.textContent = salvos.has(chave) ? "♥ Salvo" : "♡ Salvar";
    }
  }

  mostrarToast(salvos.has(chave) ? "Item salvo." : "Item removido dos salvos.");
}

// ============================================================
// 8. SUBMISSÃO DOS FORMULÁRIOS
// ============================================================

$("#itemForm").addEventListener("submit", async (evento) => {
  evento.preventDefault();
  const erroEl = $("#formError");
  erroEl.textContent = "";

  if (!evento.currentTarget.reportValidity()) return;

  const id = $("#editId").value;
  const imagemUrl = $("#itemPhoto").value.trim();
  const corpo = {
    nome: $("#itemName").value.trim(),
    descricao: $("#itemDescription").value.trim(),
    dataEncontrado: $("#itemDate").value,
    categoriaId: Number($("#itemCategory").value),
    localId: Number($("#itemLocation").value),
    ...(id ? { imagemUrl } : (imagemUrl ? { imagemUrl } : {}))
  };

  try {
    const itemSalvo = await api(id ? `/itens/${encodeURIComponent(id)}` : "/itens", {
      method: id ? "PUT" : "POST",
      body: corpo
    });
    fecharModal("itemModal");
    mostrarToast(id ? "Objeto atualizado com sucesso." : "Objeto cadastrado com sucesso.");
    await carregarTudo();
    if (itemSalvo && itemSalvo.id) {
      abrirDetalhes(itemSalvo.id);
    }
  } catch (erro) {
    erroEl.textContent = erro.message;
    mostrarToast(erro.message, "error");
  }
});

$("#itemPhoto").addEventListener("input", (evento) => {
  atualizarPreviaFoto(evento.target.value);
});

$("#returnForm").addEventListener("submit", async (evento) => {
  evento.preventDefault();
  $("#returnError").textContent = "";

  if (!evento.currentTarget.reportValidity()) return;

  const itemId = $("#returnItem").value;
  if (!itemId) {
    $("#returnError").textContent = "Selecione um objeto.";
    return;
  }

  if (!confirm("Confirmar a devolução deste objeto e registrar os dados do recebedor?")) {
    return;
  }

  const corpo = {
    nomeRecebedor: $("#receiverName").value.trim(),
    turmaOuSetor: $("#receiverRef").value.trim(),
    dataDevolucao: $("#returnDate").value,
    observacao: $("#returnNotes").value.trim()
  };

  try {
    await api(`/itens/${encodeURIComponent(itemId)}/devolucoes`, {
      method: "POST",
      body: corpo
    });
    evento.currentTarget.reset();
    $("#returnDate").value = dataHoje();
    mostrarToast("Devolução registrada com sucesso.");
    await carregarTudo();
  } catch (erro) {
    $("#returnError").textContent = erro.message;
    mostrarToast(erro.message, "error");
  }
});

$("#returnItem").addEventListener("change", atualizarDestaqueDevolucao);
$("#historySearch")?.addEventListener("input", renderizarHistoricoDevolucoes);
$("#exportHistoryCsv")?.addEventListener("click", exportarHistoricoCsv);

function cancelarEdicaoCategoria() {
  $("#editCategoryId").value = "";
  $("#categoryForm").reset();
  $("#categorySubmitBtn").textContent = "＋ Adicionar";
  $("#cancelCategoryEdit").classList.add("hidden");
}

function cancelarEdicaoLocal() {
  $("#editLocationId").value = "";
  $("#locationForm").reset();
  $("#locationSubmitBtn").textContent = "＋ Adicionar";
  $("#cancelLocationEdit").classList.add("hidden");
}

$("#cancelCategoryEdit").addEventListener("click", cancelarEdicaoCategoria);
$("#cancelLocationEdit").addEventListener("click", cancelarEdicaoLocal);

$("#categoryForm").addEventListener("submit", async (evento) => {
  evento.preventDefault();
  const id = $("#editCategoryId").value;
  const nome = $("#newCategory").value.trim();
  const descricao = $("#newCategoryDescription").value.trim();
  if (!nome || !descricao) return;

  try {
    await api(id ? `/categorias/${encodeURIComponent(id)}` : "/categorias", {
      method: id ? "PUT" : "POST",
      body: { nome, descricao }
    });
    cancelarEdicaoCategoria();
    mostrarToast(id ? "Categoria atualizada." : "Categoria cadastrada.");
    await carregarTudo();
  } catch (erro) {
    mostrarToast(erro.message, "error");
  }
});

$("#locationForm").addEventListener("submit", async (evento) => {
  evento.preventDefault();
  const id = $("#editLocationId").value;
  const nome = $("#newLocation").value.trim();
  const bloco = $("#newLocationBlock").value.trim();
  const descricao = $("#newLocationDescription").value.trim();
  if (!nome || !bloco || !descricao) return;

  try {
    await api(id ? `/locais/${encodeURIComponent(id)}` : "/locais", {
      method: id ? "PUT" : "POST",
      body: { nome, bloco, descricao }
    });
    cancelarEdicaoLocal();
    mostrarToast(id ? "Local atualizado." : "Local cadastrado.");
    await carregarTudo();
  } catch (erro) {
    mostrarToast(erro.message, "error");
  }
});

// ============================================================
// 9. EVENTOS DE CLIQUE, FILTROS E TECLADO
// ============================================================

function aplicarFiltros() {
  paginaAtual = 0;
  salvarFiltros();
  carregarCatalogo();
}

$("#catalogSearch").addEventListener("input", () => {
  clearTimeout(timerBusca);
  timerBusca = setTimeout(aplicarFiltros, 300);
});

["#statusFilter", "#categoryFilter", "#locationFilter", "#dateStartFilter", "#dateEndFilter", "#sortFilter"]
  .forEach((seletor) => {
    $(seletor).addEventListener("change", aplicarFiltros);
  });

$("#clearFilters").addEventListener("click", limparFiltros);

$("#heroSearch").addEventListener("keydown", (evento) => {
  if (evento.key === "Enter") {
    $("#heroSearchButton").click();
  }
});

$("#clearSavedBtn").addEventListener("click", () => {
  if (!confirm("Remover todos os itens da sua lista de salvos?")) return;
  salvos.clear();
  itensSalvos = [];
  localStorage.setItem(CHAVE_SALVOS, "[]");
  renderizarSalvos();
  renderizarCatalogo();
  mostrarToast("Lista de salvos limpa.");
});

document.addEventListener("click", async (evento) => {
  const alvo = evento.target;

  const botaoAccordion = alvo.closest(".accordion-btn");
  if (botaoAccordion) {
    const item = botaoAccordion.closest(".accordion-item");
    const estavaAberto = item.classList.contains("open");
    $$("#infoAccordion .accordion-item").forEach((bloco) => {
      bloco.classList.remove("open");
      bloco.querySelector(".accordion-btn").setAttribute("aria-expanded", "false");
    });
    if (!estavaAberto) {
      item.classList.add("open");
      botaoAccordion.setAttribute("aria-expanded", "true");
    }
    return;
  }

  const botaoView = alvo.closest("[data-view]");
  if (botaoView) {
    if (botaoView.tagName === "A") evento.preventDefault();
    mostrarTela(botaoView.dataset.view);
    return;
  }

  const botaoIr = alvo.closest("[data-go]");
  if (botaoIr) {
    mostrarTela(botaoIr.dataset.go);
    return;
  }

  const pilulaStatus = alvo.closest("[data-filter-status]");
  if (pilulaStatus) {
    $("#catalogSearch").value = "";
    $("#statusFilter").value = pilulaStatus.dataset.filterStatus;
    $("#categoryFilter").value = "";
    $("#locationFilter").value = "";
    $("#dateStartFilter").value = "";
    $("#dateEndFilter").value = "";
    $("#sortFilter").value = "recentes";
    mostrarTela("catalogo");
    aplicarFiltros();
    return;
  }

  const botaoFechar = alvo.closest("[data-close]");
  if (botaoFechar) {
    fecharModal(botaoFechar.dataset.close);
    return;
  }

  const botaoSalvar = alvo.closest("[data-save]");
  if (botaoSalvar) {
    alternarSalvo(botaoSalvar.dataset.save);
    return;
  }

  const botaoDetalhes = alvo.closest("[data-detail]");
  if (botaoDetalhes) {
    abrirDetalhes(botaoDetalhes.dataset.detail);
    return;
  }

  const botaoSelecionarDevolucao = alvo.closest("[data-select-return]");
  if (botaoSelecionarDevolucao) {
    $("#returnItem").value = botaoSelecionarDevolucao.dataset.selectReturn;
    atualizarDestaqueDevolucao();
    $("#receiverName").focus();
    return;
  }

  const botaoEditar = alvo.closest("[data-edit]");
  if (botaoEditar) {
    const id = botaoEditar.dataset.edit;
    const item = buscarItemEmMemoria(id);
    if (!item) return;
    fecharModal("detailModal");
    abrirFormularioItem(item);
    return;
  }

  const botaoExcluir = alvo.closest("[data-delete]");
  if (botaoExcluir) {
    const id = botaoExcluir.dataset.delete;
    const item = buscarItemEmMemoria(id);
    const nome = item ? item.nome : `#${id}`;
    if (!confirm(`Excluir "${nome}"? Esta ação não pode ser desfeita.`)) return;

    try {
      await api(`/itens/${encodeURIComponent(id)}`, { method: "DELETE" });
      salvos.delete(String(id));
      localStorage.setItem(CHAVE_SALVOS, JSON.stringify([...salvos]));
      fecharModal("detailModal");
      mostrarToast("Objeto excluído.");
      await carregarTudo();
    } catch (erro) {
      mostrarToast(erro.message, "error");
    }
    return;
  }

  const botaoDevolver = alvo.closest("[data-start-return]");
  if (botaoDevolver) {
    const id = botaoDevolver.dataset.startReturn;
    fecharModal("detailModal");
    mostrarTela("devolucao");
    $("#returnError").textContent = "";
    $("#returnItem").value = id;
    $("#returnDate").value = dataHoje();
    atualizarDestaqueDevolucao();
    return;
  }

  const botaoEditarAux = alvo.closest("[data-aux-edit]");
  if (botaoEditarAux) {
    const id = botaoEditarAux.dataset.auxEdit;
    const tipo = botaoEditarAux.dataset.auxKind;
    if (tipo === "categorias") {
      const cat = categorias.find((c) => String(c.id) === String(id));
      if (!cat) return;
      $("#editCategoryId").value = cat.id;
      $("#newCategory").value = cat.nome;
      $("#newCategoryDescription").value = cat.descricao || "";
      $("#categorySubmitBtn").textContent = "Salvar edição";
      $("#cancelCategoryEdit").classList.remove("hidden");
      $("#newCategory").focus();
    } else if (tipo === "locais") {
      const loc = locais.find((l) => String(l.id) === String(id));
      if (!loc) return;
      $("#editLocationId").value = loc.id;
      $("#newLocation").value = loc.nome;
      $("#newLocationBlock").value = loc.bloco || "";
      $("#newLocationDescription").value = loc.descricao || "";
      $("#locationSubmitBtn").textContent = "Salvar edição";
      $("#cancelLocationEdit").classList.remove("hidden");
      $("#newLocation").focus();
    }
    return;
  }

  const botaoExcluirAux = alvo.closest("[data-aux-delete]");
  if (botaoExcluirAux) {
    if (!confirm("Excluir este cadastro auxiliar?")) return;
    const id = botaoExcluirAux.dataset.auxDelete;
    const tipo = botaoExcluirAux.dataset.auxKind;
    try {
      await api(`/${tipo}/${encodeURIComponent(id)}`, { method: "DELETE" });
      if (tipo === "categorias" && String($("#editCategoryId").value) === String(id)) {
        cancelarEdicaoCategoria();
      }
      if (tipo === "locais" && String($("#editLocationId").value) === String(id)) {
        cancelarEdicaoLocal();
      }
      mostrarToast("Cadastro excluído.");
      await carregarTudo();
    } catch (erro) {
      mostrarToast(erro.message, "error");
    }
    return;
  }

  if (alvo.closest("#btnPrevPage") && paginaAtual > 0) {
    paginaAtual -= 1;
    carregarCatalogo();
    return;
  }

  if (alvo.closest("#btnNextPage") && paginaAtual < totalPaginas - 1) {
    paginaAtual += 1;
    carregarCatalogo();
    return;
  }

  if (alvo.closest("#navAddBtn, #catalogAdd")) {
    if (!apiDisponivel) {
      mostrarToast("Sem conexão no momento para cadastrar novos itens.", "error");
      return;
    }
    abrirFormularioItem();
    return;
  }

  if (alvo.closest("#emptyClearFilters")) {
    limparFiltros();
    return;
  }

  if (alvo.closest("#heroSearchButton")) {
    $("#catalogSearch").value = $("#heroSearch").value.trim();
    $("#statusFilter").value = "";
    $("#categoryFilter").value = "";
    $("#locationFilter").value = "";
    $("#dateStartFilter").value = "";
    $("#dateEndFilter").value = "";
    $("#sortFilter").value = "recentes";
    mostrarTela("catalogo");
    aplicarFiltros();
    return;
  }

  if (alvo.closest("#retryApi")) {
    carregarTudo();
    return;
  }

  if (alvo.closest("#mobileMenu")) {
    const aberto = $("#navMenu").classList.toggle("open");
    $("#mobileMenu").setAttribute("aria-expanded", String(aberto));
    return;
  }

  if (alvo.closest("#themeToggle")) {
    const escuro = document.body.classList.toggle("dark");
    localStorage.setItem(CHAVE_TEMA, escuro ? "dark" : "light");
    atualizarBotaoTema();
    return;
  }

  if (alvo.classList.contains("modal-backdrop")) {
    fecharModal(alvo.id);
  }
});

document.addEventListener("keydown", (evento) => {
  if (evento.key === "Escape") {
    fecharMenuMobile();
    $$(".modal-backdrop.open").forEach((modal) => fecharModal(modal.id));
  }
  if (evento.key === "/" && !["INPUT", "TEXTAREA", "SELECT"].includes(document.activeElement.tagName)) {
    evento.preventDefault();
    mostrarTela("catalogo");
    $("#catalogSearch").focus();
  }
});

// ============================================================
// 10. INICIALIZAÇÃO E TEMA
// ============================================================

function atualizarBotaoTema() {
  const escuro = document.body.classList.contains("dark");
  const botao = $("#themeToggle");
  botao.textContent = escuro ? "☼" : "☾";
  botao.setAttribute("aria-pressed", String(escuro));
  botao.setAttribute("aria-label", escuro ? "Ativar modo claro" : "Ativar modo escuro");
  botao.title = escuro ? "Ativar modo claro" : "Ativar modo escuro";
}

let parallaxAgendado = false;

function aplicarParallaxNaSecao(secao, deslocamento) {
  $$(".easter-egg", secao).forEach((imagem) => {
    const fatorY = Number(imagem.dataset.parallaxY || 0);
    const fatorX = Number(imagem.dataset.parallaxX || 0);
    const fatorRot = Number(imagem.dataset.parallaxRot || 0);

    const deslocamentoY = Math.max(-85, Math.min(85, deslocamento * fatorY));
    const deslocamentoX = Math.max(-28, Math.min(28, deslocamento * fatorX));
    const inclinacao = Math.max(-6, Math.min(6, deslocamento * fatorRot));

    imagem.style.setProperty("--egg-y", `${deslocamentoY.toFixed(1)}px`);
    imagem.style.setProperty("--egg-x", `${deslocamentoX.toFixed(1)}px`);
    imagem.style.setProperty("--egg-tilt", `${inclinacao.toFixed(2)}deg`);
  });
}

function atualizarMiniHeader() {
  const miniHeader = $("#miniHeader");
  if (!miniHeader) return;
  const visivel = window.scrollY > 110;
  miniHeader.classList.toggle("visible", visivel);
  miniHeader.setAttribute("aria-hidden", String(!visivel));
}

function atualizarParallaxEasterEggs() {
  parallaxAgendado = false;
  atualizarMiniHeader();
  if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) return;

  const visaoInicio = $("#view-inicio");
  if (!visaoInicio || !visaoInicio.classList.contains("active")) return;

  const faixaAzul = $(".cec-hero");
  if (faixaAzul) {
    aplicarParallaxNaSecao(faixaAzul, window.scrollY);
  }

  const faixaVermelha = $(".cec-actions-band");
  if (faixaVermelha) {
    const rect = faixaVermelha.getBoundingClientRect();
    const deslocamentoCentro = window.innerHeight / 2 - (rect.top + rect.height / 2);
    aplicarParallaxNaSecao(faixaVermelha, deslocamentoCentro);
  }
}

function agendarParallaxEasterEggs() {
  if (parallaxAgendado) return;
  parallaxAgendado = true;
  window.requestAnimationFrame(atualizarParallaxEasterEggs);
}

window.addEventListener("scroll", agendarParallaxEasterEggs, { passive: true });
window.addEventListener("resize", agendarParallaxEasterEggs);

if (localStorage.getItem(CHAVE_TEMA) === "dark") {
  document.body.classList.add("dark");
}

const hoje = dataHoje();
$("#itemDate").max = hoje;
$("#returnDate").max = hoje;
$("#returnDate").value = hoje;

atualizarBotaoTema();
atualizarParallaxEasterEggs();
carregarTudo();
