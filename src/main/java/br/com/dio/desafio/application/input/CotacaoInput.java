package br.com.dio.desafio.application.input;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import br.com.dio.desafio.domain.Util;

public record CotacaoInput(
		
		@JsonPropertyDescription("Nome ou símbolo da moeda estrangeira (ex: USD, EUR)")
		String moeda,
		
		@JsonPropertyDescription("Data da cotação obrigatoriamente estritamente no formato exato MM-dd-yyyy (Mês-Dia-Ano). Exemplo: 12-04-2026 para 4 de dezembro de 2026. E quando não especificada a data inserir a atual.")
		String dataCotacao
        
) {

	// Define data atual como default se a data não for informada
	public String getDataCotacao() {
		
		if(dataCotacao == null || dataCotacao.isBlank()) {
			
			return LocalDate.now().format(
				DateTimeFormatter.ofPattern("MM-dd-yyyy"));
	    } 
		
		LocalDate diaUtil = Util.formatarStringLocalaDate(dataCotacao, "MM-dd-yyyy");
		if(!Util.isDiaUtil(diaUtil)) {
			
			diaUtil = Util.anteriorDiaUtil(diaUtil);
			
			return diaUtil.format(DateTimeFormatter.ofPattern("MM-dd-yyyy"));
		}
		
		return dataCotacao;
	}
	
}

