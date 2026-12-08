package br.com.dio.desafio.infrastructure.http.response.cotacao;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CotacaoResponse(
    @JsonProperty("value") List<CotacaoDto> value
) {
    public record CotacaoDto(
        @JsonProperty("cotacaoCompra") double cotacaoCompra,
        @JsonProperty("cotacaoVenda") double cotacaoVenda,
        @JsonProperty("dataHoraCotacao") String dataHoraCotacao,
        @JsonProperty("tipoBoletim") String tipoBoletim
    ) {}
}
