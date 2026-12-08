package br.com.dio.desafio.infrastructure.http.response.cotacao;

import java.math.BigDecimal;

import br.com.dio.desafio.domain.Moeda;

public record Saldo(Integer id, BigDecimal saldo, Moeda tipoMoeda) {

}
