package org.example.testvisualcoworkingnodoone.model;

public class PuestoFlexible extends ContratoEspacio implements FacturableMensualmente {

    //Aca calcularemos el dia a mes y por uso de casillero
    private int diaAlMes;

    private boolean casillero;

    //Los contructores

    public PuestoFlexible() {
    }

    public PuestoFlexible(int diaAlMes, boolean casillero) {
        setDiaAlMes(diaAlMes);
        setCasillero(casillero);
    }

    //Los getters y setters

    public int getDiaAlMes() {
        return diaAlMes;
    }

    //Se valida para calcular el dia
    public void setDiaAlMes(int diaAlMes) {
        if (diaAlMes < 1 || diaAlMes > 22) {
            throw new IllegalArgumentException("Error campo Dia al mes: No se puede colocar un número menor o mayor de 1 a 22.");
        }
        this.diaAlMes = diaAlMes;
    }

    //Validamos que no se coloque letras dentro del texto
    public void setDiaAlMesDesdeTexto(String textoDias) {
        if (textoDias == null || textoDias.trim().isEmpty()) {
            throw new IllegalArgumentException("Error campo Dia al mes : No se puede escribir letras.");
        }
        try {
            int valor = Integer.parseInt(textoDias.trim());
            setDiaAlMes(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Error campo Dia al mes : no se puede escribir letras.");
        }
    }

    //Revisamos los booleanos

    public boolean isCasillero() {
        return casillero;
    }

    public void setCasillero(boolean casillero) {
        this.casillero = casillero;
    }

    //Calcula el cobro mediante una sunma acumulada
    @Override
    public int calcularValor() {
        int total = diaAlMes * 7000;
        if (casillero) {
            total += diaAlMes * 8000;
        }
        return total;
    }

    //Coloca la fecha de facturacion
    @Override
    public int diaFacturacion() {
        return getFechaInicio() % 100;
    }
}