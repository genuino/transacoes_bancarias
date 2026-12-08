package br.com.dio.desafio.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransacaoFinanceira {

	private Long id;
	private BigDecimal valor;
	private LocalDate data;
	private LocalTime hora;
	private Operacao operacao;
	
	public TransacaoFinanceira(BigDecimal valor, LocalDate data, 
			LocalTime hora, Operacao operacao) {
		
		this.valor = valor;
		this.data = data;
		this.hora = hora;
		this.operacao = operacao;
	}
}
