package br.com.dio.desafio.infrastructure.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.dio.desafio.domain.Moeda;
import br.com.dio.desafio.infrastructure.entity.SaldoEntity;

public interface SaldoEntityRepository extends JpaRepository<SaldoEntity, Long>  {

	SaldoEntity findByMoeda(Moeda moeda);
}
