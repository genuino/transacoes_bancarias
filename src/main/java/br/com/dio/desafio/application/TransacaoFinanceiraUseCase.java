package br.com.dio.desafio.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import br.com.dio.desafio.application.input.TransacaoFinanceiraInput;
import br.com.dio.desafio.application.output.TransacaoFinanceiraOutput;
import br.com.dio.desafio.domain.Moeda;
import br.com.dio.desafio.domain.Saldo;
import br.com.dio.desafio.domain.TransacaoFinanceira;
import br.com.dio.desafio.infrastructure.persistence.JpaTransacaoFinanceiraRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TransacaoFinanceiraUseCase {
	
	JpaTransacaoFinanceiraRepository transacaoFinanceiraRepository;

    public TransacaoFinanceiraUseCase(JpaTransacaoFinanceiraRepository transacaoFinanceiraRepository) {
    	
        this.transacaoFinanceiraRepository = transacaoFinanceiraRepository;
    }
	
	@Tool(name = "transacao-financeira", description = "Persiste uma nova transação financeira. Depósito ou saque. No saque o valor tem de ser negativo.")
    public TransacaoFinanceiraOutput execute(TransacaoFinanceiraInput input) {
		
		log.debug("Transação financeira");
		log.info(input.valor().toString());
		log.info(input.operacao().toString());
		
		Saldo saldo = transacaoFinanceiraRepository.saldoMoeda(Moeda.REAL);
    	
		log.debug("Saldo antes da transação");
		log.info(Double.toString(saldo.getSaldo().doubleValue()));
		
		saldo.setSaldo(saldo.getSaldo().add(BigDecimal.valueOf(input.valor())));
		if(saldo.getSaldo().doubleValue() < 0) {
    	
    		throw new IllegalArgumentException("Não tem saldo suficiente para fazer o saque."
    				+ "Saldo: " + saldo.getSaldo() + ". Saque: " + input.valor());
    	}
    	
		log.debug("Saldo depois da transação");
		log.info(Double.toString(saldo.getSaldo().doubleValue()));
		
		var transaction = transacaoFinanceiraRepository.salvar(
                new TransacaoFinanceira(BigDecimal.valueOf(input.valor()), LocalDate.now(), 
                		LocalTime.now(), input.operacao()), saldo);

        return TransacaoFinanceiraOutput.from(transaction);
    }
	
	@Tool(name = "extrato", description = "Extrato das transações financeiras")
    public List<TransacaoFinanceiraOutput> extrato(LocalDate dataInicial, LocalDate dataFinal) {
       
		List<TransacaoFinanceira> transacoes = 
				transacaoFinanceiraRepository.extrato(dataInicial, dataFinal);

        return transacoes.stream().map(TransacaoFinanceiraOutput::from).toList();
    }

}
