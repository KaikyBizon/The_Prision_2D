public class SistemaRotina {

    private double minutosPassados = 0;

    private final int HORA_INICIAL = 7;

    private static final double MINUTOS_POR_SEGUNDO_REAL = 3.0;

    public double atualizar(double tempoReal) {

        double minutosJogo =
                tempoReal * MINUTOS_POR_SEGUNDO_REAL;

        minutosPassados += minutosJogo;

        return minutosJogo;
    }

    // Retorna os minutos transcorridos no dia atual
    public int getMinutosDoDia() {

        int minutosTotais = HORA_INICIAL * 60
                + (int) minutosPassados;

        return minutosTotais % 1440;
    }

    public int getHora() {
        return getMinutosDoDia() / 60;
    }

    public int getMinuto() {
        return getMinutosDoDia() % 60;
    }

    public String getHorarioFormatado() {

        return String.format(
                "%02d:%02d",
                getHora(),
                getMinuto()
        );
    }

    // Verifica se o horário está dentro de um intervalo
    public boolean estaNoIntervalo(
            int horaInicio,
            int minutoInicio,
            int horaFim,
            int minutoFim) {

        int agora = getMinutosDoDia();

        int inicio = horaInicio * 60 + minutoInicio;
        int fim = horaFim * 60 + minutoFim;

        if (inicio < fim) {
            return agora >= inicio && agora < fim;
        }

        // Intervalos que passam pela meia-noite
        return agora >= inicio || agora < fim;
    }
}