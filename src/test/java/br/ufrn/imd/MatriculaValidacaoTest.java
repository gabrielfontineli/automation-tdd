package br.ufrn.imd;

import static org.junit.jupiter.api.Assertions.assertThrows;
import java.math.BigDecimal;
import org.junit.jupiter.api.*;

class MatriculaValidacaoTest {

    private Matricula novaMatriculaVazia() {
        Discente discente = new Discente(); discente.setNome("Aluno"); discente.setMatricula(1);
        Docente docente = new Docente(); docente.setNome("Prof"); docente.setSiape(123);
        Disciplina disciplina = new Disciplina(); disciplina.setCodigo("IMD000"); disciplina.setNome("X");
        Turma turma = new Turma(docente, disciplina);
        return new Matricula(discente, turma);
    }

    @Nested @DisplayName("Notas fora de [0,10]")
    class NotasInvalidas {
        @Test void nota1MenorQueZero() {
            Matricula m = novaMatriculaVazia();
            assertThrows(IllegalArgumentException.class, () -> m.cadastrarNota1(BigDecimal.valueOf(-0.1)));
        }
        @Test void nota1MaiorQueDez() {
            Matricula m = novaMatriculaVazia();
            assertThrows(IllegalArgumentException.class, () -> m.cadastrarNota1(BigDecimal.valueOf(10.1)));
        }
        @Test void nota2Invalida() {
            Matricula m = novaMatriculaVazia();
            assertThrows(IllegalArgumentException.class, () -> m.cadastrarNota2(BigDecimal.valueOf(-1)));
            assertThrows(IllegalArgumentException.class, () -> m.cadastrarNota2(BigDecimal.valueOf(11)));
        }
        @Test void nota3Invalida() {
            Matricula m = novaMatriculaVazia();
            assertThrows(IllegalArgumentException.class, () -> m.cadastrarNota3(BigDecimal.valueOf(-1)));
            assertThrows(IllegalArgumentException.class, () -> m.cadastrarNota3(BigDecimal.valueOf(11)));
        }
    }

    @Nested @DisplayName("Frequência fora de [0,100]")
    class FrequenciaInvalida {
        @Test void freqMenorQueZero() {
            Matricula m = novaMatriculaVazia();
            assertThrows(IllegalArgumentException.class, () -> m.cadastrarFrequencia(-1));
        }
        @Test void freqMaiorQueCem() {
            Matricula m = novaMatriculaVazia();
            assertThrows(IllegalArgumentException.class, () -> m.cadastrarFrequencia(101));
        }
    }
}