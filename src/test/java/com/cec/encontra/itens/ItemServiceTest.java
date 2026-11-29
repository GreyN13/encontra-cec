package com.cec.encontra.itens;

import com.cec.encontra.categorias.Categoria;
import com.cec.encontra.categorias.CategoriaRepositorio;
import com.cec.encontra.devolucoes.DevolucaoRepositorio;
import com.cec.encontra.infra.ConflitoException;
import com.cec.encontra.infra.RegistroNaoEncontradoException;
import com.cec.encontra.locais.Local;
import com.cec.encontra.locais.LocalRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepositorio itemRepositorio;

    @Mock
    private CategoriaRepositorio categoriaRepositorio;

    @Mock
    private LocalRepositorio localRepositorio;

    @Mock
    private DevolucaoRepositorio devolucaoRepositorio;

    @InjectMocks
    private ItemService itemService;

    @Test
    void deveCadastrarItemComoEncontrado() {
        var categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNome("Vestuário");
        categoria.setAtivo(true);

        var local = new Local();
        local.setId(1L);
        local.setNome("Pátio");
        local.setBloco("Bloco A");
        local.setAtivo(true);

        var data = LocalDate.of(2026, 10, 20);
        var dados = new DadosCadastroItem("Casaco azul", "Moletom M", data, null, 1L, 1L);
        var salvo = new Item(dados, categoria, local);
        salvo.setId(10L);

        when(categoriaRepositorio.findById(1L)).thenReturn(Optional.of(categoria));
        when(localRepositorio.findById(1L)).thenReturn(Optional.of(local));
        when(itemRepositorio.existsByNomeIgnoreCaseAndDataEncontradoAndLocalId("Casaco azul", data, 1L))
                .thenReturn(false);
        when(itemRepositorio.save(any(Item.class))).thenReturn(salvo);

        var resultado = itemService.cadastrar(dados);

        assertEquals(StatusItem.ENCONTRADO, resultado.status());
        assertEquals("Casaco azul", resultado.nome());
    }

    @Test
    void naoDeveCadastrarItemComCategoriaInativa() {
        var categoria = new Categoria();
        categoria.setId(1L);
        categoria.setAtivo(false);

        var dados = new DadosCadastroItem("Casaco azul", "Moletom M", LocalDate.of(2026, 10, 20), null, 1L, 1L);

        when(categoriaRepositorio.findById(1L)).thenReturn(Optional.of(categoria));

        assertThrows(ConflitoException.class, () -> itemService.cadastrar(dados));
    }

    @Test
    void deveLancarErroAoDetalharItemInexistente() {
        when(itemRepositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RegistroNaoEncontradoException.class, () -> itemService.detalhar(99L));
    }

    @Test
    void naoDeveExcluirItemDevolvido() {
        var item = new Item();
        item.setId(5L);
        item.setStatus(StatusItem.DEVOLVIDO);

        when(itemRepositorio.findById(5L)).thenReturn(Optional.of(item));

        assertThrows(ConflitoException.class, () -> itemService.excluir(5L));
        verify(itemRepositorio, never()).delete(any());
    }
}
