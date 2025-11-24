package br.com.kauan.supportdashboard.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.kauan.supportdashboard.domain.Cliente;
import br.com.kauan.supportdashboard.domain.Modulo;
import br.com.kauan.supportdashboard.domain.Ticket;
import br.com.kauan.supportdashboard.dto.CreateTicketRequest;
import br.com.kauan.supportdashboard.repository.ClienteRepository;
import br.com.kauan.supportdashboard.repository.ModuloRepository;
import br.com.kauan.supportdashboard.repository.TicketRepository;

import java.util.List;

@Service
public class TicketService {
    private final TicketRepository repository;
    private final ClienteRepository clienteRepository;
    private final ModuloRepository moduloRepository;

    public TicketService(TicketRepository repository, ClienteRepository clienteRepository, ModuloRepository moduloRepository) {
        this.repository = repository;
        this.clienteRepository = clienteRepository;
        this.moduloRepository = moduloRepository;
    }

    @Transactional
    public Ticket create(CreateTicketRequest req) {
        if (req.getTitulo() == null || req.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("titulo não deve ser vazio");
        }
        if (req.getDataAbertura() == null) {
            throw new IllegalArgumentException("dataAbertura não deve ser nula");
        }
        if (req.getCodCliente() == null) {
            throw new IllegalArgumentException("codCliente não deve ser nulo");
        }
        if (req.getCodModulo() == null) {
            throw new IllegalArgumentException("codModulo não deve ser nulo");
        }
        if (req.getDataEncerramento() != null && req.getDataEncerramento().isBefore(req.getDataAbertura())) {
            throw new IllegalArgumentException("dataEncerramento deve ser >= dataAbertura");
        }
        Ticket t = new Ticket();
        if (req.getCodigo() != null) {
            t.setCodigo(req.getCodigo().trim());
        }
        t.setTitulo(req.getTitulo().trim());
        Cliente cliente = clienteRepository.findById(req.getCodCliente()).orElseThrow(() -> new IllegalArgumentException("Cliente inexistente"));
        Modulo modulo = moduloRepository.findById(req.getCodModulo()).orElseThrow(() -> new IllegalArgumentException("Módulo inexistente"));
        t.setCliente(cliente);
        t.setModulo(modulo);
        t.setDataAbertura(req.getDataAbertura().atStartOfDay());
        t.setDataEncerramento(req.getDataEncerramento() != null ? req.getDataEncerramento().atStartOfDay() : null);
        return repository.save(t);
    }

    public List<Ticket> listAll() {
        return repository.findAllWithRelations();
    }
}