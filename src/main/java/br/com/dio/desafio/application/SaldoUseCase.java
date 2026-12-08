package br.com.dio.desafio.application;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import br.com.dio.desafio.application.output.SaldoOutput;
import br.com.dio.desafio.domain.Moeda;
import br.com.dio.desafio.domain.Saldo;
import br.com.dio.desafio.infrastructure.persistence.JpaTransacaoFinanceiraRepository;

@Service
public class SaldoUseCase {

	JpaTransacaoFinanceiraRepository transacaoFinanceiraRepository;
	
    public SaldoUseCase(JpaTransacaoFinanceiraRepository transacaoFinanceiraRepository) {
    	
        this.transacaoFinanceiraRepository = transacaoFinanceiraRepository;
    }
	
	@Tool(name = "saldo", description = "Somatória de todas as moedas com saldos")
    public SaldoOutput saldo() {
       
		Saldo saldo = 
				transacaoFinanceiraRepository.saldo();

        return SaldoOutput.from(saldo);
        		
    }

	@Tool(name = "saldo-moeda-estrangeira", description = "Busco o saldo de sua respectiva moeda")
    public SaldoOutput saldoMoedaEstrangeira(Moeda moeda) {
       
		Saldo saldo = 
				transacaoFinanceiraRepository.saldoMoeda(moeda);

        return SaldoOutput.from(saldo);
        		
    }
	
}
