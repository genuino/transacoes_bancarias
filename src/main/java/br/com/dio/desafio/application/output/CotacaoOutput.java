package br.com.dio.desafio.application.output;

import br.com.dio.desafio.domain.Cotacao;
import br.com.dio.desafio.domain.Util;

public record CotacaoOutput(
		String cotacaoCompra,
		String cotacaoVenda,
		String dataHoraCotacao,
		String tipoBoletim) {

	public static CotacaoOutput from(Cotacao cotacao) {
        return new CotacaoOutput(
        		Util.formatarMoeda(cotacao.getCotacaoCompra()),
        		Util.formatarMoeda(cotacao.getCotacaoVenda()),
                Util.formatarDataBr(cotacao.getDataHoraCotacao()),
                cotacao.getTipoBoletim());
    }
	
}
