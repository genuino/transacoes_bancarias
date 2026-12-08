package br.com.dio.desafio.infrastructure.entity;

import java.math.BigDecimal;

import br.com.dio.desafio.domain.Moeda;
import br.com.dio.desafio.domain.Saldo;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SaldoEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
	private BigDecimal saldo;
	private Moeda moeda;
	
	public static SaldoEntity from(Saldo saldo) {
    	
    	return new SaldoEntity(saldo.getId(), saldo.getSaldo(), saldo.getTipoMoeda());
    }
}
