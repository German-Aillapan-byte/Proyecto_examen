package org.example.testvisualcoworkingnodoone.model;

public class Cliente {

    //En esta parte nos dedicaremos a desarrollar la ficha independiente del Cliente para poder

    private int id_cliente;

    private String nombre;

    private String correo;

    //Creamos su constructor

    public Cliente() {}

    public Cliente(int id_cliente, String nombre, String correo) {
        setId_cliente(id_cliente);
        setNombre(nombre);
        setCorreo(correo);
    }

    //Agregamos los setters y getters

    public int getId_cliente() {
        return id_cliente;
    }

    public void setId_cliente(int id_cliente) {
        if (id_cliente <= 0) {
            throw new IllegalArgumentException("El ID del cliente debe ser un número entero positivo mayor a 0.");
        }
        this.id_cliente = id_cliente;
    }

    public String getNombre() {
        return nombre;
    }

    //
    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre o razón social no puede estar vacío.");
        }
        String textoLimpio = nombre.trim();
        String[] palabras = textoLimpio.split(" ");
        if (palabras.length < 2 || palabras.length > 15) {
            throw new IllegalArgumentException("El nombre o razón social debe contener entre 2 y 15 palabras.");
        }
        this.nombre = textoLimpio;
    }

    public String getCorreo() {
        return correo;
    }

    //Validamos la informacion para que no se quiebre el sistema y se pueda validar
    public void setCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo electrónico no puede estar vacío.");
        }
        String correoLimpio = correo.trim();
        if (correoLimpio.length() < 6 || correoLimpio.length() > 100) {
            throw new IllegalArgumentException("El correo electrónico debe tener entre 6 y 100 caracteres.");
        }
        int arroba = correoLimpio.indexOf('@');
        int puntoDespuesDeArroba = correoLimpio.indexOf('.', arroba);
        if (arroba <= 0 || correoLimpio.contains(" ") || puntoDespuesDeArroba <= arroba + 1 || puntoDespuesDeArroba == correoLimpio.length() - 1) {
            throw new IllegalArgumentException("El correo electrónico debe tener un formato válido (ej. usuario@dominio.cl).");
        }
        this.correo = correoLimpio;
    }


}
