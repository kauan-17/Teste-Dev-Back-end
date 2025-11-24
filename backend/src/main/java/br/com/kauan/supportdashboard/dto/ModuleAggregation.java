package br.com.kauan.supportdashboard.dto;

public class ModuleAggregation {
    private String modulo;
    private long total;

    public ModuleAggregation(String modulo, long total) {
        this.modulo = modulo;
        this.total = total;
    }

    public String getModulo() { return modulo; }
    public long getTotal() { return total; }
}