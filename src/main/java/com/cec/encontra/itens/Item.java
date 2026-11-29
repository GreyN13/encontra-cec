package com.cec.encontra.itens;

import com.cec.encontra.categorias.Categoria;
import com.cec.encontra.devolucoes.Devolucao;
import com.cec.encontra.locais.Local;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "item")
@Entity(name = "itens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String descricao;
    private LocalDate dataEncontrado;

    @Enumerated(EnumType.STRING)
    private StatusItem status;

    private String imagemUrl;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "categoria_id", insertable = false, updatable = false)
    private Long categoriaId;

    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @Column(name = "local_id", insertable = false, updatable = false)
    private Long localId;

    @ManyToOne
    @JoinColumn(name = "local_id")
    private Local local;

    @OneToMany(mappedBy = "item")
    private List<Devolucao> devolucoes = new ArrayList<>();

    public Item(DadosCadastroItem dados, Categoria categoria, Local local) {
        this.nome = dados.nome() != null ? dados.nome().trim() : null;
        this.descricao = dados.descricao() != null ? dados.descricao().trim() : null;
        this.dataEncontrado = dados.dataEncontrado();
        this.status = StatusItem.ENCONTRADO;
        this.imagemUrl = (dados.imagemUrl() == null || dados.imagemUrl().isBlank()) ? null : dados.imagemUrl().trim();
        this.categoria = categoria;
        this.local = local;
    }

    public void atualizaInformacoes(DadosAlteracaoItem dados) {
        if (dados.nome() != null) this.nome = dados.nome().trim();
        if (dados.descricao() != null) this.descricao = dados.descricao().trim();
        if (dados.dataEncontrado() != null) this.dataEncontrado = dados.dataEncontrado();
        if (dados.imagemUrl() != null) {
            this.imagemUrl = dados.imagemUrl().isBlank() ? null : dados.imagemUrl().trim();
        }
    }
}
