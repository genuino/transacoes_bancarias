package br.com.dio.desafio.domain;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class Util {

	public static String formatarMoeda(double valor) {
		
		NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));
		String formatado = moeda.format(valor);
		
		return formatado;
	}

	public static String formatarDataBr(String dataBancoCentral) {
		
		DateTimeFormatter entrada = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		DateTimeFormatter saida   = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

		/* O formato do banco central segue o padrão yyyy-MM-dd HH:mm:ss.SSSSS, 
		 * sendo a parte de milisegundo variável.
		 * Então Formato a variável do dataBancoCentral até os segundos. 
		 * */
		String formatado = LocalDateTime.parse(
				dataBancoCentral.subSequence(0, dataBancoCentral.lastIndexOf(":") + 3), entrada).
				format(saida);
		
		return formatado;
	}
	
	public static LocalDate formatarStringLocalaDate(String texto, String pattern) {
		
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
		LocalDate data = LocalDate.parse(texto, formatter);
		
		return data;
	}
	
	public static String formatarDataBr(LocalDate data, String formato) {
		
		DateTimeFormatter saida = DateTimeFormatter.ofPattern(formato);
		
		String formatado = data.format(saida);
		
		return formatado;
	}
	
	public static boolean isDiaUtil(LocalDate data) {
        return isDiaUtil(data, Feriados.nacionais(data.getYear()));
    }

    public static boolean isDiaUtil(LocalDate data, Set<LocalDate> feriados) {
        DayOfWeek dia = data.getDayOfWeek();
        boolean fimDeSemana = dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY;
        return !fimDeSemana && !feriados.contains(data);
    }

    public static LocalDate anteriorDiaUtil(LocalDate data) {
        
    	while (!isDiaUtil(data)) {
    		data = data.minusDays(1);
        }
        return data;
    }

    public static class Feriados {

        private Feriados() {
        }

        public static Set<LocalDate> nacionais(int ano) {
            Set<LocalDate> f = new HashSet<>();

            // Fixos
            f.add(LocalDate.of(ano, 1, 1));    // Confraternização Universal
            f.add(LocalDate.of(ano, 4, 21));   // Tiradentes
            f.add(LocalDate.of(ano, 5, 1));    // Dia do Trabalho
            f.add(LocalDate.of(ano, 9, 7));    // Independência
            f.add(LocalDate.of(ano, 10, 12));  // Nossa Senhora Aparecida
            f.add(LocalDate.of(ano, 11, 2));   // Finados
            f.add(LocalDate.of(ano, 11, 15));  // Proclamação da República
            f.add(LocalDate.of(ano, 12, 25));  // Natal

            if (ano >= 2024) {
                f.add(LocalDate.of(ano, 11, 20)); // Consciência Negra
            }

            // Móveis (baseados na Páscoa)
            LocalDate pascoa = calcularPascoa(ano);
            f.add(pascoa.minusDays(48)); // Segunda de Carnaval (ponto facultativo)
            f.add(pascoa.minusDays(47)); // Terça de Carnaval (ponto facultativo)
            f.add(pascoa.minusDays(2));  // Sexta-feira Santa
            f.add(pascoa.plusDays(60));  // Corpus Christi (ponto facultativo)

            return f;
        }

        // Algoritmo de Meeus/Jones/Butcher
        public static LocalDate calcularPascoa(int ano) {
            int a = ano % 19;
            int b = ano / 100;
            int c = ano % 100;
            int d = b / 4;
            int e = b % 4;
            int f = (b + 8) / 25;
            int g = (b - f + 1) / 3;
            int h = (19 * a + b - d - g + 15) % 30;
            int i = c / 4;
            int k = c % 4;
            int l = (32 + 2 * e + 2 * i - h - k) % 7;
            int m = (a + 11 * h + 22 * l) / 451;
            int mes = (h + l - 7 * m + 114) / 31;
            int dia = ((h + l - 7 * m + 114) % 31) + 1;
            return LocalDate.of(ano, mes, dia);
        }
    }
    
    public static BigDecimal tratarSaldoMoedas(Moeda moeda, CotacoesBancoCentral cotacoesBancoCentral) {
		
		if(!moeda.equals(Moeda.REAL)) {
			
			String moedaBC = switch (moeda) {
			
			case Moeda.DOLAR -> "USD";
			case Moeda.EURO -> "EUR";
			case Moeda.IENE -> "JPY";
			default ->
				throw new IllegalArgumentException("Unexpected value: " + moeda);
			};
			
			LocalDate diaUtil = Util.anteriorDiaUtil(LocalDate.now());
			
			var cotacaoOpt = cotacoesBancoCentral.buscarCotacao(
				moedaBC, Util.formatarDataBr(diaUtil, "MM-dd-yyyy"));
			
			double valorRealCotacao = cotacaoOpt.get().getCotacaoVenda();
			
			return BigDecimal.valueOf(valorRealCotacao);
			
		} else {
		
			return BigDecimal.ONE;
		}
	
	}
}
