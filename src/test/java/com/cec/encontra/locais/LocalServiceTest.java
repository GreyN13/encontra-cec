package com.cec.encontra.locais;

import com.cec.encontra.infra.ConflitoException;
import com.cec.encontra.infra.RegistroNaoEncontradoException;
import com.cec.encontra.itens.ItemRepositorio;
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
class LocalServiceTest {

    @Mock
    private LocalRepositorio localRepositorio;

    @Mock
    private ItemRepositorio itemRepositorio;

    @InjectMocks
    private LocalService localService;

    @Test
    void deveCadastrarLocal() {
        var dados = new DadosCadastroLocal("Biblioteca", "Bloco B", "Sala de estudos");
        var salvo = new Local(dados);
        salvo.setId(1L);

        when(localRepositorio.existsByNomeIgnoreCaseAndBlocoIgnoreCase("Biblioteca", "Bloco B")).thenReturn(false);
        when(localRepositorio.save(any(Local.class))).thenReturn(salvo);

        var resultado = localService.cadastrar(dados);

        assertEquals("Biblioteca", resultado.nome());
        assertEquals("Bloco B", resultado.bloco());
        assertTrue(resultado.ativo());
    }

    @Test
    void naoDeveCadastrarLocalDuplicadoNoMesmoBloco() {
        var dados = new DadosCadastroLocal("Biblioteca", "Bloco B", "Sala de estudos");

        when(localRepositorio.existsByNomeIgnoreCaseAndBlocoIgnoreCase("Biblioteca", "Bloco B")).thenReturn(true);

        assertThrows(ConflitoException.class, () -> localService.cadastrar(dados));
        verify(localRepositorio, never()).save(any());
    }

    @Test
    void deveLancarErroAoExcluirLocalInexistente() {
        when(localRepositorio.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RegistroNaoEncontradoException.class, () -> localService.excluir(99L));
    }
}
