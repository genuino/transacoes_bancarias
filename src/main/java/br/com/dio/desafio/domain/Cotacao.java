package br.com.dio.desafio.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Cotacao {
	
	double cotacaoCompra;
	double cotacaoVenda;
	String dataHoraCotacao;
	String tipoBoletim;
}
