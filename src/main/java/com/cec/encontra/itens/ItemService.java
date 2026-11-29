package com.cec.encontra.itens;

import com.cec.encontra.categorias.Categoria;
import com.cec.encontra.categorias.CategoriaRepositorio;
import com.cec.encontra.devolucoes.DevolucaoRepositorio;
import com.cec.encontra.infra.ConflitoException;
import com.cec.encontra.infra.RegistroNaoEncontradoException;
import com.cec.encontra.locais.Local;
import com.cec.encontra.locais.LocalRepositorio;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class ItemService {
    @Autowired
    private ItemRepositorio itemRepositorio;

    @Autowired
    private CategoriaRepositorio categoriaRepositorio;

    @Autowired
    private LocalRepositorio localRepositorio;

    @Autowired
    private DevolucaoRepositorio devolucaoRepositorio;

    @Transactional
    public DadosListagemItem cadastrar(DadosCadastroItem dados) {
        Categoria categoria = buscarCategoriaAtiva(dados.categoriaId());
        Local local = buscarLocalAtivo(dados.localId());
        if (itemRepositorio.existsByNomeIgnoreCaseAndDataEncontradoAndLocalId(
                dados.nome().trim(), dados.dataEncontrado(), local.getId())) {
            log.warn("Tentativa de cadastrar item duplicado: nome={}, data={}, localId={}",
                    dados.nome().trim(), dados.dataEncontrado(), local.getId());
            throw new ConflitoException("Já existe um item cadastrado com este mesmo nome, data e local");
        }
        Item item = itemRepositorio.save(new Item(dados, categoria, local));
        log.info("Item cadastrado com sucesso: id={}, nome={}, categoriaId={}, localId={}",
                item.getId(), item.getNome(), categoria.getId(), local.getId());
        return new DadosListagemItem(item);
    }

    public Page<DadosListagemItem> listar(String texto, StatusItem status, Long categoriaId, Long localId,
                                          LocalDate dataInicial, LocalDate dataFinal, Pageable paginacao) {
        if (dataInicial != null && dataFinal != null && dataInicial.isAfter(dataFinal)) {
            throw new IllegalArgumentException("Data inicial não pode ser depois da data final");
        }
        String textoFiltro = (texto == null || texto.isBlank()) ? null : texto.trim();
        return itemRepositorio.filtrar(textoFiltro, status, categoriaId, localId, dataInicial, dataFinal, paginacao)
                .map(DadosListagemItem::new);
    }

    public DadosResumoItens resumir() {
        long totalItens = itemRepositorio.count();
        long itensEncontrados = itemRepositorio.countByStatus(StatusItem.ENCONTRADO);
        long itensDevolvidos = itemRepositorio.countByStatus(StatusItem.DEVOLVIDO);
        long totalCategorias = categoriaRepositorio.countByAtivoTrue();
        long totalLocais = localRepositorio.countByAtivoTrue();
        List<DadosListagemItem> recentes = itemRepositorio.findTop3ByOrderByDataEncontradoDescIdDesc()
                .stream()
                .map(DadosListagemItem::new)
                .toList();

        return new DadosResumoItens(
                totalItens,
                itensEncontrados,
                itensDevolvidos,
                totalCategorias,
                totalLocais,
                recentes
        );
    }

    public DadosDetalhamentoItem detalhar(Long id) {
        Item item = buscarItem(id);
        var devolucao = devolucaoRepositorio.findFirstByItemId(id).orElse(null);
        return new DadosDetalhamentoItem(item, devolucao);
    }

    @Transactional
    public DadosListagemItem alterar(Long id, DadosAlteracaoItem dados) {
        Item item = buscarItem(id);

        if (item.getStatus() == StatusItem.DEVOLVIDO || devolucaoRepositorio.existsByItemId(id)) {
            log.warn("Tentativa de alterar item já devolvido: id={}", id);
            throw new ConflitoException("Item já devolvido não pode ser alterado");
        }

        Categoria novaCategoria = dados.categoriaId() != null
                ? buscarCategoriaAtiva(dados.categoriaId())
                : item.getCategoria();
        Local novoLocal = dados.localId() != null
                ? buscarLocalAtivo(dados.localId())
                : item.getLocal();

        String nomeFinal = dados.nome() != null ? dados.nome().trim() : item.getNome();
        LocalDate dataFinal = dados.dataEncontrado() != null ? dados.dataEncontrado() : item.getDataEncontrado();

        if (itemRepositorio.existsByNomeIgnoreCaseAndDataEncontradoAndLocalIdAndIdNot(
                nomeFinal, dataFinal, novoLocal.getId(), id)) {
            log.warn("Conflito ao atualizar item id={}: nome={}, data={}, localId={}",
                    id, nomeFinal, dataFinal, novoLocal.getId());
            throw new ConflitoException("Já existe outro item cadastrado com este mesmo nome, data e local");
        }

        item.atualizaInformacoes(dados);
        item.setCategoria(novaCategoria);
        item.setLocal(novoLocal);
        log.info("Item atualizado: id={}, nome={}", item.getId(), item.getNome());
        return new DadosListagemItem(item);
    }

    @Transactional
    public void excluir(Long id) {
        Item item = buscarItem(id);

        if (item.getStatus() == StatusItem.DEVOLVIDO || devolucaoRepositorio.existsByItemId(id)) {
            log.warn("Tentativa de excluir item já devolvido: id={}", id);
            throw new ConflitoException("Não é possível excluir item que já foi devolvido");
        }

        itemRepositorio.delete(item);
        log.info("Item excluído: id={}, nome={}", item.getId(), item.getNome());
    }

    private Item buscarItem(Long id) {
        return itemRepositorio.findById(id)
                .orElseThrow(() -> {
                    log.warn("Item não encontrado: id={}", id);
                    return new RegistroNaoEncontradoException("Item não encontrado");
                });
    }

    private Categoria buscarCategoriaAtiva(Long id) {
        Categoria categoria = categoriaRepositorio.findById(id)
                .orElseThrow(() -> {
                    log.warn("Categoria não encontrada ao vincular item: categoriaId={}", id);
                    return new RegistroNaoEncontradoException("Categoria não encontrada");
                });
        if (!Boolean.TRUE.equals(categoria.getAtivo())) {
            log.warn("Tentativa de vincular item a categoria inativa: categoriaId={}", id);
            throw new ConflitoException("Não é possível vincular item a uma categoria inativa");
        }
        return categoria;
    }

    private Local buscarLocalAtivo(Long id) {
        Local local = localRepositorio.findById(id)
                .orElseThrow(() -> {
                    log.warn("Local não encontrado ao vincular item: localId={}", id);
                    return new RegistroNaoEncontradoException("Local não encontrado");
                });
        if (!Boolean.TRUE.equals(local.getAtivo())) {
            log.warn("Tentativa de vincular item a local inativo: localId={}", id);
            throw new ConflitoException("Não é possível vincular item a um local inativo");
        }
        return local;
    }
}
