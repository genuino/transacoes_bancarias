package br.com.dio.desafio.infrastructure.http.request.cotacao;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import br.com.dio.desafio.infrastructure.http.response.cotacao.CotacaoResponse;

@FeignClient(name = "bcbClient", url = "${bcb.api.url}")
public interface BancoCentralClient {

	
	//@GetMapping("/olinda/servico/PTAX/versao/v1/odata/CotacaoDolarDia(dataCotacao=@dataCotacao)")
	@GetMapping("/olinda/servico/PTAX/versao/v1/odata/CotacaoMoedaDia(moeda=@moeda,dataCotacao=@dataCotacao)"
	        + "?@moeda='{moeda}'&@dataCotacao='{dataCotacao}'&$format=json")
	CotacaoResponse cotacao(@PathVariable("moeda") String moeda,
	                        @PathVariable("dataCotacao") String dataCotacao);
}
