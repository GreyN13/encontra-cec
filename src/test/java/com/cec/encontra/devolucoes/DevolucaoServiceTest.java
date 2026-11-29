package com.cec.encontra.devolucoes;

import com.cec.encontra.infra.ConflitoException;
import com.cec.encontra.infra.RegistroNaoEncontradoException;
import com.cec.encontra.itens.Item;
import com.cec.encontra.itens.ItemRepositorio;
import com.cec.encontra.itens.StatusItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DevolucaoServiceTest {

    @Mock
    private ItemRepositorio itemRepositorio;

    @Mock
    private DevolucaoRepositorio devolucaoRepositorio;

    @InjectMocks
    private DevolucaoService devolucaoService;

    @Test
    void deveRegistrarDevolucaoEAtualizarStatus() {
        var item = new Item();
        item.setId(1L);
        item.setStatus(StatusItem.ENCONTRADO);
        item.setDataEncontrado(LocalDate.of(2026, 10, 10));

        var dados = new DadosCadastroDevolucao("Ana Souza", "9º A", LocalDate.of(2026, 10, 12), "RG conferido");
        var salva = new Devolucao(dados, item);
        salva.setId(7L);

        when(itemRepositorio.findById(1L)).thenReturn(Optional.of(item));
        when(devolucaoRepositorio.existsByItemId(1L)).thenReturn(false);
        when(devolucaoRepositorio.save(any(Devolucao.class))).thenReturn(salva);

        var resultado = devolucaoService.registrar(1L, dados);

        assertEquals(StatusItem.DEVOLVIDO, item.getStatus());
        assertEquals("Ana Souza", resultado.nomeRecebedor());
    }

    @Test
    void naoDeveRegistrarDevolucaoDeItemJaDevolvido() {
        var item = new Item();
        item.setId(1L);
        item.setStatus(StatusItem.DEVOLVIDO);

        var dados = new DadosCadastroDevolucao("Ana Souza", "9º A", LocalDate.of(2026, 10, 12), null);

        when(itemRepositorio.findById(1L)).thenReturn(Optional.of(item));

        assertThrows(ConflitoException.class, () -> devolucaoService.registrar(1L, dados));
    }

    @Test
    void naoDeveRegistrarDevolucaoComDataAnterior() {
        var item = new Item();
        item.setId(1L);
        item.setStatus(StatusItem.ENCONTRADO);
        item.setDataEncontrado(LocalDate.of(2026, 10, 20));

        var dados = new DadosCadastroDevolucao("Ana Souza", "9º A", LocalDate.of(2026, 10, 15), null);

        when(itemRepositorio.findById(1L)).thenReturn(Optional.of(item));
        when(devolucaoRepositorio.existsByItemId(1L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> devolucaoService.registrar(1L, dados));
    }

    @Test
    void deveLancarErroQuandoItemNaoExiste() {
        var dados = new DadosCadastroDevolucao("Ana Souza", "9º A", LocalDate.of(2026, 10, 12), null);

        when(itemRepositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RegistroNaoEncontradoException.class, () -> devolucaoService.registrar(99L, dados));
    }

    @Test
    void deveListarHistoricoDeDevolucoes() {
        var item = new Item();
        item.setId(1L);
        item.setNome("Garrafa azul");

        var dev = new Devolucao();
        dev.setId(7L);
        dev.setItem(item);
        dev.setNomeRecebedor("Ana Souza");
        dev.setTurmaOuSetor("9º A");
        dev.setDataDevolucao(LocalDate.of(2026, 10, 12));

        when(devolucaoRepositorio.filtrar("Ana", null, null)).thenReturn(List.of(dev));

        var resultado = devolucaoService.listar(" Ana ", null, null);

        assertEquals(1, resultado.size());
        assertEquals("Garrafa azul", resultado.get(0).itemNome());
        assertEquals("Ana Souza", resultado.get(0).nomeRecebedor());
    }

    @Test
    void naoDeveListarQuandoDataInicialMaiorQueFinal() {
        assertThrows(
                IllegalArgumentException.class,
                () -> devolucaoService.listar(null, LocalDate.of(2026, 10, 20), LocalDate.of(2026, 10, 10))
        );
    }
}
