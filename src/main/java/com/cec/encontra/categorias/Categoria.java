package com.cec.encontra.categorias;

import com.cec.encontra.itens.Item;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Table(name = "categoria")
@Entity(name = "categorias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String descricao;
    private Boolean ativo;

    @OneToMany(mappedBy = "categoria")
    private List<Item> itens = new ArrayList<>();

    public Categoria(DadosCadastroCategoria dados) {
        this.nome = dados.nome() != null ? dados.nome().trim() : null;
        this.descricao = dados.descricao() != null ? dados.descricao().trim() : null;
        this.ativo = true;
    }

    public void atualizaInformacoes(DadosAlteracaoCategoria dados) {
        if (dados.nome() != null) this.nome = dados.nome().trim();
        if (dados.descricao() != null) this.descricao = dados.descricao().trim();
        if (dados.ativo() != null) this.ativo = dados.ativo();
    }
}
