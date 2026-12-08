package br.com.dio.desafio.infrastructure.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import br.com.dio.desafio.domain.Operacao;
import br.com.dio.desafio.domain.TransacaoFinanceira;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransacoesFinanceirasEntity {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private BigDecimal valor;
	private LocalDate data;
	private LocalTime hora;
	
    @Enumerated(EnumType.STRING)
    private Operacao operacao;
	
    public static TransacoesFinanceirasEntity from(TransacaoFinanceira transacao) {
        return new TransacoesFinanceirasEntity(
        		transacao.getId(),
        		transacao.getValor(),
        		transacao.getData(),
        		transacao.getHora(),
        		transacao.getOperacao());
    }

    public TransacaoFinanceira toDomain() {
        return new TransacaoFinanceira(
                this.id,
                this.valor,
                this.data,
                this.hora,
                this.operacao
        );
    }
}
