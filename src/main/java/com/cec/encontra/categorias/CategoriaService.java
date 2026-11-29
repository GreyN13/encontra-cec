package com.cec.encontra.categorias;

import com.cec.encontra.infra.ConflitoException;
import com.cec.encontra.infra.RegistroNaoEncontradoException;
import com.cec.encontra.itens.ItemRepositorio;
import com.cec.encontra.itens.StatusItem;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CategoriaService {
    @Autowired
    private CategoriaRepositorio categoriaRepositorio;

    @Autowired
    private ItemRepositorio itemRepositorio;

    @Transactional
    public DadosListagemCategoria cadastrar(DadosCadastroCategoria dados) {
        String nomeLimpo = dados.nome().trim();
        if (categoriaRepositorio.existsByNomeIgnoreCase(nomeLimpo)) {
            log.warn("Tentativa de cadastrar categoria duplicada: nome={}", nomeLimpo);
            throw new ConflitoException("Já existe uma categoria cadastrada com este nome");
        }
        Categoria categoria = categoriaRepositorio.save(new Categoria(dados));
        log.info("Categoria cadastrada com sucesso: id={}, nome={}", categoria.getId(), categoria.getNome());
        return new DadosListagemCategoria(categoria);
    }

    public List<DadosListagemCategoria> listarAtivas(String nome) {
        List<Categoria> categorias = (nome == null || nome.isBlank())
                ? categoriaRepositorio.findByAtivoTrue()
                : categoriaRepositorio.findByAtivoTrueAndNomeContainingIgnoreCase(nome.trim());
        return categorias.stream().map(DadosListagemCategoria::new).toList();
    }

    public Page<DadosListagemCategoria> listarAtivasPaginado(String nome, Pageable pageable) {
        Page<Categoria> pagina = (nome == null || nome.isBlank())
                ? categoriaRepositorio.findByAtivoTrue(pageable)
                : categoriaRepositorio.findByAtivoTrueAndNomeContainingIgnoreCase(nome.trim(), pageable);
        return pagina.map(DadosListagemCategoria::new);
    }

    @Transactional
    public DadosListagemCategoria alterar(Long id, DadosAlteracaoCategoria dados) {
        Categoria categoria = buscar(id);
        if (dados.nome() != null && categoriaRepositorio.existsByNomeIgnoreCaseAndIdNot(dados.nome().trim(), id)) {
            log.warn("Conflito ao atualizar categoria id={}: nome duplicado={}", id, dados.nome().trim());
            throw new ConflitoException("Já existe uma categoria cadastrada com este nome");
        }
        if (Boolean.FALSE.equals(dados.ativo())
                && itemRepositorio.existsByCategoriaIdAndStatus(id, StatusItem.ENCONTRADO)) {
            log.warn("Tentativa de desativar categoria com itens pendentes: id={}", id);
            throw new ConflitoException("Não é possível desativar categoria que possui itens aguardando retirada");
        }
        categoria.atualizaInformacoes(dados);
        log.info("Categoria atualizada: id={}, nome={}, ativo={}", categoria.getId(), categoria.getNome(), categoria.getAtivo());
        return new DadosListagemCategoria(categoria);
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscar(id);

        if (itemRepositorio.existsByCategoriaId(id)) {
            if (itemRepositorio.existsByCategoriaIdAndStatus(id, StatusItem.DEVOLVIDO)) {
                log.warn("Tentativa de excluir categoria com histórico de devoluções: id={}", id);
                throw new ConflitoException("Não é possível excluir categoria enquanto existirem itens devolvidos vinculados ao histórico");
            }
            log.warn("Tentativa de excluir categoria com itens vinculados: id={}", id);
            throw new ConflitoException("Não é possível excluir categoria enquanto existirem itens vinculados a ela");
        }

        categoriaRepositorio.delete(categoria);
        log.info("Categoria excluída: id={}, nome={}", categoria.getId(), categoria.getNome());
    }

    private Categoria buscar(Long id) {
        return categoriaRepositorio.findById(id)
                .orElseThrow(() -> {
                    log.warn("Categoria não encontrada: id={}", id);
                    return new RegistroNaoEncontradoException("Categoria não encontrada");
                });
    }
}
