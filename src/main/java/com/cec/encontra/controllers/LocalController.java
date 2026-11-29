package com.cec.encontra.controllers;

import com.cec.encontra.locais.*;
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
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/locais")
@Tag(name = "Locais", description = "Consulta e manutenção dos locais onde os itens são encontrados.")
public class LocalController {
    @Autowired
    private LocalService localService;

    @PostMapping
    @Operation(summary = "Cadastra local")
    @ApiResponse(responseCode = "201", description = "Local cadastrado", content = @Content(schema = @Schema(implementation = DadosListagemLocal.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "409", description = "Local já cadastrado neste bloco")
    public ResponseEntity<DadosListagemLocal> cadastrar(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(examples = @ExampleObject(
                            value = "{\"nome\":\"Biblioteca\",\"bloco\":\"Bloco B\",\"descricao\":\"Biblioteca e sala de estudos\"}"
                    ))
            )
            @RequestBody @Valid DadosCadastroLocal dados
    ) {
        var local = localService.cadastrar(dados);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(local.id()).toUri();
        return ResponseEntity.created(uri).body(local);
    }

    @GetMapping
    @Operation(summary = "Lista locais ativos", description = "Permite filtrar opcionalmente por nome e/ou bloco.")
    @ApiResponse(responseCode = "200", description = "Lista de locais ativos")
    public ResponseEntity<List<DadosListagemLocal>> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String bloco
    ) {
        return ResponseEntity.ok(localService.listarAtivos(nome, bloco));
    }

    @GetMapping("/paginado")
    @Operation(summary = "Lista locais ativos com paginação", description = "Suporta filtros opcionais por nome e bloco além de paginação.")
    @ApiResponse(responseCode = "200", description = "Página de locais ativos")
    public ResponseEntity<Page<DadosListagemLocal>> listarPaginado(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String bloco,
            @PageableDefault(size = 10, sort = "nome") Pageable paginacao
    ) {
        return ResponseEntity.ok(localService.listarAtivosPaginado(nome, bloco, paginacao));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza local", description = "Atualiza apenas os campos enviados. Use ativo=false para desativar.")
    @ApiResponse(responseCode = "200", description = "Local atualizado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Local não encontrado")
    @ApiResponse(responseCode = "409", description = "Local já cadastrado neste bloco")
    public ResponseEntity<DadosListagemLocal> alterar(
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(examples = @ExampleObject(
                            value = "{\"bloco\":\"Bloco C\",\"ativo\":true}"
                    ))
            )
            @RequestBody @Valid DadosAlteracaoLocal dados
    ) {
        return ResponseEntity.ok(localService.alterar(id, dados));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui local", description = "Só permite excluir local sem itens vinculados.")
    @ApiResponse(responseCode = "204", description = "Local excluído")
    @ApiResponse(responseCode = "404", description = "Local não encontrado")
    @ApiResponse(responseCode = "409", description = "Local possui itens")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        localService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
