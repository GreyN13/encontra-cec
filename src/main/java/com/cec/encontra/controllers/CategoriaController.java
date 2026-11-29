package com.cec.encontra.controllers;

import com.cec.encontra.categorias.*;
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
@RequestMapping("/categorias")
@Tag(name = "Categorias", description = "Consulta e manutenção das categorias dos itens.")
public class CategoriaController {
    @Autowired
    private CategoriaService categoriaService;

    @PostMapping
    @Operation(summary = "Cadastra categoria")
    @ApiResponse(responseCode = "201", description = "Categoria cadastrada", content = @Content(schema = @Schema(implementation = DadosListagemCategoria.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "409", description = "Categoria já cadastrada")
    public ResponseEntity<DadosListagemCategoria> cadastrar(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(examples = @ExampleObject(
                            value = "{\"nome\":\"Eletrônicos\",\"descricao\":\"Celulares, fones e carregadores\"}"
                    ))
            )
            @RequestBody @Valid DadosCadastroCategoria dados
    ) {
        var categoria = categoriaService.cadastrar(dados);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(categoria.id()).toUri();
        return ResponseEntity.created(uri).body(categoria);
    }

    @GetMapping
    @Operation(summary = "Lista categorias ativas", description = "Permite filtrar opcionalmente pelo nome da categoria.")
    @ApiResponse(responseCode = "200", description = "Lista de categorias ativas")
    public ResponseEntity<List<DadosListagemCategoria>> listar(@RequestParam(required = false) String nome) {
        return ResponseEntity.ok(categoriaService.listarAtivas(nome));
    }

    @GetMapping("/paginado")
    @Operation(summary = "Lista categorias ativas com paginação", description = "Suporta filtro opcional por nome e parâmetros de paginação.")
    @ApiResponse(responseCode = "200", description = "Página de categorias ativas")
    public ResponseEntity<Page<DadosListagemCategoria>> listarPaginado(
            @RequestParam(required = false) String nome,
            @PageableDefault(size = 10, sort = "nome") Pageable paginacao
    ) {
        return ResponseEntity.ok(categoriaService.listarAtivasPaginado(nome, paginacao));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza categoria", description = "Atualiza apenas os campos enviados. Use ativo=false para desativar.")
    @ApiResponse(responseCode = "200", description = "Categoria atualizada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Categoria não encontrada")
    @ApiResponse(responseCode = "409", description = "Categoria já cadastrada")
    public ResponseEntity<DadosListagemCategoria> alterar(
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(examples = @ExampleObject(
                            value = "{\"descricao\":\"Nova descrição\",\"ativo\":false}"
                    ))
            )
            @RequestBody @Valid DadosAlteracaoCategoria dados
    ) {
        return ResponseEntity.ok(categoriaService.alterar(id, dados));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui categoria", description = "Só permite excluir categoria sem itens vinculados.")
    @ApiResponse(responseCode = "204", description = "Categoria excluída")
    @ApiResponse(responseCode = "404", description = "Categoria não encontrada")
    @ApiResponse(responseCode = "409", description = "Categoria possui itens")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        categoriaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
