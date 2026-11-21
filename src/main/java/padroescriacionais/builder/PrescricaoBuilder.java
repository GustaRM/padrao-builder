package padroescriacionais.builder;

import java.util.ArrayList;
import java.util.List;

/**
 * Builder: monta a Prescricao passo a passo (interface fluente)
 * e só a entrega em build(), depois de validar todas as regras.
 */
public class PrescricaoBuilder {

    public static final int VALIDADE_PADRAO = 30;
    public static final int VALIDADE_MAXIMA_CONTROLE = 30;

    private String paciente;
    private String medico;
    private String crm;
    private final List<Medicamento> medicamentos = new ArrayList<>();
    private String observacoes;
    private int validadeDias = VALIDADE_PADRAO;
    private boolean controleEspecial;

    public PrescricaoBuilder paraPaciente(String paciente) {
        this.paciente = paciente;
        return this;
    }

    public PrescricaoBuilder prescritaPor(String medico, String crm) {
        this.medico = medico;
        this.crm = crm;
        return this;
    }

    public PrescricaoBuilder adicionarMedicamento(String nome, String dosagem, String posologia) {
        medicamentos.add(new Medicamento(nome, dosagem, posologia));
        return this;
    }

    public PrescricaoBuilder comObservacoes(String observacoes) {
        this.observacoes = observacoes;
        return this;
    }

    public PrescricaoBuilder comValidadeDias(int validadeDias) {
        this.validadeDias = validadeDias;
        return this;
    }

    public PrescricaoBuilder deControleEspecial() {
        this.controleEspecial = true;
        return this;
    }

    public Prescricao build() {
        if (paciente == null || paciente.trim().isEmpty()) {
            throw new IllegalStateException("Paciente é obrigatório");
        }
        if (medico == null || medico.trim().isEmpty()) {
            throw new IllegalStateException("Médico é obrigatório");
        }
        if (crm == null || !crm.matches("CRM/[A-Z]{2} \\d{4,6}")) {
            throw new IllegalStateException("CRM inválido: " + crm);
        }
        if (medicamentos.isEmpty()) {
            throw new IllegalStateException("A prescrição deve ter ao menos um medicamento");
        }
        if (validadeDias <= 0) {
            throw new IllegalStateException("Validade deve ser positiva");
        }
        if (controleEspecial && validadeDias > VALIDADE_MAXIMA_CONTROLE) {
            throw new IllegalStateException("Receita de controle especial vale no máximo 30 dias");
        }
        return new Prescricao(paciente, medico, crm, medicamentos, observacoes, validadeDias, controleEspecial);
    }
}
