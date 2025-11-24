package br.com.kauan.supportdashboard.controller;

import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.YearMonth;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.kauan.supportdashboard.dto.DashboardResponse;
import br.com.kauan.supportdashboard.dto.ErrorResponse;
import br.com.kauan.supportdashboard.service.DashboardService;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class DashboardController {
    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> get(@RequestParam int month, @RequestParam int year) {
        try {
            if (month < 1 || month > 12) {
                throw new IllegalArgumentException("Mês deve estar entre 1 e 12");
            }
            if (year < 1900 || year > 2100) {
                throw new IllegalArgumentException("Ano inválido");
            }
            DashboardResponse res = service.getByMonth(month, year);
            return ResponseEntity.ok(res);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ErrorResponse.of(400, "Bad Request", ex.getMessage(), "/api/dashboard"));
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(ErrorResponse.of(500, "Internal Server Error", "Erro interno", "/api/dashboard"));
        }
    }

    @GetMapping("/dashboard/count")
    public ResponseEntity<?> count(@RequestParam int month, @RequestParam int year) {
        try {
            if (month < 1 || month > 12) {
                throw new IllegalArgumentException("Mês deve estar entre 1 e 12");
            }
            if (year < 1900 || year > 2100) {
                throw new IllegalArgumentException("Ano inválido");
            }
            YearMonth ym = YearMonth.of(year, month);
            java.time.LocalDateTime inicio = ym.atDay(1).atStartOfDay();
            java.time.LocalDateTime fim = ym.plusMonths(1).atDay(1).atStartOfDay();
            long count = service.countByPeriod(inicio, fim);
            java.util.Map<String, Object> body = new java.util.HashMap<>();
            body.put("count", count);
            body.put("start", inicio.toString());
            body.put("end", fim.toString());
            return ResponseEntity.ok(body);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ErrorResponse.of(400, "Bad Request", ex.getMessage(), "/api/dashboard/count"));
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(ErrorResponse.of(500, "Internal Server Error", "Erro interno", "/api/dashboard/count"));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        try {
            return ResponseEntity.ok(service.dbHealth());
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(ErrorResponse.of(500, "Internal Server Error", ex.getMessage(), "/api/health"));
        }
    }
}