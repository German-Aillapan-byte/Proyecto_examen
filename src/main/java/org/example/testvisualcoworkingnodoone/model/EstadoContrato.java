package org.example.testvisualcoworkingnodoone.model;

public enum EstadoContrato {

    //Sera la encargada de enumerar todos lo que son los estados para facilitar :

    //-Orden y claridad con lectura de codigo como de composicion

    //-Poder tener una facilidad de usar los estados como de impementar al controlador

    //-Desarrollaremos cada punto necesario para que sus funciones sean acertadas

    SOLICITADO,
    VIGENTE,
    EN_RENOVACION,
    TERMINADO;

    //Con este proceso evaluamos el seguimiento de procesos, donde podermos permitir que sea secuencial

    //Con sus aptitudes podemos formar una secuencia que con el evaludaro nos permite de forma ordenada reconocer el proceso
    public EstadoContrato siguienteEstado() {
        switch (this) {
            case SOLICITADO:
                return VIGENTE;
            case VIGENTE:
                return EN_RENOVACION;
            case EN_RENOVACION:
                return TERMINADO;
            case TERMINADO:
            default:
                return TERMINADO;
        }
    }

    //Es el que permite cambiar y reconocer lo que alguien puede avanzar con el seguimiento
    public boolean puedeAvanzarA(EstadoContrato nuevoEstado) {
        if (nuevoEstado == null || this == TERMINADO) {
            return false;
        }
        if (this == nuevoEstado) {
            return true;
        }
        return this.siguienteEstado() == nuevoEstado;
    }
}