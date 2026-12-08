package br.com.dio.desafio.application;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import br.com.dio.desafio.application.input.CotacaoInput;
import br.com.dio.desafio.application.output.CotacaoOutput;
import br.com.dio.desafio.domain.CotacoesBancoCentral;

@Service
public class CotacaoUseCase {

	CotacoesBancoCentral cotacoesBancoCentral;
	
	public CotacaoUseCase(CotacoesBancoCentral cotacoesBancoCentral) {
		
		this.cotacoesBancoCentral = cotacoesBancoCentral;
	}
	
	@Tool(name = "persist-transaction", description = "Cotação para moedas estrageiras. Usar data no formato MM-dd-yyyy.")
    public CotacaoOutput execute(CotacaoInput input) {
       
		// Define USD(dólar) como default se a moeda não for informada
		String moedaFinal = input.moeda();
		boolean avisarQualMoeda = false;
		if(moedaFinal == null || moedaFinal.isBlank()) {
			
			moedaFinal = "USD";
			avisarQualMoeda = true;
        } 
		
		var cotacaoOpt = cotacoesBancoCentral.buscarCotacao(
                moedaFinal, input.getDataCotacao());

		final String moedaErro = moedaFinal;
		var cotatcaoObj = cotacaoOpt.orElseThrow(() -> 
				new IllegalArgumentException("Não foi encontrada cotação para a moeda " + moedaErro 
						+ " na data " + input.getDataCotacao() + ". Verifique se é um dia útil.")
			);
				
		if(avisarQualMoeda) {
			cotatcaoObj.setTipoBoletim(cotatcaoObj.getTipoBoletim().concat(" - Dólar."));
		}
        
		return CotacaoOutput.from(cotatcaoObj);
    }
}
