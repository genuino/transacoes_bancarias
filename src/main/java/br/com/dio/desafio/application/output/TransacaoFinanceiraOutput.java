package br.com.dio.desafio.application.output;

import java.time.format.DateTimeFormatter;

import br.com.dio.desafio.domain.TransacaoFinanceira;
import br.com.dio.desafio.domain.Util;

public record TransacaoFinanceiraOutput(String valor,
		String data,
		String hora,
		String operacao) {

	public static TransacaoFinanceiraOutput from(TransacaoFinanceira transacao) {
        return new TransacaoFinanceiraOutput(
        		Util.formatarMoeda(transacao.getValor().doubleValue()),
        		transacao.getData().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                transacao.getHora().format(DateTimeFormatter.ofPattern("hh:mm")),
                transacao.getOperacao().name());
    }
}
