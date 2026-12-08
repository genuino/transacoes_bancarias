package br.com.dio.desafio.application.output;

import br.com.dio.desafio.domain.Saldo;
import br.com.dio.desafio.domain.Util;

public record SaldoOutput(String saldo, String tipoMoeda) {

	public static SaldoOutput from(Saldo saldo) {
        return new SaldoOutput(
        		Util.formatarMoeda(saldo.getSaldo().doubleValue()),
        		saldo.getTipoMoeda().name());
    }
}
