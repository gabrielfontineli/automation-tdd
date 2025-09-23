package br.ufrn.imd;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MatriculaConsolidacaoParcialTest {

    private static BigDecimal bd(double v) { return BigDecimal.valueOf(v); }

    private static Matricula novaMatriculaCom(double n1, double n2, double n3, int freq) {
        Discente discente = new Discente(); discente.setNome("Aluno"); discente.setMatricula(1);
        Docente docente = new Docente(); docente.setNome("Prof"); docente.setSiape(123);
        Disciplina disciplina = new Disciplina(); disciplina.setCodigo("IMD000"); disciplina.setNome("X");
        Turma turma = new Turma(docente, disciplina);
        Matricula m = new Matricula(discente, turma);
        m.cadastrarNota1(bd(n1));
        m.cadastrarNota2(bd(n2));
        m.cadastrarNota3(bd(n3));
        m.cadastrarFrequencia(freq);
        return m;
    }

    @ParameterizedTest(name = "APR n1={0},n2={1},n3={2},freq={3}")
    @CsvSource({
            "7.0, 8.0, 9.0, 75",
            "6.0, 6.0, 6.0, 90",
            "10.0, 10.0, 10.0, 75"
    })
    @DisplayName("Deve ficar APR quando média >= 6, freq >= 75 e sem nota < 4")
    void deveAprovarPorMedia(double n1, double n2, double n3, int freq) {
        Matricula m = novaMatriculaCom(n1,n2,n3,freq);
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.APR, m.getStatus());
    }

    @ParameterizedTest(name = "REC n1={0},n2={1},n3={2},freq={3}")
    @CsvSource({
            "3.0, 3.0, 3.0, 80",
            "5.9, 5.9, 5.9, 75",
            "8.0, 2.0, 8.0, 90",
            "6.0, 3.9, 8.0, 80"
    })
    @DisplayName("Deve ficar REC quando média em [3,6) e freq >= 75, ou média >= 6 com nota < 4")
    void deveFicarEmRecuperacao(double n1, double n2, double n3, int freq) {
        Matricula m = novaMatriculaCom(n1,n2,n3,freq);
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.REC, m.getStatus());
    }

    @ParameterizedTest(name = "REP n1={0},n2={1},n3={2},freq={3}")
    @CsvSource({
            "2.9, 2.9, 2.9, 75",
            "0.0, 3.0, 2.0, 100"
    })
    @DisplayName("Deve ficar REP quando média < 3 e freq >= 75")
    void deveReprovarPorMedia(double n1, double n2, double n3, int freq) {
        Matricula m = novaMatriculaCom(n1,n2,n3,freq);
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.REP, m.getStatus());
    }

    @ParameterizedTest(name = "REPF n1={0},n2={1},n3={2},freq={3}")
    @CsvSource({
            "8.0, 8.0, 8.0, 74",
            "5.0, 5.0, 5.0, 10",
            "3.1, 3.1, 3.1, 0"
    })
    @DisplayName("Deve ficar REPF quando freq < 75 e média >= 3")
    void deveReprovarPorFaltas(double n1, double n2, double n3, int freq) {
        Matricula m = novaMatriculaCom(n1,n2,n3,freq);
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.REPF, m.getStatus());
    }

    @ParameterizedTest(name = "REPMF n1={0},n2={1},n3={2},freq={3}")
    @CsvSource({
            "2.0, 2.0, 2.0, 74",
            "1.0, 3.0, 2.0, 10"
    })
    @DisplayName("Deve ficar REPMF quando freq < 75 e média < 3")
    void deveReprovarPorMediaEFaltas(double n1, double n2, double n3, int freq) {
        Matricula m = novaMatriculaCom(n1,n2,n3,freq);
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.REPMF, m.getStatus());
    }
    @ParameterizedTest
    @CsvSource("4.0, 6.0, 8.0, 75") // média = 6.0, contém nota = 4.0 (limite)
    @DisplayName("APR permite nota exatamente 4.0 se média>=6 e freq>=75")
    void aprPermiteNotaQuatro(double n1, double n2, double n3, int freq) {
        Matricula m = MatriculaConsolidacaoParcialTest.novaMatriculaCom(n1,n2,n3,freq);
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.APR, m.getStatus());
    }

    @ParameterizedTest
    @CsvSource("10.0, 10.0, 10.0, 100") // limite superior de frequência
    @DisplayName("Frequência 100 é válida")
    void frequenciaCemValida(double n1, double n2, double n3, int freq) {
        Matricula m = MatriculaConsolidacaoParcialTest.novaMatriculaCom(n1,n2,n3,freq);
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.APR, m.getStatus());
    }
    @Test
    @DisplayName("Deve lançar IllegalStateException se consolidar sem todas as entradas")
    void consolidarSemDadosLanca() {
        Discente disc = new Discente(); disc.setNome("Aluno"); disc.setMatricula(1);
        Docente  prof = new Docente();  prof.setNome("Prof");  prof.setSiape(123);
        Disciplina d  = new Disciplina(); d.setCodigo("IMD000"); d.setNome("X");
        Turma t = new Turma(prof, d);
        Matricula m = new Matricula(disc, t); // sem notas/frequência

        Assertions.assertThrows(IllegalStateException.class, m::consolidarParcialmente);
    }
}