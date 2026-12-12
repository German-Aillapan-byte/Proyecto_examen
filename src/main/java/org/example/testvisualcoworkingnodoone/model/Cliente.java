package org.example.testvisualcoworkingnodoone.model;

public class Cliente {

    //En esta parte nos dedicaremos a desarrollar la ficha independiente del Cliente para poder

    private int id_cliente;

    private String rutCliente;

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

    //Validamos el nombre para asignar parametros y no entre cualquier cosa
    public void setNombre(String nombre) {
        //Evaluamos si se encuentra vacio y eliminamos los espacios
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Error en Nombre : El nombre o razón social no puede estar vacío.");
        }
        //Validamos el tamaño y le damos una limitacion de toda informacion
        String textoLimpio = nombre.trim();
        if (textoLimpio.length() < 3 || textoLimpio.length() > 40) {
            throw new IllegalArgumentException("Error en Nombre : El nombre o razón social debe tener entre 3 y 40 caracteres.");
        }
        this.nombre = textoLimpio;
    }

    public String getCorreo() {
        return correo;
    }

    //Validamos la informacion para que no se quiebre el sistema y se pueda validar
    public void setCorreo(String correo) {
        //Validamos que no este vacio
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("Error en Correo Electronico : El correo electrónico no puede estar vacío.");
        }
        //Validamos los caracteres y eliminamos espacios
        String correoLimpio = correo.trim();
        if (correoLimpio.length() < 6 || correoLimpio.length() > 100) {
            throw new IllegalArgumentException("Error en Correo Electronico : El correo electrónico debe tener entre 6 y 100 caracteres.");
        }
        int arroba = correoLimpio.indexOf('@');
        int puntoDespuesDeArroba = correoLimpio.indexOf('.', arroba);
        if (arroba <= 0 || correoLimpio.contains(" ") || puntoDespuesDeArroba <= arroba + 1 || puntoDespuesDeArroba == correoLimpio.length() - 1) {
            throw new IllegalArgumentException("Error en Correo Electronico : El correo electrónico debe tener un formato válido (ej. usuario@dominio.cl).");
        }
        this.correo = correoLimpio;
    }

    public String getRutCliente() {
        return rutCliente;
    }

    public void setRutCliente(String rutCliente) {
        if (rutCliente == null || rutCliente.trim().isEmpty()) {
            throw new IllegalArgumentException("Error en RUT : el RUT no puede estar vacío.");
        }

        // Borra espacios al inicio/final, quita espacios intermedios y pasa la 'k' a mayúscula automáticamente
        String rutLimpio = rutCliente.trim().replace(" ", "").toUpperCase();

        // Verifica que tenga exactamente 10 caracteres (8 dígitos + '-' + dígito verificador)
        if (rutLimpio.length() != 10) {
            throw new IllegalArgumentException("Error en RUT: el RUT debe tener 10 caracteres sin puntos (ejemplo: 22657025-K).");
        }

        // Verifica que los primeros 8 caracteres sean solo números
        for (int i = 0; i < 8; i++) {
            if (!Character.isDigit(rutLimpio.charAt(i))) {
                throw new IllegalArgumentException("Error en RUT: los primeros 8 caracteres del RUT deben ser números.");
            }
        }

        // Verifica que en la posición 8 (noveno carácter) esté el guion -
        if (rutLimpio.charAt(8) != '-') {
            throw new IllegalArgumentException("Error en RUT: En el rut falta el guion (-) antes del dígito verificador.");
        }

        // Verifica que el último carácter sea un número o la letra 'K' y la ya convertimos en mayúscula
        char verificador = rutLimpio.charAt(9);
        if (!Character.isDigit(verificador) && verificador != 'K') {
            throw new IllegalArgumentException("Error en RUT: el dígito verificador debe ser un número o la letra K.");
        }

        this.rutCliente = rutLimpio;
    }


}
