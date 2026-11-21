package padroescriacionais.builder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Product: receita médica imutável. O construtor é package-private,
 * portanto só o PrescricaoBuilder consegue criá-la (sempre válida).
 */
public class Prescricao {

    private final String paciente;
    private final String medico;
    private final String crm;
    private final List<Medicamento> medicamentos;
    private final String observacoes;
    private final int validadeDias;
    private final boolean controleEspecial;

    Prescricao(String paciente, String medico, String crm, List<Medicamento> medicamentos,
               String observacoes, int validadeDias, boolean controleEspecial) {
        this.paciente = paciente;
        this.medico = medico;
        this.crm = crm;
        this.medicamentos = Collections.unmodifiableList(new ArrayList<>(medicamentos));
        this.observacoes = observacoes;
        this.validadeDias = validadeDias;
        this.controleEspecial = controleEspecial;
    }

    public String getPaciente() {
        return paciente;
    }

    public String getMedico() {
        return medico;
    }

    public String getCrm() {
        return crm;
    }

    public List<Medicamento> getMedicamentos() {
        return medicamentos;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public int getValidadeDias() {
        return validadeDias;
    }

    public boolean isControleEspecial() {
        return controleEspecial;
    }

    public String emitir() {
        StringBuilder sb = new StringBuilder();
        sb.append(controleEspecial ? "RECEITUÁRIO DE CONTROLE ESPECIAL" : "RECEITUÁRIO").append("\n");
        sb.append("Paciente: ").append(paciente).append("\n");
        for (int i = 0; i < medicamentos.size(); i++) {
            sb.append(i + 1).append(". ").append(medicamentos.get(i)).append("\n");
        }
        if (observacoes != null) {
            sb.append("Obs.: ").append(observacoes).append("\n");
        }
        sb.append("Validade: ").append(validadeDias).append(" dias\n");
        sb.append("Médico: ").append(medico).append(" - ").append(crm);
        return sb.toString();
    }
}
