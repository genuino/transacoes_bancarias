package br.com.dio.desafio.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.dio.desafio.application.output.SaldoOutput;
import br.com.dio.desafio.domain.CotacoesBancoCentral;
import br.com.dio.desafio.domain.Moeda;
import br.com.dio.desafio.domain.Operacao;
import br.com.dio.desafio.domain.Saldo;
import br.com.dio.desafio.domain.TransacaoFinanceira;
import br.com.dio.desafio.domain.Util;
import br.com.dio.desafio.infrastructure.persistence.JpaTransacaoFinanceiraRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class VendaMoedaEstrangeiraUseCase {
	
	JpaTransacaoFinanceiraRepository transacaoFinanceiraRepository;

	CotacoesBancoCentral cotacoesBancoCentral;
	
    public VendaMoedaEstrangeiraUseCase(JpaTransacaoFinanceiraRepository transacaoFinanceiraRepository,
    		CotacoesBancoCentral cotacoesBancoCentral) {
    	
        this.transacaoFinanceiraRepository = transacaoFinanceiraRepository;
        this.cotacoesBancoCentral = cotacoesBancoCentral;
        
    }

	@Tool(name = "venda-moeda-estrangeira", description = "Venda de moeda estrangeira em reais")
    @Transactional
	public SaldoOutput vendaMoedaEstrangeira(Double valor, Moeda moeda) {

		log.info("Valor do ".concat(moeda.name()).concat(": ").
				concat(Double.toString(valor)));
		
		Saldo saldoMoedaEstrang = transacaoFinanceiraRepository.saldoMoeda(moeda);
		
		log.info("Valor do saldo do ".concat(moeda.name()).concat(": ").
				concat(Double.toString(saldoMoedaEstrang.getSaldo().doubleValue())));
		
		if(saldoMoedaEstrang.getSaldo().doubleValue() < valor ||
				valor < 0) {

			throw new IllegalArgumentException("Saldo insuficiente para vender "
					+ BigDecimal.valueOf(valor) + " " + moeda.name().toLowerCase() + ". "
							+ "Ou valor negativo. Verifique seu saldo.");
		
		}
		
		var cotacao = Util.tratarSaldoMoedas(moeda, cotacoesBancoCentral);
		Double valorReais = valor * cotacao.doubleValue();
		
		log.info("Cotação do ".concat(saldoMoedaEstrang.getTipoMoeda().name()).concat(": ").
				concat(Double.toString(cotacao.doubleValue())));
		log.info("Valor em reais do ".concat(moeda.name()).concat(": ").
				concat(Double.toString(valorReais)));
		
		/*Quando vende qualquer moeda estrangeira,o valor da venda é depositado para o saldo em reais*/
		Saldo saldoMoedaReal = transacaoFinanceiraRepository.saldoMoeda(Moeda.REAL);
		saldoMoedaReal.setSaldo(saldoMoedaReal.getSaldo().add(BigDecimal.valueOf(valorReais)));

		log.info("Novo valor em ".concat(saldoMoedaReal.getTipoMoeda().name()).concat(": ").
				concat(Double.toString(saldoMoedaReal.getSaldo().doubleValue())));
		
		transacaoFinanceiraRepository.salvar(
               new TransacaoFinanceira(BigDecimal.valueOf(valorReais), LocalDate.now(), 
               		LocalTime.now(), Operacao.DEPOSITO), saldoMoedaReal);	
		
		saldoMoedaEstrang.setSaldo(saldoMoedaEstrang.getSaldo().subtract(BigDecimal.valueOf(valor)));

		log.info("Novo valor em ".concat(moeda.name()).concat(": ").
				concat(Double.toString(saldoMoedaEstrang.getSaldo().doubleValue())));
		
		transacaoFinanceiraRepository.salvar(
               new TransacaoFinanceira(BigDecimal.valueOf(valor), LocalDate.now(), 
               		LocalTime.now(), Operacao.VENDA_MOEDA_ESTRANGEIRA), saldoMoedaEstrang);		
		
        return SaldoOutput.from(saldoMoedaEstrang);
		
    }
	
}
