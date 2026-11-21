package padroescriacionais.builder;

public class Main {

    public static void main(String[] args) {
        Prescricao receita = new PrescricaoBuilder()
                .paraPaciente("Maria Silva")
                .prescritaPor("Dra. Helena Costa", "CRM/MG 52341")
                .adicionarMedicamento("Amoxicilina", "500 mg", "1 cápsula de 8 em 8 horas por 7 dias")
                .adicionarMedicamento("Dipirona", "500 mg", "1 comprimido se dor ou febre")
                .comObservacoes("Tomar após as refeições")
                .comValidadeDias(10)
                .build();

        System.out.println(receita.emitir());
    }
}
