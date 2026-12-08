package br.com.dio.desafio.domain;

import java.util.Optional;

public interface CotacoesBancoCentral {

	public Optional<Cotacao> buscarCotacao(String moeda, String dataCotacao);
}
