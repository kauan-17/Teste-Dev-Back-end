package br.com.kauan.supportdashboard.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.kauan.supportdashboard.domain.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {}