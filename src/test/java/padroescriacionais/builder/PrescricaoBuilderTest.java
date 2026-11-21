package padroescriacionais.builder;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrescricaoBuilderTest {

    private PrescricaoBuilder basico() {
        return new PrescricaoBuilder()
                .paraPaciente("Maria Silva")
                .prescritaPor("Dra. Helena Costa", "CRM/MG 52341")
                .adicionarMedicamento("Amoxicilina", "500 mg", "1 cápsula de 8 em 8 horas por 7 dias");
    }

    @Test
    void deveConstruirPrescricaoComCamposObrigatorios() {
        Prescricao p = basico().build();
        assertEquals("Maria Silva", p.getPaciente());
        assertEquals("Dra. Helena Costa", p.getMedico());
        assertEquals("CRM/MG 52341", p.getCrm());
        assertEquals(1, p.getMedicamentos().size());
        assertNull(p.getObservacoes());
        assertFalse(p.isControleEspecial());
    }

    @Test
    void deveUsarValidadePadraoDe30Dias() {
        assertEquals(30, basico().build().getValidadeDias());
    }

    @Test
    void deveConstruirPrescricaoCompleta() {
        Prescricao p = basico()
                .adicionarMedicamento("Dipirona", "500 mg", "1 comprimido se dor ou febre")
                .comObservacoes("Tomar após as refeições")
                .comValidadeDias(10)
                .build();
        assertEquals(2, p.getMedicamentos().size());
        assertEquals("Dipirona", p.getMedicamentos().get(1).getNome());
        assertEquals("Tomar após as refeições", p.getObservacoes());
        assertEquals(10, p.getValidadeDias());
    }

    @Test
    void deveEmitirReceitaFormatada() {
        Prescricao p = basico().comObservacoes("Tomar após as refeições").comValidadeDias(10).build();
        String esperado = "RECEITUÁRIO\n"
                + "Paciente: Maria Silva\n"
                + "1. Amoxicilina 500 mg - 1 cápsula de 8 em 8 horas por 7 dias\n"
                + "Obs.: Tomar após as refeições\n"
                + "Validade: 10 dias\n"
                + "Médico: Dra. Helena Costa - CRM/MG 52341";
        assertEquals(esperado, p.emitir());
    }

    @Test
    void deveEmitirReceitaDeControleEspecial() {
        Prescricao p = new PrescricaoBuilder()
                .paraPaciente("João Souza")
                .prescritaPor("Dr. Paulo Lima", "CRM/SP 123456")
                .adicionarMedicamento("Clonazepam", "2 mg", "1 comprimido à noite")
                .deControleEspecial()
                .build();
        assertTrue(p.isControleEspecial());
        assertTrue(p.emitir().startsWith("RECEITUÁRIO DE CONTROLE ESPECIAL\n"));
    }

    @Test
    void deveExigirPaciente() {
        PrescricaoBuilder b = new PrescricaoBuilder()
                .prescritaPor("Dra. Helena Costa", "CRM/MG 52341")
                .adicionarMedicamento("Amoxicilina", "500 mg", "8/8h");
        IllegalStateException e = assertThrows(IllegalStateException.class, b::build);
        assertEquals("Paciente é obrigatório", e.getMessage());
    }

    @Test
    void deveExigirMedico() {
        PrescricaoBuilder b = new PrescricaoBuilder()
                .paraPaciente("Maria")
                .adicionarMedicamento("Amoxicilina", "500 mg", "8/8h");
        IllegalStateException e = assertThrows(IllegalStateException.class, b::build);
        assertEquals("Médico é obrigatório", e.getMessage());
    }

    @Test
    void deveValidarFormatoDoCrm() {
        PrescricaoBuilder b = basico().prescritaPor("Dra. Helena Costa", "52341");
        IllegalStateException e = assertThrows(IllegalStateException.class, b::build);
        assertEquals("CRM inválido: 52341", e.getMessage());
    }

    @Test
    void deveExigirAoMenosUmMedicamento() {
        PrescricaoBuilder b = new PrescricaoBuilder()
                .paraPaciente("Maria")
                .prescritaPor("Dra. Helena Costa", "CRM/MG 52341");
        IllegalStateException e = assertThrows(IllegalStateException.class, b::build);
        assertEquals("A prescrição deve ter ao menos um medicamento", e.getMessage());
    }

    @Test
    void naoDeveAceitarValidadeZeroOuNegativa() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> basico().comValidadeDias(0).build());
        assertEquals("Validade deve ser positiva", e.getMessage());
    }

    @Test
    void controleEspecialDeveLimitarValidadeA30Dias() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> basico().deControleEspecial().comValidadeDias(60).build());
        assertEquals("Receita de controle especial vale no máximo 30 dias", e.getMessage());
        assertDoesNotThrow(() -> basico().comValidadeDias(60).build());
    }

    @Test
    void listaDeMedicamentosDaPrescricaoDeveSerImutavel() {
        Prescricao p = basico().build();
        assertThrows(UnsupportedOperationException.class,
                () -> p.getMedicamentos().add(new Medicamento("X", "1 mg", "1x")));
    }

    @Test
    void alterarBuilderDepoisDoBuildNaoAfetaPrescricaoJaCriada() {
        PrescricaoBuilder b = basico();
        Prescricao primeira = b.build();
        b.adicionarMedicamento("Dipirona", "500 mg", "se dor");
        Prescricao segunda = b.build();
        assertEquals(1, primeira.getMedicamentos().size());
        assertEquals(2, segunda.getMedicamentos().size());
    }
}
