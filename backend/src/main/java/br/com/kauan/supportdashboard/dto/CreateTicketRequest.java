package br.com.kauan.supportdashboard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class CreateTicketRequest {
    private String codigo;
    @NotBlank
    private String titulo;
    @NotNull
    private Long codCliente;
    @NotNull
    private Long codModulo;
    @NotNull
    private LocalDate dataAbertura;
    private LocalDate dataEncerramento;

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public Long getCodCliente() { return codCliente; }
    public void setCodCliente(Long codCliente) { this.codCliente = codCliente; }
    public Long getCodModulo() { return codModulo; }
    public void setCodModulo(Long codModulo) { this.codModulo = codModulo; }
    public LocalDate getDataAbertura() { return dataAbertura; }
    public void setDataAbertura(LocalDate dataAbertura) { this.dataAbertura = dataAbertura; }
    public LocalDate getDataEncerramento() { return dataEncerramento; }
    public void setDataEncerramento(LocalDate dataEncerramento) { this.dataEncerramento = dataEncerramento; }
}