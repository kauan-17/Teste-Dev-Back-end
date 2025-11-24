package br.com.kauan.supportdashboard.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "TICKET", indexes = {
        @Index(name = "idx_ticket_dataabertura", columnList = "DATAABERTURA"),
        @Index(name = "idx_ticket_codcliente", columnList = "CODCLIENTE"),
        @Index(name = "idx_ticket_codmodulo", columnList = "CODMODULO")
})
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Transient
    private String codigo;

    @NotBlank
    @Column(name = "TITULO", nullable = false, length = 255)
    private String titulo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "CODCLIENTE", nullable = false)
    private Cliente cliente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "CODMODULO", nullable = false)
    private Modulo modulo;

    @NotNull
    @Column(name = "DATAABERTURA", nullable = false)
    private java.time.LocalDateTime dataAbertura;

    @Column(name = "DATAENCERRAMENTO")
    private java.time.LocalDateTime dataEncerramento;

    public Ticket() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Modulo getModulo() { return modulo; }
    public void setModulo(Modulo modulo) { this.modulo = modulo; }
    public java.time.LocalDateTime getDataAbertura() { return dataAbertura; }
    public void setDataAbertura(java.time.LocalDateTime dataAbertura) { this.dataAbertura = dataAbertura; }
    public java.time.LocalDateTime getDataEncerramento() { return dataEncerramento; }
    public void setDataEncerramento(java.time.LocalDateTime dataEncerramento) { this.dataEncerramento = dataEncerramento; }
}