package br.com.kauan.supportdashboard.service;

import org.springframework.stereotype.Service;

import br.com.kauan.supportdashboard.domain.Ticket;
import br.com.kauan.supportdashboard.dto.ClientAggregation;
import br.com.kauan.supportdashboard.dto.DashboardResponse;
import br.com.kauan.supportdashboard.dto.ModuleAggregation;
import br.com.kauan.supportdashboard.dto.TicketItem;
import br.com.kauan.supportdashboard.repository.ClienteRepository;
import br.com.kauan.supportdashboard.repository.ModuloRepository;
import br.com.kauan.supportdashboard.repository.TicketRepository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {
    private final TicketRepository repository;
    private final ClienteRepository clienteRepository;
    private final ModuloRepository moduloRepository;

    public DashboardService(TicketRepository repository, ClienteRepository clienteRepository, ModuloRepository moduloRepository) {
        this.repository = repository;
        this.clienteRepository = clienteRepository;
        this.moduloRepository = moduloRepository;
    }

    public DashboardResponse getByMonth(int month, int year) {
        YearMonth ym = YearMonth.of(year, month);
        java.time.LocalDateTime inicio = ym.atDay(1).atStartOfDay();
        java.time.LocalDateTime fim = ym.plusMonths(1).atDay(1).atStartOfDay();
        List<Ticket> tickets = repository.findWithRelationsByPeriod(inicio, fim);

        Map<String, Long> byClientMap = new java.util.HashMap<>();
        Map<String, Long> byModuleMap = new java.util.HashMap<>();
        java.util.List<TicketItem> items = new java.util.ArrayList<>();

        for (Ticket t : tickets) {
            String c = t.getCliente() != null ? t.getCliente().getNome() : "Sem Cliente";
            String m = t.getModulo() != null ? t.getModulo().getNome() : "Sem Módulo";
            byClientMap.put(c, byClientMap.getOrDefault(c, 0L) + 1L);
            byModuleMap.put(m, byModuleMap.getOrDefault(m, 0L) + 1L);
            items.add(new TicketItem(
                    t.getId(), String.valueOf(t.getId()), t.getTitulo(),
                    c, m, t.getDataAbertura(), t.getDataEncerramento()
            ));
        }

        java.util.List<ClientAggregation> byClient = new java.util.ArrayList<>();
        for (Map.Entry<String, Long> e : byClientMap.entrySet()) {
            byClient.add(new ClientAggregation(e.getKey(), e.getValue()));
        }
        byClient.sort(java.util.Comparator.comparing(ClientAggregation::getCliente));

        java.util.List<ModuleAggregation> byModule = new java.util.ArrayList<>();
        for (Map.Entry<String, Long> e : byModuleMap.entrySet()) {
            byModule.add(new ModuleAggregation(e.getKey(), e.getValue()));
        }
        byModule.sort(java.util.Comparator.comparing(ModuleAggregation::getModulo));

        return new DashboardResponse(items, byClient, byModule);
    }

    public long countByPeriod(java.time.LocalDateTime inicio, java.time.LocalDateTime fim) {
        return repository.countByPeriod(inicio, fim);
    }

    public java.util.Map<String, Object> dbHealth() {
        long tickets = repository.count();
        long clientes = clienteRepository.count();
        long modulos = moduloRepository.count();
        return java.util.Map.of(
                "tickets", tickets,
                "clientes", clientes,
                "modulos", modulos
        );
    }
}