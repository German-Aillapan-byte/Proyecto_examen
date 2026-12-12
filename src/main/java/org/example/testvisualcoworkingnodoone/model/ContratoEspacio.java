package org.example.testvisualcoworkingnodoone.model;

import java.time.DateTimeException;
import java.time.LocalDate;

public abstract class ContratoEspacio {

    private String idContrato;
    private int fechaInicio;
    private int piso;
    private boolean facturaEmpresa;
    private EstadoContrato estadoContrato;
    private Cliente cliente;

    public ContratoEspacio() {
        this.estadoContrato = EstadoContrato.SOLICITADO;
    }

    public ContratoEspacio(String idContrato, int fechaInicio, int piso, boolean facturaEmpresa, Cliente cliente) {
        setIdContrato(idContrato);
        setFechaInicio(fechaInicio);
        setPiso(piso);
        setFacturaEmpresa(facturaEmpresa);
        this.estadoContrato = EstadoContrato.SOLICITADO;
        setCliente(cliente);
    }

    public String getIdContrato() {
        return idContrato;
    }

    //Usamos el lendgth para poder leer y reconocer las posiciones sin que se rompa las cosas, asi validamos de forma acertada y guiamos al que use el programa
    public void setIdContrato(String idContrato) {
        if (idContrato == null || idContrato.trim().isEmpty()) {
            throw new IllegalArgumentException("Error en Identificador piso: El ID del contrato no puede estar vacío.");
        }

        String idLimpio = idContrato.trim().toUpperCase();

        if (idLimpio.length() != 8) {
            throw new IllegalArgumentException("Error en Identificador piso: El ID debe tener exactamente 8 caracteres (ejemplo: ND2-F014).");
        }

        if (idLimpio.charAt(0) != 'N' || idLimpio.charAt(1) != 'D') {
            throw new IllegalArgumentException("Error en Identificador piso: El ID debe comenzar con ND.");
        }

        char pisoChar = idLimpio.charAt(2);
        if (pisoChar != '1' && pisoChar != '2' && pisoChar != '3' && pisoChar != '4') {
            throw new IllegalArgumentException("Error en Identificador piso: El piso en el ID debe ser un número entre 1 y 4.");
        }

        if (idLimpio.charAt(3) != '-') {
            throw new IllegalArgumentException("Error en Identificador piso: Falta el guion (-) en la cuarta posición del ID.");
        }

        char tipoChar = idLimpio.charAt(4);
        if (tipoChar != 'F' && tipoChar != 'O' && tipoChar != 'S') {
            throw new IllegalArgumentException("Error en Identificador piso: El tipo en el ID debe ser F, O o S.");
        }

        if (!Character.isDigit(idLimpio.charAt(5)) || !Character.isDigit(idLimpio.charAt(6)) || !Character.isDigit(idLimpio.charAt(7))) {
            throw new IllegalArgumentException("Error en Identificador piso: Los últimos 3 caracteres del ID deben ser números.");
        }

        this.idContrato = idLimpio;
    }

    public int getFechaInicio() {
        return fechaInicio;
    }

    //Validamos que el formato de fecha se cumpla como darle paramteros para no romper el sistema de forma correcta
    //Validamos que el formato de fecha se cumpla como darle paramteros para no romper el sistema de forma correcta
    public void setFechaInicio(int fechaInicio) {
        if (fechaInicio < 19000101 || fechaInicio > 21001231) {
            throw new IllegalArgumentException("Error en Fecha de inicio: La fecha debe tener formato AAAAMMDD válido (ejemplo: 20261207).");
        }

        int anio = fechaInicio / 10000;
        int mes = (fechaInicio / 100) % 100;
        int dia = fechaInicio % 100;

        if (anio < 1900 || anio > 2100) {
            throw new IllegalArgumentException("Error en Fecha de inicio: El año de inicio no es válido.");
        }

        if (mes < 1 || mes > 12) {
            throw new IllegalArgumentException("Error en Fecha de inicio: El mes debe estar entre 1 y 12.");
        }

        try {
            LocalDate.of(anio, mes, dia);
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("Error en Fecha de inicio: El día no corresponde al mes o año indicado.");
        }

        this.fechaInicio = fechaInicio;
    }

    //Validamos lo que contendra la informacion
    public void setFechaInicioDesdeTexto(String textoFecha) {
        if (textoFecha == null || textoFecha.trim().isEmpty()) {
            throw new IllegalArgumentException("Error en Fecha de inicio: La fecha de inicio no puede estar vacía.");
        }
        try {
            int valor = Integer.parseInt(textoFecha.trim());
            setFechaInicio(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Error en Fecha de inicio: La fecha de inicio solo puede contener números en formato AAAAMMDD.");
        }
    }

    public int getPiso() {
        return piso;
    }

    //Validamos que el numero de piso cumpla y no pase del 1 o 4 para que vaya acorde al contexto
    public void setPiso(int piso) {
        if (piso < 1 || piso > 4) {
            throw new IllegalArgumentException("Error en Numero de piso: El piso debe ser un número entre 1 y 4.");
        }
        this.piso = piso;
    }

    //Procuramos que no entren datos incorrectos
    public void setPisoDesdeTexto(String textoPiso) {
        if (textoPiso == null || textoPiso.trim().isEmpty()) {
            throw new IllegalArgumentException("Error En Numero de piso: El piso no puede estar vacío.");
        }
        try {
            int valor = Integer.parseInt(textoPiso.trim());
            setPiso(valor);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Error en Numero de piso: No se pueden escribir letras en el piso.");
        }
    }


    //Utilizamos los gets y setters booleanos de Facturar Empresas
    public boolean isFacturaEmpresa() {
        return facturaEmpresa;
    }

    public void setFacturaEmpresa(boolean facturaEmpresa) {
        this.facturaEmpresa = facturaEmpresa;
    }

    public EstadoContrato getEstadoContrato() {
        return estadoContrato;
    }

    //Validamos el proceso y las partes distintas de los estados para que no se pasen las etapas

    public void setEstadoContrato(EstadoContrato nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("Error en Estado de contrato: El estado del contrato no puede estar vacío.");
        }

        if (this.estadoContrato == null) {
            if (nuevoEstado != EstadoContrato.SOLICITADO) {
                throw new IllegalArgumentException("Error en Estado de contrato: Todo contrato nuevo debe iniciar en estado SOLICITADO.");
            }
            this.estadoContrato = nuevoEstado;
            return;
        }

        if (this.estadoContrato == EstadoContrato.TERMINADO) {
            throw new IllegalArgumentException("Error en Estado de contrato: Un contrato TERMINADO no se puede modificar.");
        }

        if (!this.estadoContrato.puedeAvanzarA(nuevoEstado)) {
            throw new IllegalArgumentException("Error en Estado de contrato: Transición de estado no permitida. Debe avanzar paso a paso.");
        }

        this.estadoContrato = nuevoEstado;
    }

    //En caso de acabar el estado mostramos el error para notificar
    public void avanzarEstado() {
        if (this.estadoContrato == EstadoContrato.TERMINADO) {
            throw new IllegalArgumentException("Error en Estado de contrato: El contrato ya está TERMINADO y no puede avanzar más.");
        }
        setEstadoContrato(this.estadoContrato.siguienteEstado());
    }

    public Cliente getCliente() {
        return cliente;
    }

    //Que las cosas no esten vacias en la informacion del cliente

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Error en Cliente: El contrato debe tener un cliente asociado.");
        }
        this.cliente = cliente;
    }

    //Nos servira para que en las sub clases : Oficina Privada, Puesto Flexible, Sala reunion. Calculars sus gastos por cada uno
    public abstract int calcularValor();
}