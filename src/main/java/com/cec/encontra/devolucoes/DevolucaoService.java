package com.cec.encontra.devolucoes;

import com.cec.encontra.infra.ConflitoException;
import com.cec.encontra.infra.RegistroNaoEncontradoException;
import com.cec.encontra.itens.Item;
import com.cec.encontra.itens.ItemRepositorio;
import com.cec.encontra.itens.StatusItem;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class DevolucaoService {
    @Autowired
    private ItemRepositorio itemRepositorio;

    @Autowired
    private DevolucaoRepositorio devolucaoRepositorio;

    @Transactional
    public DadosListagemDevolucao registrar(Long itemId, DadosCadastroDevolucao dados) {
        Item item = itemRepositorio.findById(itemId)
                .orElseThrow(() -> {
                    log.warn("Tentativa de registrar devolução para item inexistente: itemId={}", itemId);
                    return new RegistroNaoEncontradoException("Item não encontrado");
                });

        if (item.getStatus() == StatusItem.DEVOLVIDO || devolucaoRepositorio.existsByItemId(itemId)) {
            log.warn("Tentativa de devolver item já devolvido: itemId={}", itemId);
            throw new ConflitoException("Este item já foi devolvido");
        }
        if (dados.dataDevolucao().isBefore(item.getDataEncontrado())) {
            log.warn("Data de devolução anterior à data em que o item foi encontrado: itemId={}, dataDevolucao={}, dataEncontrado={}",
                    itemId, dados.dataDevolucao(), item.getDataEncontrado());
            throw new IllegalArgumentException("Data da devolução não pode ser anterior à data em que o item foi encontrado");
        }

        Devolucao devolucao = devolucaoRepositorio.save(new Devolucao(dados, item));
        item.setStatus(StatusItem.DEVOLVIDO);
        log.info("Devolução registrada: devolucaoId={}, itemId={}, recebedor={}",
                devolucao.getId(), itemId, devolucao.getNomeRecebedor());
        return new DadosListagemDevolucao(devolucao);
    }

    public List<DadosRelatorioDevolucao> listar(String texto, LocalDate dataInicial, LocalDate dataFinal) {
        if (dataInicial != null && dataFinal != null && dataInicial.isAfter(dataFinal)) {
            log.warn("Período inválido ao listar devoluções: dataInicial={}, dataFinal={}", dataInicial, dataFinal);
            throw new IllegalArgumentException("Data inicial não pode ser depois da data final");
        }
        String textoFiltro = (texto == null || texto.isBlank()) ? null : texto.trim();
        return devolucaoRepositorio.filtrar(textoFiltro, dataInicial, dataFinal).stream()
                .map(DadosRelatorioDevolucao::new)
                .toList();
    }
}
