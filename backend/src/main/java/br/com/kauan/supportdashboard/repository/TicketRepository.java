package br.com.kauan.supportdashboard.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.kauan.supportdashboard.domain.Ticket;

import java.time.LocalDateTime;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByDataAberturaBetween(LocalDateTime inicio, LocalDateTime fim);

    @Query("select distinct t from Ticket t left join fetch t.cliente c left join fetch t.modulo m where t.dataAbertura >= :inicio and t.dataAbertura < :fim")
    List<Ticket> findWithRelationsByPeriod(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("select count(t) from Ticket t where t.dataAbertura >= :inicio and t.dataAbertura < :fim")
    long countByPeriod(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("select distinct t from Ticket t left join fetch t.cliente c left join fetch t.modulo m")
    List<Ticket> findAllWithRelations();
}