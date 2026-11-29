package com.cec.encontra.controllers;

import com.cec.encontra.itens.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;

@RestController
@RequestMapping("/itens")
@Tag(name = "Itens", description = "Consulta, cadastro, atualização e exclusão de itens encontrados.")
public class ItemController {
    @Autowired
    private ItemService itemService;

    @PostMapping
    @Operation(summary = "Cadastra item", description = "O item nasce com a situação ENCONTRADO.")
    @ApiResponse(responseCode = "201", description = "Item cadastrado", content = @Content(schema = @Schema(implementation = DadosListagemItem.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Categoria ou local não encontrado")
    @ApiResponse(responseCode = "409", description = "Item já cadastrado com mesmo nome, data e local")
    public ResponseEntity<DadosListagemItem> cadastrar(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(examples = @ExampleObject(
                            value = "{\"nome\":\"Casaco azul\",\"descricao\":\"Moletom azul marinho, tamanho M\",\"dataEncontrado\":\"2026-10-20\",\"imagemUrl\":\"https://exemplo.com/casaco.jpg\",\"categoriaId\":1,\"localId\":1}"
                    ))
            )
            @RequestBody @Valid DadosCadastroItem dados
    ) {
        var item = itemService.cadastrar(dados);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(item.id()).toUri();
        return ResponseEntity.created(uri).body(item);
    }

    @GetMapping
    @Operation(summary = "Lista itens", description = "Todos os filtros são opcionais e combináveis: texto (nome ou descrição), status, categoriaId, localId, dataInicial e dataFinal (formato AAAA-MM-DD). Paginação padrão: 6 itens por página.")
    @ApiResponse(responseCode = "200", description = "Página de itens encontrados")
    @ApiResponse(responseCode = "400", description = "Parâmetros de filtro inválidos")
    public ResponseEntity<Page<DadosListagemItem>> listar(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) StatusItem status,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long localId,
            @RequestParam(required = false) LocalDate dataInicial,
            @RequestParam(required = false) LocalDate dataFinal,
            @PageableDefault(size = 6, sort = "createdAt", direction = Sort.Direction.DESC) Pageable paginacao
    ) {
        return ResponseEntity.ok(itemService.listar(texto, status, categoriaId, localId, dataInicial, dataFinal, paginacao));
    }

    @GetMapping("/resumo")
    @Operation(summary = "Resumo geral", description = "Retorna totais de itens por situação, categorias e locais ativos, além dos 3 objetos mais recentes.")
    @ApiResponse(responseCode = "200", description = "Resumo geral retornado com sucesso", content = @Content(schema = @Schema(implementation = DadosResumoItens.class)))
    public ResponseEntity<DadosResumoItens> resumir() {
        return ResponseEntity.ok(itemService.resumir());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalha item", description = "Inclui os dados da devolução quando o item já foi devolvido.")
    @ApiResponse(responseCode = "200", description = "Item encontrado", content = @Content(schema = @Schema(implementation = DadosDetalhamentoItem.class)))
    @ApiResponse(responseCode = "404", description = "Item não encontrado")
    public ResponseEntity<DadosDetalhamentoItem> detalhar(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.detalhar(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza item", description = "Atualiza apenas os campos enviados. O status não pode ser alterado por aqui.")
    @ApiResponse(responseCode = "200", description = "Item atualizado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Item, categoria ou local não encontrado")
    @ApiResponse(responseCode = "409", description = "Item já devolvido não pode ser alterado")
    public ResponseEntity<DadosListagemItem> alterar(
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(examples = @ExampleObject(
                            value = "{\"descricao\":\"Descrição atualizada.\",\"localId\":2}"
                    ))
            )
            @RequestBody @Valid DadosAlteracaoItem dados
    ) {
        return ResponseEntity.ok(itemService.alterar(id, dados));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui item", description = "Só permite excluir item com situação ENCONTRADO, preservando o histórico das devoluções.")
    @ApiResponse(responseCode = "204", description = "Item excluído")
    @ApiResponse(responseCode = "404", description = "Item não encontrado")
    @ApiResponse(responseCode = "409", description = "Item devolvido possui histórico")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        itemService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
