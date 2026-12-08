package br.com.dio.desafio.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import br.com.dio.desafio.domain.CotacoesBancoCentral;
import br.com.dio.desafio.domain.Moeda;
import br.com.dio.desafio.domain.Saldo;
import br.com.dio.desafio.domain.TransacaoFinanceira;
import br.com.dio.desafio.domain.TransacaoFinanceiraRepository;
import br.com.dio.desafio.domain.Util;
import br.com.dio.desafio.infrastructure.entity.SaldoEntity;
import br.com.dio.desafio.infrastructure.entity.TransacoesFinanceirasEntity;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Repository
public class JpaTransacaoFinanceiraRepository implements TransacaoFinanceiraRepository {
	
	private final SaldoEntityRepository saldoEntityRepository;
	
	private final TransacaoEntityRepository transacaoEntityRepository;

	private CotacoesBancoCentral cotacoesBancoCentral;
	
    public JpaTransacaoFinanceiraRepository(TransacaoEntityRepository transacaoEntityRepository, 
    		SaldoEntityRepository saldoEntityRepository,
    		CotacoesBancoCentral cotacoesBancoCentral) {
    	
        this.saldoEntityRepository = saldoEntityRepository;
        this.transacaoEntityRepository = transacaoEntityRepository;
        this.cotacoesBancoCentral = cotacoesBancoCentral;
    }

    @Override
    @Transactional
    public TransacaoFinanceira salvar(TransacaoFinanceira transacoesFinanceiras, Saldo saldo ) {
        
    	var entity = TransacoesFinanceirasEntity.from(transacoesFinanceiras);
        
    	SaldoEntity saldoEntity = SaldoEntity.from(saldo);
    	saldoEntityRepository.save(saldoEntity);
    	    	
    	return transacaoEntityRepository.save(entity).toDomain();
    
    }

    public List<TransacaoFinanceira> extrato(LocalDate dataInicial, LocalDate dataFinal){
    	
    	return transacaoEntityRepository.extrato(dataInicial, dataFinal)
    		.stream()
    		.map(TransacoesFinanceirasEntity::toDomain)
    		.toList();
    }

    @Override
    public Saldo saldo() {
        
    	List<SaldoEntity> saldos = saldoEntityRepository.findAll();
    	
    	Saldo saldoRetorno = new Saldo(BigDecimal.ZERO, Moeda.REAL);
    	
    	for(SaldoEntity saldo : saldos) {
    		
    		BigDecimal valor = Util.tratarSaldoMoedas(saldo.getMoeda(), cotacoesBancoCentral);
    		valor = saldo.getSaldo().multiply(valor);
    		saldoRetorno.setSaldo(saldoRetorno.getSaldo().add(
    				valor));
    		
    		log.info("Saldo da moeda ".concat(saldo.getMoeda().name()).concat(" : ").concat(
    				Double.toString(saldo.getSaldo().doubleValue())));
    		
    		log.info("Somando saldo: ".concat(Double.toString(saldoRetorno.getSaldo().doubleValue())));
        	
    	}
    	
    	return saldoRetorno;
    			
    }
    
	@Override
	public Saldo saldoMoeda(Moeda moeda) {
		
		Saldo saldoRetorno = new Saldo(BigDecimal.ZERO, moeda);
    	
		SaldoEntity saldo = saldoEntityRepository.findByMoeda(moeda);
		
		if(saldo != null) {
			
			saldoRetorno = Saldo.from(saldo);
			
			/*BigDecimal valor = Util.tratarSaldoMoedas(moeda, cotacoesBancoCentral);
			saldoRetorno.setSaldo(saldo.getSaldo().multiply(valor));
			saldoRetorno.setId(saldo.getId());*/
		}
    	
		return saldoRetorno;
	}

}
