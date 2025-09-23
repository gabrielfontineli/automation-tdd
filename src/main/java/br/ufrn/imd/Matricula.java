package br.ufrn.imd;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Matricula {
	private static final int    MIN_FREQ                = 75;
	private static final double LIM_MEDIA_APROVACAO     = 6.0;
	private static final double LIM_MEDIA_REPROVACAO    = 3.0;
	private static final double LIM_NOTA_INDIVIDUAL_MIN = 4.0;

	private final Discente discente;
	
	private final Turma turma;
	
	private BigDecimal nota1;

	private BigDecimal nota2;

	private BigDecimal nota3;

	private Integer frequencia;
	
	private StatusAprovacao status;

	Matricula(Discente discente, Turma turma) {
		this.discente = discente;
		this.turma = turma;
	}

	public BigDecimal getNota1() {
		return nota1;
	}

	public void cadastrarNota1(BigDecimal nota1) {
		if (nota1 == null || nota1.compareTo(BigDecimal.ZERO) < 0 || nota1.compareTo(BigDecimal.TEN) > 0) {
			throw new IllegalArgumentException("Notas devem estar no intervalo [0,10].");
		}
		this.nota1 = nota1;
	}

	public BigDecimal getNota2() {
		return nota2;
	}

	public void cadastrarNota2(BigDecimal nota2) {
		if (nota2 == null || nota2.compareTo(BigDecimal.ZERO) < 0 || nota2.compareTo(BigDecimal.TEN) > 0) {
			throw new IllegalArgumentException("Notas devem estar no intervalo [0,10].");
		}
		this.nota2 = nota2;
	}

	public BigDecimal getNota3() {
		return nota3;
	}

	public void cadastrarNota3(BigDecimal nota3) {
		if (nota3 == null || nota3.compareTo(BigDecimal.ZERO) < 0 || nota3.compareTo(BigDecimal.TEN) > 0) {
			throw new IllegalArgumentException("Notas devem estar no intervalo [0,10].");
		}
		this.nota3 = nota3;
	}


	public Integer getFrequencia() {
		return frequencia;
	}

	public void cadastrarFrequencia(Integer frequencia) {
		if (frequencia == null || frequencia < 0 || frequencia > 100) {
			throw new IllegalArgumentException("Frequência deve estar no intervalo [0,100].");
		}
		this.frequencia = frequencia;
	}

	public Discente getDiscente() {
		return discente;
	}

	public Turma getTurma() {
		return turma;
	}

	public void consolidarParcialmente() {
		if (nota1 == null || nota2 == null || nota3 == null || frequencia == null) {
			throw new IllegalStateException("Notas (1..3) e frequência devem estar cadastradas.");
		}

		final BigDecimal BD_ZERO               = BigDecimal.ZERO;
		final BigDecimal BD_DEZ                = BigDecimal.TEN;
		final BigDecimal BD_MEDIA_REPROVACAO   = BigDecimal.valueOf(LIM_MEDIA_REPROVACAO);   // 3.0
		final BigDecimal BD_NOTA_MINIMA        = BigDecimal.valueOf(LIM_NOTA_INDIVIDUAL_MIN); // 4.0
		final BigDecimal BD_MEDIA_APROVACAO    = BigDecimal.valueOf(LIM_MEDIA_APROVACAO);     // 6.0

		if (nota1.compareTo(BD_ZERO) < 0 || nota1.compareTo(BD_DEZ) > 0
				|| nota2.compareTo(BD_ZERO) < 0 || nota2.compareTo(BD_DEZ) > 0
				|| nota3.compareTo(BD_ZERO) < 0 || nota3.compareTo(BD_DEZ) > 0) {
			throw new IllegalArgumentException("Notas devem estar no intervalo [0,10].");
		}
		if (frequencia < 0 || frequencia > 100) {
			throw new IllegalArgumentException("Frequência deve estar no intervalo [0,100].");
		}

		final BigDecimal media = nota1.add(nota2).add(nota3)
				.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);

		final boolean abaixoFrequenciaMinima         = frequencia < MIN_FREQ;        // < 75
		final boolean mediaAbaixoLimiteReprovacao    = media.compareTo(BD_MEDIA_REPROVACAO) < 0; // < 3.0
		final boolean mediaAtingeLimiteAprovacao     = media.compareTo(BD_MEDIA_APROVACAO) >= 0; // ≥ 6.0
		final boolean possuiNotaIndividualInsuficiente =
				nota1.compareTo(BD_NOTA_MINIMA) < 0
						|| nota2.compareTo(BD_NOTA_MINIMA) < 0
						|| nota3.compareTo(BD_NOTA_MINIMA) < 0;

		if (abaixoFrequenciaMinima && mediaAbaixoLimiteReprovacao) {
			setStatus(StatusAprovacao.REPMF); // reprovação por média e faltas
			return;
		}
		if (abaixoFrequenciaMinima) {
			setStatus(StatusAprovacao.REPF);  // reprovação por faltas
			return;
		}
		if (mediaAbaixoLimiteReprovacao) {
			setStatus(StatusAprovacao.REP);   // reprovação por média (com frequência ok)
			return;
		}
		if (mediaAtingeLimiteAprovacao && !possuiNotaIndividualInsuficiente) {
			setStatus(StatusAprovacao.APR);   // aprovado
			return;
		}
		setStatus(StatusAprovacao.REC);       // recuperação
	}

	public StatusAprovacao getStatus() {
		return status;
	}

	private void setStatus(StatusAprovacao status) {
		this.status = status;
	}
}