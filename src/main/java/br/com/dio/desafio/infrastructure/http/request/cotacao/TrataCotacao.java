package br.com.dio.desafio.infrastructure.http.request.cotacao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.dio.desafio.domain.Cotacao;
import br.com.dio.desafio.domain.CotacoesBancoCentral;
import br.com.dio.desafio.infrastructure.http.response.cotacao.CotacaoResponse;
import br.com.dio.desafio.infrastructure.http.response.cotacao.CotacaoResponse.CotacaoDto;
import feign.FeignException;

@Service
public class TrataCotacao implements CotacoesBancoCentral {
	
	private final BancoCentralClient client;

    public TrataCotacao(BancoCentralClient client) {
        this.client = client;
    }
	
	public Optional<Cotacao> buscarCotacao(String moeda, String dataCotacao) {
        
		try {
        	
        	CotacaoResponse cotacaoResponse = client.cotacao(moeda, dataCotacao);
        	
        	List<CotacaoDto> cotacoes = cotacaoResponse.value();
        	if (cotacoes == null || cotacoes.isEmpty()) {
        	    return Optional.empty();
        	}
        	
        	CotacaoDto ultima = cotacoes.get(cotacoes.size() - 1);
            return Optional.ofNullable(new Cotacao(ultima.cotacaoCompra(), 
            		ultima.cotacaoVenda(),
            		ultima.dataHoraCotacao(),
            		ultima.tipoBoletim()));
            
        } catch (FeignException e) {
            System.err.println("Erro na requisição. Código HTTP: " + e.status());
            return Optional.empty();
        }
    }
}
