package com.cec.encontra.locais;

import com.cec.encontra.itens.Item;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Table(name = "local")
@Entity(name = "locais")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Local {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String bloco;
    private String descricao;
    private Boolean ativo;

    @OneToMany(mappedBy = "local")
    private List<Item> itens = new ArrayList<>();

    public Local(DadosCadastroLocal dados) {
        this.nome = dados.nome() != null ? dados.nome().trim() : null;
        this.bloco = dados.bloco() != null ? dados.bloco().trim() : null;
        this.descricao = dados.descricao() != null ? dados.descricao().trim() : null;
        this.ativo = true;
    }

    public void atualizaInformacoes(DadosAlteracaoLocal dados) {
        if (dados.nome() != null) this.nome = dados.nome().trim();
        if (dados.bloco() != null) this.bloco = dados.bloco().trim();
        if (dados.descricao() != null) this.descricao = dados.descricao().trim();
        if (dados.ativo() != null) this.ativo = dados.ativo();
    }
}
