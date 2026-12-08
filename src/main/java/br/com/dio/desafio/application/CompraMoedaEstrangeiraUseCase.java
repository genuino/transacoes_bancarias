package br.com.dio.desafio.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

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
public class CompraMoedaEstrangeiraUseCase {

	JpaTransacaoFinanceiraRepository transacaoFinanceiraRepository;

	CotacoesBancoCentral cotacoesBancoCentral;
	
    public CompraMoedaEstrangeiraUseCase(JpaTransacaoFinanceiraRepository transacaoFinanceiraRepository,
    		CotacoesBancoCentral cotacoesBancoCentral) {
    	
        this.transacaoFinanceiraRepository = transacaoFinanceiraRepository;
        this.cotacoesBancoCentral = cotacoesBancoCentral;
    }

	@Tool(name = "compra-moeda-estrangeira", description = "Compra uma moeda estrangeira em reais")
    @Transactional
	public SaldoOutput compraMoedaEstrangeira(Double valor, Moeda moeda) {
       
		log.info("Valor: ".concat(Double.toString(valor)));
		log.info("Moeda: ".concat(moeda.name()));
		
		if(valor <= 0 || moeda == null || moeda.equals(Moeda.REAL)) {
			
			throw new IllegalArgumentException("Valor tem de ser maior que zero e moedas estrangeiras"
					+ " devem ser dólar, euro ou yuan");
		}
		
		/*Guarda os saldos das moedas, começará sempre coma moeda REAL.   
		 * Caso não tenha saldo REAL suficiente busca saldos em outras moedas
		 */
		Map<Saldo, TransacaoFinanceira> transacoes = new HashMap<>();
				
		boolean realizarCompra = false;
		Saldo saldoCorrente = transacaoFinanceiraRepository.saldoMoeda(Moeda.REAL);
		Moeda[] moedas = Moeda.values();
		int i = 0;
		
		var cotacaoOutraMoeda = Util.tratarSaldoMoedas(moeda, cotacoesBancoCentral);
		double valorReaisMoedaComprar = valor * cotacaoOutraMoeda.doubleValue();
		
		log.info("Valor em reais: ".concat(Double.toString(valorReaisMoedaComprar)));
		
		/*A lista começas com a moeda REAL, porque primeiro verifica se têm reais suficientes
		 * para realizar a compra. Caso não verifica se têm
		 * outras moedas estrangeiras suficientes para realizar a compra 
		 * */
		do {
			
			if(saldoCorrente != null) {
									
				cotacaoOutraMoeda = Util.tratarSaldoMoedas(saldoCorrente.getTipoMoeda(), cotacoesBancoCentral);
				double valorOutraMoeda = saldoCorrente.getSaldo().doubleValue() * cotacaoOutraMoeda.doubleValue();
				
				log.info("Cotação do ".concat(saldoCorrente.getTipoMoeda().name()).concat(": ").
						concat(Double.toString(cotacaoOutraMoeda.doubleValue())));
				log.info("Valor em reais do ".concat(saldoCorrente.getTipoMoeda().name()).concat(": ").
						concat(Double.toString(valorOutraMoeda)));
				log.info("Valor do saldo na moeda ".concat(saldoCorrente.getTipoMoeda().name()).
						concat(": ").concat(Double.toString(saldoCorrente.getSaldo().doubleValue())));
				
				if(valorReaisMoedaComprar <= valorOutraMoeda) {
					
					/*Aqui é o valor novo do saldo da respectiva moeda.
					 * Reduzido pelo valor de compra de outra moeda
					 * */
					valorOutraMoeda -= valorReaisMoedaComprar;
					valorOutraMoeda = valorOutraMoeda/cotacaoOutraMoeda.doubleValue();
					saldoCorrente.setSaldo(BigDecimal.valueOf(valorOutraMoeda));
					
					log.info("Valor do saldo da moeda ".concat(saldoCorrente.getTipoMoeda().name()).
							concat(" pós compra: ").concat(Double.toString(saldoCorrente.getSaldo().doubleValue())));
					
					/*Aqui é a transação. A retirado do valor do saldo da respectiva moeda
					 * para comprar outra moeda
					 * */  
					valorReaisMoedaComprar = valorReaisMoedaComprar/cotacaoOutraMoeda.doubleValue();
					
					/*A variável valorOutraMoeda recebe valorReaisMoedaComprar apenas
					 * por ela ser adiconada na transicção financeira*/
					valorOutraMoeda = valorReaisMoedaComprar;
					
					realizarCompra = true;
					
					log.info("Valor da transação do ".concat(saldoCorrente.getTipoMoeda().name()).concat(": ").
							concat(Double.toString(valorOutraMoeda)));
					
				} else {
					
					//Vou diminuir o valor de compra, para completar vendendo outra moeda
					valorReaisMoedaComprar -= valorOutraMoeda;
					
					log.info("Valor restante para compra do ".concat(moeda.name()).
							concat(": ").concat(Double.toString(valorReaisMoedaComprar)));
					
					/*A variável de valorOutraMoeda é retornada ao seu valor original. 
					 * Para ser adiconada na transação financeira*/
					valorOutraMoeda = valorOutraMoeda/cotacaoOutraMoeda.doubleValue();
					
					log.info("Valor da transação da venda moeda ".
							concat(saldoCorrente.getTipoMoeda().name()).
							concat(" para comprar outra: ").
							concat(Double.toString(saldoCorrente.getSaldo().doubleValue())));
					
					/*O saldo total da moeda em questão não é suficiente para compra de outra moesda
					 * estrangeira. Zerando o seu saldo.
					 * */ 
					saldoCorrente.setSaldo(BigDecimal.ZERO);
					
				}
				
				/*Tenho 3 transações: SAQUE, VENDA_MOEDA_ESTRANGEIRA E COMPRA_MOEDA_ESTRANGEIRA. 
				 * Aqui define se é venda de moeda estrangeria ou saque(moeda em real). 
				 * A transação compra está no bloco de break o loop
				 */
				transacoes.put(saldoCorrente, new TransacaoFinanceira(BigDecimal.valueOf(valorOutraMoeda), LocalDate.now(), 
			                		LocalTime.now(), 
			                		saldoCorrente.getTipoMoeda().equals(Moeda.REAL) ? Operacao.SAQUE
			                				: Operacao.VENDA_MOEDA_ESTRANGEIRA));
				
				if(realizarCompra) {
					
					saldoCorrente = transacaoFinanceiraRepository.saldoMoeda(moeda);
					
					log.info("Valor do ".concat(moeda.name()).concat(": ").
							concat(Double.toString(valor)));
					
					saldoCorrente.setSaldo(saldoCorrente.getSaldo().add(BigDecimal.valueOf(valor)));
					
					transacoes.put(saldoCorrente, new TransacaoFinanceira(BigDecimal.valueOf(valor), LocalDate.now(), 
	                		LocalTime.now(), Operacao.COMPRA_MOEDA_ESTRANGEIRA));		
					
					break;
				}
			}
			
			saldoCorrente = null;
			if(!moedas[i].equals(Moeda.REAL) && !moedas[i].equals(moeda)) {
				
				saldoCorrente = transacaoFinanceiraRepository.saldoMoeda(moedas[i]);
			}
			
			++i;
		} while(i < moedas.length);
		
		if(realizarCompra) {
			
			SaldoOutput saldoOutput = null;
			for (Iterator<Saldo> chavesSaldos = transacoes.keySet().iterator(); chavesSaldos.hasNext();) {
			
				Saldo saldo = chavesSaldos.next();
				
				TransacaoFinanceira transacaoFinanceira = transacoes.get(saldo);
				transacaoFinanceira = transacaoFinanceiraRepository.salvar(
						transacaoFinanceira, saldo);
			
				if(transacaoFinanceira.getOperacao().equals(Operacao.COMPRA_MOEDA_ESTRANGEIRA)) {
					saldoOutput = SaldoOutput.from(saldo);
				}	
			}
			
			return saldoOutput;
			
		} else {
			
			throw new IllegalArgumentException("Saldo insuficiente para comprar "+ moeda.name().toLowerCase() 
					+" no valor de" + Util.formatarMoeda(valor) + ". Verifique seu saldo.");
		
		}
        		
    }

}
