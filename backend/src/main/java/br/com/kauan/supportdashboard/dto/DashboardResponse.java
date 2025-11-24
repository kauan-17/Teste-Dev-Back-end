package br.com.kauan.supportdashboard.dto;

import java.util.List;

public class DashboardResponse {
    private List<TicketItem> tickets;
    private List<ClientAggregation> byClient;
    private List<ModuleAggregation> byModule;

    public DashboardResponse(List<TicketItem> tickets, List<ClientAggregation> byClient, List<ModuleAggregation> byModule) {
        this.tickets = tickets;
        this.byClient = byClient;
        this.byModule = byModule;
    }

    public List<TicketItem> getTickets() { return tickets; }
    public List<ClientAggregation> getByClient() { return byClient; }
    public List<ModuleAggregation> getByModule() { return byModule; }
}