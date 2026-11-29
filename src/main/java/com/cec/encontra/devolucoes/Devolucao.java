package com.cec.encontra.devolucoes;

import com.cec.encontra.itens.Item;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Table(name = "devolucao")
@Entity(name = "devolucoes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Devolucao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nomeRecebedor;
    private String turmaOuSetor;
    private LocalDate dataDevolucao;
    private String observacao;

    @Column(name = "item_id", insertable = false, updatable = false)
    private Long itemId;

    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;

    public Devolucao(DadosCadastroDevolucao dados, Item item) {
        this.nomeRecebedor = dados.nomeRecebedor() != null ? dados.nomeRecebedor().trim() : null;
        this.turmaOuSetor = dados.turmaOuSetor() != null ? dados.turmaOuSetor().trim() : null;
        this.dataDevolucao = dados.dataDevolucao();
        this.observacao = (dados.observacao() == null || dados.observacao().isBlank()) ? null : dados.observacao().trim();
        this.item = item;
    }
}
