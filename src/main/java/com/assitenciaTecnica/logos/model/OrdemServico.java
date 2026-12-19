package com.assitenciaTecnica.logos.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.GregorianCalendar;
import java.util.List;
import com.assitenciaTecnica.logos.model.enums.StatusOrdemServico;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name="ordemservico")
public class OrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String descricaoCliente;
    @Column(nullable = false)
    private String descricaoTecnico;
    @Column(nullable = false)
    private GregorianCalendar dataAbertura;
    @Column(nullable = false)
    private GregorianCalendar prazoConclusao;
    // Só é preenchida quando a OS é concluída/cancelada — não pode ser obrigatória
    // na abertura da OS (senão seria impossível criar uma OS "ABERTA").
    @Column
    private GregorianCalendar dataConclusao;
    @Column(nullable = false)
    private Double valor;
    @Column(nullable = false)
    private Long status;

    // Valor do orçamento apresentado ao cliente (opcional). Ao aprovar o
    // orçamento, ele passa a ser o valor da OS.
    @Column
    private Double valorOrcado;
    // Mão de obra (opcional). Valor da OS = peças + mão de obra, quando aplicado.
    @Column
    private Double valorMaoDeObra;
    // Dias de garantia dados na conclusão (opcional). Fim da garantia =
    // dataConclusao + garantiaDias.
    @Column
    private Integer garantiaDias;
    @ManyToOne
    @JoinColumn(name = "equipamento_id", nullable = false)
    private Equipamento equipamento;
    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;
    @ManyToOne
    @JoinColumn(name = "funcionario_id", nullable = false)
    private Funcionario funcionarioResponsavel;

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PecaOrdemServico> pecas;




    // Ignorado pelo Jackson: sem isso há dois setters "status" (Long e enum) e a
    // desserialização de PecaOrdemServicoDTO falha. O setter oficial é o do enum.
    @JsonIgnore
    public void setStatus(Long status) {
        this.status = status;
    }

    // Evita recursão infinita ao serializar PecaOrdemServicoDTO.ordemServico
    // (que carrega a entidade OrdemServico completa): cada peça -> ordemServico
    // -> pecas -> a mesma peça -> ... As peças de uma OS já são consultadas via
    // GET /api/pecas-ordem-servico/v1/ordem-servico/{id}.
    @JsonIgnore
    public List<PecaOrdemServico> getPecas() {
        return pecas;
    }

    public void setPecas(List<PecaOrdemServico> pecas) {
        this.pecas = pecas;
    }

    public StatusOrdemServico getStatus() {
        return StatusOrdemServico.fromCodigo(status);
    }

    @JsonProperty("status")
    public void setStatus(StatusOrdemServico status) {
        this.status = status.getCodigo();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescricaoCliente() {
        return descricaoCliente;
    }

    public void setDescricaoCliente(String descricaoCliente) {
        this.descricaoCliente = descricaoCliente;
    }

    public String getDescricaoTecnico() {
        return descricaoTecnico;
    }

    public void setDescricaoTecnico(String descricaoTecnico) {
        this.descricaoTecnico = descricaoTecnico;
    }

    public GregorianCalendar getDataAbertura() {
        return dataAbertura;
    }

    public void setDataAbertura(GregorianCalendar dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public GregorianCalendar getPrazoConclusao() {
        return prazoConclusao;
    }

    public void setPrazoConclusao(GregorianCalendar prazoConclusao) {
        this.prazoConclusao = prazoConclusao;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Funcionario getFuncionarioResponsavel() {
        return funcionarioResponsavel;
    }

    public void setFuncionarioResponsavel(Funcionario funcionarioResponsavel) {
        this.funcionarioResponsavel = funcionarioResponsavel;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public void setEquipamento(Equipamento equipamento) {
        this.equipamento = equipamento;
    }

    public Double getValorOrcado() {
        return valorOrcado;
    }

    public void setValorOrcado(Double valorOrcado) {
        this.valorOrcado = valorOrcado;
    }

    public Double getValorMaoDeObra() {
        return valorMaoDeObra;
    }

    public void setValorMaoDeObra(Double valorMaoDeObra) {
        this.valorMaoDeObra = valorMaoDeObra;
    }

    public Integer getGarantiaDias() {
        return garantiaDias;
    }

    public void setGarantiaDias(Integer garantiaDias) {
        this.garantiaDias = garantiaDias;
    }

    public GregorianCalendar getDataConclusao() {
        return dataConclusao;
    }

    public void setDataConclusao(GregorianCalendar dataConclusao) {
        this.dataConclusao = dataConclusao;
    }
}
