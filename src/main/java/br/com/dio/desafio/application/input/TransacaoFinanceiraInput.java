package br.com.dio.desafio.application.input;

import br.com.dio.desafio.domain.Operacao;

public record TransacaoFinanceiraInput(Double valor, Operacao operacao) {

}
