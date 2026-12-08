package br.com.dio.desafio.transacoes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import br.com.dio.desafio.domain.CotacoesBancoCentral;

@SpringBootTest
public class CotacoesBancoCentralTest {

	@Autowired
	CotacoesBancoCentral cotacoesBancoCentral;
	
	@Test
    void executarCotacoes() {
		
		var cotacaoOpt = cotacoesBancoCentral.buscarCotacao(
                "USD", "11-27-2026");
		
		System.out.println(cotacaoOpt.get().getCotacaoCompra());
		
		cotacaoOpt = cotacoesBancoCentral.buscarCotacao(
                "EUR", "11-27-2026");
		
		System.out.println(cotacaoOpt.get().getCotacaoCompra());
		
		cotacaoOpt = cotacoesBancoCentral.buscarCotacao(
                "JPY", "11-27-2026");
		
		System.out.println(cotacaoOpt.get().getCotacaoCompra());
	}
}
