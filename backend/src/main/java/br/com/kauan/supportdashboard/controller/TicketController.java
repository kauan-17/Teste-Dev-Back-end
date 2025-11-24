package br.com.kauan.supportdashboard.controller;

import org.springframework.dao.DataIntegrityViolationException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.kauan.supportdashboard.domain.Ticket;
import br.com.kauan.supportdashboard.dto.CreateTicketRequest;
import br.com.kauan.supportdashboard.dto.ErrorResponse;
import br.com.kauan.supportdashboard.dto.TicketItem;
import br.com.kauan.supportdashboard.service.TicketService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class TicketController {
    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @PostMapping("/tickets")
    public ResponseEntity<?> create(@RequestBody @Valid CreateTicketRequest req) {
        try {
            Ticket created = service.create(req);
            return ResponseEntity.status(201).body(created);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ErrorResponse.of(400, "Bad Request", ex.getMessage(), "/api/tickets"));
        } catch (DataIntegrityViolationException ex) {
            String msg = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage();
            return ResponseEntity.status(409).body(ErrorResponse.of(409, "Conflict", msg, "/api/tickets"));
        } catch (Exception ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : "Erro interno";
            return ResponseEntity.status(500).body(ErrorResponse.of(500, "Internal Server Error", msg, "/api/tickets"));
        }
    }

    @GetMapping("/tickets")
    public ResponseEntity<?> listAll() {
        try {
            java.util.List<Ticket> list = service.listAll();
            java.util.List<TicketItem> items = new java.util.ArrayList<>();
            for (Ticket t : list) {
                String cliente = t.getCliente() != null ? t.getCliente().getNome() : "Sem Cliente";
                String modulo = t.getModulo() != null ? t.getModulo().getNome() : "Sem Módulo";
                items.add(new TicketItem(
                        t.getId(),
                        String.valueOf(t.getId()),
                        t.getTitulo(),
                        cliente,
                        modulo,
                        t.getDataAbertura(),
                        t.getDataEncerramento()
                ));
            }
            return ResponseEntity.ok(items);
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(ErrorResponse.of(500, "Internal Server Error", "Erro interno", "/api/tickets"));
        }
    }
}