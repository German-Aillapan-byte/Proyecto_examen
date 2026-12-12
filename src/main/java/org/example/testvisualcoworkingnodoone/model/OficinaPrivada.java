package org.example.testvisualcoworkingnodoone.model;

public class OficinaPrivada extends ContratoEspacio implements FacturableMensualmente {

    //Colocamos los datos de la oficina

    private int porPersona;

    private int incluidasAlMes;

    //Creamos el constructor

    public OficinaPrivada() {
    }

    public OficinaPrivada(String idContrato, int fechaInicio, int piso, boolean facturaEmpresa, Cliente cliente, int porPersona, int incluidasAlMes) {
        super(idContrato, fechaInicio, piso, facturaEmpresa, cliente);
        setPorPersona(porPersona);
        setIncluidasAlMes(incluidasAlMes);
    }

    //Getters y setters

    public int getPorPersona() {
        return porPersona;
    }

    //Validamos que los campos sean correctos
    public void setPorPersona(int porPersona) {
        if (porPersona < 1 || porPersona > 10) {
            throw new IllegalArgumentException("Error en campo por persona : No se puede colocar un número menor o mayor de 1 a 10.");
        }
        this.porPersona = porPersona;
    }

    //Validamos que no se coloque letras dentro del texto
    public void setPorPersonaDesdeTexto(String textoPersonas) {
        if (textoPersonas == null || textoPersonas.trim().isEmpty()) {
            throw new IllegalArgumentException("Error en campo por persona : No se puede escribir letras.");
        }
        try {
            int valor = Integer.parseInt(textoPersonas.trim());
            setPorPersona(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Error en campo por persona : No se puede escribir letras.");
        }
    }

    public int getIncluidasAlMes() {
        return incluidasAlMes;
    }

    //Validamos que los campos sean correctos
    public void setIncluidasAlMes(int incluidasAlMes) {
        if (incluidasAlMes < 0 || incluidasAlMes > 20) {
            throw new IllegalArgumentException("Error en campo Incluida al mes : No se puede colocar un número menor o mayor de 0 a 20.");
        }
        this.incluidasAlMes = incluidasAlMes;
    }

    //Validamos que no se coloque letras dentro del texto
    public void setIncluidasAlMesDesdeTexto(String textoHorasIncluidas) {
        if (textoHorasIncluidas == null || textoHorasIncluidas.trim().isEmpty()) {
            throw new IllegalArgumentException("Error campo Incluida al mes : No se puede escribir letras.");
        }
        try {
            int valor = Integer.parseInt(textoHorasIncluidas.trim());
            setIncluidasAlMes(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Error campo Incluida al mes : no se puede escribir letras.");
        }
    }

    //Calcula el cobro mediante una sunma acumulada}
    @Override
    public int calcularValor() {
        int total = porPersona * 120000;
        total += incluidasAlMes * 6000;
        return total;
    }

    //Coloca la fecha de facturacion
    @Override
    public int diaFacturacion() {
        return getFechaInicio() % 100;
    }
}