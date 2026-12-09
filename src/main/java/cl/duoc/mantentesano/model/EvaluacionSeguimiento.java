package cl.duoc.mantentesano.model;

public class EvaluacionSeguimiento extends EvaluacionCorporal {
    private double pesoAnterior;
    private int cantidadControles;

    public EvaluacionSeguimiento(String codigo, Cliente cliente, double pesoActual, double estatura,
                                 double pesoAnterior, int cantidadControles) {
        super(codigo, cliente, pesoActual, estatura);
        setPesoAnterior(pesoAnterior);
        setCantidadControles(cantidadControles);
    }

    public double getPesoAnterior() { return pesoAnterior; }
    public int getCantidadControles() { return cantidadControles; }

    public void setPesoAnterior(double pesoAnterior) {
        if (!Double.isFinite(pesoAnterior) || pesoAnterior < 30 || pesoAnterior > 300) {
            throw new IllegalArgumentException("El peso anterior debe estar entre 30 y 300 kg.");
        }
        this.pesoAnterior = pesoAnterior;
    }

    public void setCantidadControles(int cantidadControles) {
        if (cantidadControles < 1 || cantidadControles > 6) {
            throw new IllegalArgumentException("La cantidad de controles debe estar entre 1 y 6.");
        }
        this.cantidadControles = cantidadControles;
    }

    @Override
    public double calcularCosto() {
        return 5000 * cantidadControles;
    }

    @Override
    public String getTipo() { return "Seguimiento"; }

    @Override
    public String toString() {
        return super.toString() + " - Peso anterior: " + pesoAnterior + " - Controles: " + cantidadControles;
    }
}
