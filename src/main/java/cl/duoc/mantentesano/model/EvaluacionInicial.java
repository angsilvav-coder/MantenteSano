package cl.duoc.mantentesano.model;

public class EvaluacionInicial extends EvaluacionCorporal {
    private int duracionConsulta;
    private boolean incluyeInforme;

    public EvaluacionInicial(String codigo, Cliente cliente, double pesoActual, double estatura,
                             int duracionConsulta, boolean incluyeInforme) {
        super(codigo, cliente, pesoActual, estatura);
        setDuracionConsulta(duracionConsulta);
        setIncluyeInforme(incluyeInforme);
    }

    public int getDuracionConsulta() { return duracionConsulta; }
    public boolean isIncluyeInforme() { return incluyeInforme; }

    public void setDuracionConsulta(int duracionConsulta) {
        if (duracionConsulta < 15 || duracionConsulta > 60) {
            throw new IllegalArgumentException("La duración debe estar entre 15 y 60 minutos.");
        }
        this.duracionConsulta = duracionConsulta;
    }

    public void setIncluyeInforme(boolean incluyeInforme) {
        this.incluyeInforme = incluyeInforme;
    }

    @Override
    public double calcularCosto() {
        return incluyeInforme ? 10000 : 8000;
    }

    @Override
    public String getTipo() { return "Inicial"; }

    @Override
    public String toString() {
        return super.toString() + " - " + duracionConsulta + " min - Informe: " + incluyeInforme;
    }
}
