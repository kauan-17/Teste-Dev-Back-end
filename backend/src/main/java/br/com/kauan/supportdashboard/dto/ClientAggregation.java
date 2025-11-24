package br.com.kauan.supportdashboard.dto;

public class ClientAggregation {
    private String cliente;
    private long total;

    public ClientAggregation(String cliente, long total) {
        this.cliente = cliente;
        this.total = total;
    }

    public String getCliente() { return cliente; }
    public long getTotal() { return total; }
}