package com.cec.encontra.controllers;

import com.cec.encontra.devolucoes.DadosCadastroDevolucao;
import com.cec.encontra.devolucoes.DadosListagemDevolucao;
import com.cec.encontra.devolucoes.DadosRelatorioDevolucao;
import com.cec.encontra.devolucoes.DevolucaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@Tag(name = "Devoluções", description = "Registro e consulta do histórico de devoluções de itens.")
public class DevolucaoController {
    @Autowired
    private DevolucaoService devolucaoService;

    @PostMapping("/itens/{itemId}/devolucoes")
    @Operation(summary = "Registra devolução", description = "Cria o histórico da devolução e altera o item para DEVOLVIDO na mesma transação.")
    @ApiResponse(responseCode = "201", description = "Devolução registrada", content = @Content(schema = @Schema(implementation = DadosListagemDevolucao.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Item não encontrado")
    @ApiResponse(responseCode = "409", description = "Item já foi devolvido")
    public ResponseEntity<DadosListagemDevolucao> registrar(
            @PathVariable Long itemId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(examples = @ExampleObject(
                            value = "{\"nomeRecebedor\":\"Ana Souza\",\"turmaOuSetor\":\"9º A\",\"dataDevolucao\":\"2026-10-26\",\"observacao\":\"Comprovou com o nome gravado\"}"
                    ))
            )
            @RequestBody @Valid DadosCadastroDevolucao dados
    ) {
        var devolucao = devolucaoService.registrar(itemId, dados);
        URI uri = ServletUriComponentsBuilder.fromCurrentContextPath().path("/itens/{id}").buildAndExpand(itemId).toUri();
        return ResponseEntity.created(uri).body(devolucao);
    }

    @GetMapping("/devolucoes")
    @Operation(summary = "Lista histórico de devoluções", description = "Permite filtrar opcionalmente por texto (item, recebedor ou turma/setor) e período (dataInicial e dataFinal).")
    @ApiResponse(responseCode = "200", description = "Lista de devoluções registradas")
    @ApiResponse(responseCode = "400", description = "Período de datas inválido")
    public ResponseEntity<List<DadosRelatorioDevolucao>> listar(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) LocalDate dataInicial,
            @RequestParam(required = false) LocalDate dataFinal
    ) {
        return ResponseEntity.ok(devolucaoService.listar(texto, dataInicial, dataFinal));
    }
}
