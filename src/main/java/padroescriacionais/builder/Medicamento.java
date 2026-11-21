package padroescriacionais.builder;

public class Medicamento {

    private final String nome;
    private final String dosagem;
    private final String posologia;

    public Medicamento(String nome, String dosagem, String posologia) {
        this.nome = nome;
        this.dosagem = dosagem;
        this.posologia = posologia;
    }

    public String getNome() {
        return nome;
    }

    public String getDosagem() {
        return dosagem;
    }

    public String getPosologia() {
        return posologia;
    }

    @Override
    public String toString() {
        return nome + " " + dosagem + " - " + posologia;
    }
}
