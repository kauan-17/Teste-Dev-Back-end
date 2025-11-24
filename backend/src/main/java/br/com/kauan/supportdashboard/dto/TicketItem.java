package br.com.kauan.supportdashboard.dto;

import java.time.LocalDateTime;

public class TicketItem {
    private Long id;
    private String codigo;
    private String titulo;
    private String cliente;
    private String modulo;
    private LocalDateTime dataAbertura;
    private LocalDateTime dataEncerramento;

    public TicketItem(Long id, String codigo, String titulo, String cliente, String modulo, LocalDateTime dataAbertura, LocalDateTime dataEncerramento) {
        this.id = id;
        this.codigo = codigo;
        this.titulo = titulo;
        this.cliente = cliente;
        this.modulo = modulo;
        this.dataAbertura = dataAbertura;
        this.dataEncerramento = dataEncerramento;
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public String getCliente() { return cliente; }
    public String getModulo() { return modulo; }
    public LocalDateTime getDataAbertura() { return dataAbertura; }
    public LocalDateTime getDataEncerramento() { return dataEncerramento; }
}