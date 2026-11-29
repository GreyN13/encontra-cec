package com.cec.encontra.locais;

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
public class LocalService {
    @Autowired
    private LocalRepositorio localRepositorio;

    @Autowired
    private ItemRepositorio itemRepositorio;

    @Transactional
    public DadosListagemLocal cadastrar(DadosCadastroLocal dados) {
        String nomeLimpo = dados.nome().trim();
        String blocoLimpo = dados.bloco().trim();
        if (localRepositorio.existsByNomeIgnoreCaseAndBlocoIgnoreCase(nomeLimpo, blocoLimpo)) {
            log.warn("Tentativa de cadastrar local duplicado: nome={}, bloco={}", nomeLimpo, blocoLimpo);
            throw new ConflitoException("Já existe um local cadastrado com este nome neste bloco");
        }
        Local local = localRepositorio.save(new Local(dados));
        log.info("Local cadastrado com sucesso: id={}, nome={}, bloco={}", local.getId(), local.getNome(), local.getBloco());
        return new DadosListagemLocal(local);
    }

    public List<DadosListagemLocal> listarAtivos(String nome, String bloco) {
        String nomeFiltro = (nome == null || nome.isBlank()) ? null : nome.trim();
        String blocoFiltro = (bloco == null || bloco.isBlank()) ? null : bloco.trim();
        return localRepositorio.filtrarAtivos(nomeFiltro, blocoFiltro).stream()
                .map(DadosListagemLocal::new)
                .toList();
    }

    public Page<DadosListagemLocal> listarAtivosPaginado(String nome, String bloco, Pageable pageable) {
        String nomeFiltro = (nome == null || nome.isBlank()) ? null : nome.trim();
        String blocoFiltro = (bloco == null || bloco.isBlank()) ? null : bloco.trim();
        return localRepositorio.filtrarAtivos(nomeFiltro, blocoFiltro, pageable)
                .map(DadosListagemLocal::new);
    }

    @Transactional
    public DadosListagemLocal alterar(Long id, DadosAlteracaoLocal dados) {
        Local local = buscar(id);
        String nomeFinal = dados.nome() != null ? dados.nome().trim() : local.getNome();
        String blocoFinal = dados.bloco() != null ? dados.bloco().trim() : local.getBloco();
        if (localRepositorio.existsByNomeIgnoreCaseAndBlocoIgnoreCaseAndIdNot(nomeFinal, blocoFinal, id)) {
            log.warn("Conflito ao atualizar local id={}: nome={}, bloco={}", id, nomeFinal, blocoFinal);
            throw new ConflitoException("Já existe um local cadastrado com este nome neste bloco");
        }
        if (Boolean.FALSE.equals(dados.ativo())
                && itemRepositorio.existsByLocalIdAndStatus(id, StatusItem.ENCONTRADO)) {
            log.warn("Tentativa de desativar local com itens pendentes: id={}", id);
            throw new ConflitoException("Não é possível desativar local que possui itens aguardando retirada");
        }
        local.atualizaInformacoes(dados);
        log.info("Local atualizado: id={}, nome={}, bloco={}, ativo={}", local.getId(), local.getNome(), local.getBloco(), local.getAtivo());
        return new DadosListagemLocal(local);
    }

    @Transactional
    public void excluir(Long id) {
        Local local = buscar(id);

        if (itemRepositorio.existsByLocalId(id)) {
            if (itemRepositorio.existsByLocalIdAndStatus(id, StatusItem.DEVOLVIDO)) {
                log.warn("Tentativa de excluir local com histórico de devoluções: id={}", id);
                throw new ConflitoException("Não é possível excluir este local enquanto existirem itens devolvidos vinculados ao histórico");
            }
            log.warn("Tentativa de excluir local com itens vinculados: id={}", id);
            throw new ConflitoException("Não é possível excluir este local enquanto existirem itens vinculados a ele");
        }

        localRepositorio.delete(local);
        log.info("Local excluído: id={}, nome={}, bloco={}", local.getId(), local.getNome(), local.getBloco());
    }

    private Local buscar(Long id) {
        return localRepositorio.findById(id)
                .orElseThrow(() -> {
                    log.warn("Local não encontrado: id={}", id);
                    return new RegistroNaoEncontradoException("Local não encontrado");
                });
    }
}
