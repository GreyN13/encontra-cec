package com.cec.encontra.categorias;

import com.cec.encontra.infra.ConflitoException;
import com.cec.encontra.infra.RegistroNaoEncontradoException;
import com.cec.encontra.itens.ItemRepositorio;
import com.cec.encontra.itens.StatusItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepositorio categoriaRepositorio;

    @Mock
    private ItemRepositorio itemRepositorio;

    @InjectMocks
    private CategoriaService categoriaService;

    @Test
    void deveCadastrarCategoria() {
        var dados = new DadosCadastroCategoria("Eletrônicos", "Celulares e fones");
        var salva = new Categoria(dados);
        salva.setId(1L);

        when(categoriaRepositorio.existsByNomeIgnoreCase("Eletrônicos")).thenReturn(false);
        when(categoriaRepositorio.save(any(Categoria.class))).thenReturn(salva);

        var resultado = categoriaService.cadastrar(dados);

        assertEquals(1L, resultado.id());
        assertEquals("Eletrônicos", resultado.nome());
        assertTrue(resultado.ativo());
    }

    @Test
    void naoDeveCadastrarCategoriaDuplicada() {
        var dados = new DadosCadastroCategoria("Eletrônicos", "Celulares e fones");

        when(categoriaRepositorio.existsByNomeIgnoreCase("Eletrônicos")).thenReturn(true);

        assertThrows(ConflitoException.class, () -> categoriaService.cadastrar(dados));
        verify(categoriaRepositorio, never()).save(any());
    }

    @Test
    void deveLancarErroAoAlterarCategoriaInexistente() {
        var dados = new DadosAlteracaoCategoria("Nova", null, null);

        when(categoriaRepositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RegistroNaoEncontradoException.class, () -> categoriaService.alterar(99L, dados));
    }

    @Test
    void naoDeveExcluirCategoriaComItensVinculados() {
        var categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNome("Materiais");

        when(categoriaRepositorio.findById(1L)).thenReturn(Optional.of(categoria));
        when(itemRepositorio.existsByCategoriaId(1L)).thenReturn(true);
        when(itemRepositorio.existsByCategoriaIdAndStatus(1L, StatusItem.DEVOLVIDO)).thenReturn(false);

        assertThrows(ConflitoException.class, () -> categoriaService.excluir(1L));
        verify(categoriaRepositorio, never()).delete(any());
    }
}
