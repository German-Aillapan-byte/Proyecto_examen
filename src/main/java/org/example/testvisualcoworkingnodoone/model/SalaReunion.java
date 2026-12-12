package org.example.testvisualcoworkingnodoone.model;

public class SalaReunion extends ContratoEspacio {

    private int horasReunion;

    private boolean servicioCafe;

    //Constructores de sala reunion

    public SalaReunion() {}

    public SalaReunion(int horasReunion, boolean servicioCafe) {
        setHorasReunion(horasReunion);
        setServicioCafe(servicioCafe);
    }

    public SalaReunion(String idContrato, int fechaInicio, int piso, boolean facturaEmpresa, Cliente cliente, int horasReunion, boolean servicioCafe) {
        super(idContrato, fechaInicio, piso, facturaEmpresa, cliente);
        setHorasReunion(horasReunion);
        setServicioCafe(servicioCafe);
    }

    //Setters y getters que permitan guardar como validar

    public int getHorasReunion() {
        return horasReunion;
    }

    //Se valida las horas con el tiempo estimado predeterminado y que no se rompa colocando numeros no correspondientes
    public void setHorasReunion(int horasReunion) {
        if (horasReunion < 1 || horasReunion > 10) {
            throw new IllegalArgumentException("Error campo Hora de reunion : no se puede colocar un número menor o mayor de 1 a 10.");
        }
        this.horasReunion = horasReunion;
    }

    //Validamos que no se coloquen letras dentro del texto
    public void setHorasReunionDesdeTexto(String textoHoras) {
        if (textoHoras == null || textoHoras.trim().isEmpty()) {
            throw new IllegalArgumentException("Error campo Hora de reunion : no se puede escribir letras.");
        }
        try {
            int valor = Integer.parseInt(textoHoras.trim());
            setHorasReunion(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Error campo Hora de reunion : no se puede escribir letras.");
        }
    }

    public boolean isServicioCafe() {
        return servicioCafe;
    }

    public void setServicioCafe(boolean servicioCafe) {
        this.servicioCafe = servicioCafe;
    }

    //Calcula el cobro mediante una sunma acumulada
    @Override
    public int calcularValor() {
        int total = horasReunion * 15000;
        if (servicioCafe) {
            total += horasReunion * 2500;
        }
        return total;
    }


}