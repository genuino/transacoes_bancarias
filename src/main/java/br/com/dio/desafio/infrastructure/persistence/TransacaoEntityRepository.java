package br.com.dio.desafio.infrastructure.persistence;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.dio.desafio.domain.TransacaoFinanceira;
import br.com.dio.desafio.infrastructure.entity.TransacoesFinanceirasEntity;

public interface TransacaoEntityRepository extends JpaRepository<TransacoesFinanceirasEntity, Long> {
	
	@Query("SELECT t FROM TransacoesFinanceirasEntity t WHERE t.data >= ?1 AND t.data < ?2 ORDER BY t.data")
	List<TransacoesFinanceirasEntity> extrato(LocalDate dataInicial, LocalDate dataFinal);
}
