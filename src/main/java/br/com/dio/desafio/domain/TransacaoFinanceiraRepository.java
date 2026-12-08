package br.com.dio.desafio.domain;

import java.time.LocalDate;
import java.util.List;

public interface TransacaoFinanceiraRepository {

	TransacaoFinanceira salvar(TransacaoFinanceira transacaoFinanceira, Saldo saldo);
	
	Saldo saldo();
	
	Saldo saldoMoeda(Moeda moeda);
	
	List<TransacaoFinanceira> extrato(LocalDate dataInicial, LocalDate dataFinal);
	
}
