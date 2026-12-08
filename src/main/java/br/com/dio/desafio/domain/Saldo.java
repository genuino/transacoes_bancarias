package br.com.dio.desafio.domain;

import java.math.BigDecimal;

import br.com.dio.desafio.infrastructure.entity.SaldoEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Saldo {
	
	Integer id;
	BigDecimal saldo; 
	Moeda tipoMoeda;

	public Saldo(BigDecimal saldo, Moeda tipoMoeda) {
		
		this.saldo = saldo;
		this.tipoMoeda = tipoMoeda;
	}
	
	public static Saldo from(SaldoEntity saldoEntity) {
		
		return new Saldo(saldoEntity.getId(), saldoEntity.getSaldo(),
				saldoEntity.getMoeda()); 
	}
}
