package cl.duoc.mantentesano.model;

public abstract class EvaluacionCorporal implements Evaluable {
    private final String codigo;
    private Cliente cliente;
    private double pesoActual;
    private double estatura;
    private String estado;

    public EvaluacionCorporal(String codigo, Cliente cliente, double pesoActual, double estatura) {
        if (codigo == null || !codigo.matches("MC-[0-9]{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato MC-0000.");
        }
        this.codigo = codigo;
        setCliente(cliente);
        setPesoActual(pesoActual);
        setEstatura(estatura);
        this.estado = "Pendiente";
    }

    public String getCodigo() { return codigo; }
    public Cliente getCliente() { return cliente; }
    public double getPesoActual() { return pesoActual; }
    public double getEstatura() { return estatura; }
    public String getEstado() { return estado; }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Seleccione un cliente.");
        }
        this.cliente = cliente;
    }

    public void setPesoActual(double pesoActual) {
        if (!Double.isFinite(pesoActual) || pesoActual < 30 || pesoActual > 300) {
            throw new IllegalArgumentException("El peso debe estar entre 30 y 300 kg.");
        }
        this.pesoActual = pesoActual;
    }

    public void setEstatura(double estatura) {
        if (!Double.isFinite(estatura) || estatura < 100 || estatura > 230) {
            throw new IllegalArgumentException("La estatura debe estar entre 100 y 230 cm.");
        }
        this.estatura = estatura;
    }

    public void setEstado(String estado) {
        if (!"Pendiente".equals(estado) && !"En evaluación".equals(estado) && !"Finalizada".equals(estado)) {
            throw new IllegalArgumentException("Seleccione un estado válido.");
        }
        this.estado = estado;
    }

    @Override
    public double calcularIMC() {
        double metros = estatura / 100;
        return pesoActual / (metros * metros);
    }

    public String clasificarIMC() {
        double imc = calcularIMC();
        if (imc < 18.5) {
            return "Bajo peso";
        } else if (imc < 25) {
            return "Peso normal";
        } else if (imc < 30) {
            return "Sobrepeso";
        } else {
            return "Obesidad";
        }
    }

    public abstract double calcularCosto();
    public abstract String getTipo();

    @Override
    public String toString() {
        return codigo + " - " + cliente + " - " + estado;
    }
}
