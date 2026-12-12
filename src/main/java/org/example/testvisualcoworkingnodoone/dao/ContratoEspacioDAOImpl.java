package org.example.testvisualcoworkingnodoone.dao;

import org.example.testvisualcoworkingnodoone.conexion.Conexion;
import org.example.testvisualcoworkingnodoone.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContratoEspacioDAOImpl implements ContratoEspacioDAO {

    private static final String SQL_OBTENER_TODOS = "SELECT c.id_contrato, c.fecha_inicio, c.piso, " +
            "c.factura_empresa, c.estado_contrato, c.tipo, c.dia_al_mes, c.casillero, c.por_persona, " +
            "c.incluidas_al_mes, c.horas_reunion, c.servicio_cafe, cl.id_cliente, cl.rut_cliente, cl.nombre, cl.correo " +
            " FROM contrato_espacio c" +
            " JOIN cliente cl ON cl.id_cliente = c.id_cliente" +
            " ORDER BY c.id_contrato";

    private static final String SQL_BUSCAR_ESTADO = "SELECT estado_contrato FROM contrato_espacio WHERE id_contrato = ?";

    private static final String SQL_CONTAR_ACTIVOS_POR_TIPO =
            "SELECT COUNT(*) FROM contrato_espacio WHERE tipo = ? AND estado_contrato <> 'TERMINADO'";

    private static final String SQL_INSERTAR_CLIENTE = "INSERT INTO cliente (rut_cliente, nombre, correo) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR_CLIENTE = "UPDATE cliente SET rut_cliente = ?, nombre = ?, correo = ? WHERE id_cliente = ?";

    private static final String SQL_INSERTAR = "INSERT INTO contrato_espacio (fecha_inicio, piso, factura_empresa, estado_contrato, " +
            "id_cliente, tipo, dia_al_mes, casillero, por_persona, incluidas_al_mes, horas_reunion, servicio_cafe, id_contrato) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR = "UPDATE contrato_espacio" +
            " SET fecha_inicio = ?, piso = ?, factura_empresa = ?, estado_contrato = ?, id_cliente = ?, " +
            "tipo = ?, dia_al_mes = ?, casillero = ?, por_persona = ?, incluidas_al_mes = ?, horas_reunion = ?, servicio_cafe = ?" +
            " WHERE id_contrato = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM contrato_espacio WHERE id_contrato = ?";

    @Override
    public List<ContratoEspacio> obtenerTodos() throws PersistenciaException {
        List<ContratoEspacio> contratos = new ArrayList<>();

        try (Connection conexion = Conexion.getConnection();
             PreparedStatement consulta = conexion.prepareStatement(SQL_OBTENER_TODOS);
             ResultSet filas = consulta.executeQuery()) {

            while (filas.next()) {
                contratos.add(leerContrato(filas));
            }
            return contratos;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los contratos: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Error de integridad en los datos guardados de un contrato: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(ContratoEspacio contrato) throws PersistenciaException {
        if (contrato == null) {
            throw new PersistenciaException("El contrato a insertar no puede ser nulo.");
        }

        try (Connection conexion = Conexion.getConnection()) {
            conexion.setAutoCommit(false);

            try {
                verificarCapacidadDisponible(conexion, contrato);

                if (contrato.getCliente().getId_cliente() <= 0) {
                    try (PreparedStatement psCliente = conexion.prepareStatement(
                            SQL_INSERTAR_CLIENTE, Statement.RETURN_GENERATED_KEYS)) {
                        psCliente.setString(1, contrato.getCliente().getRutCliente());
                        psCliente.setString(2, contrato.getCliente().getNombre());
                        psCliente.setString(3, contrato.getCliente().getCorreo());
                        psCliente.executeUpdate();

                        try (ResultSet keys = psCliente.getGeneratedKeys()) {
                            if (keys.next()) {
                                contrato.getCliente().setId_cliente(keys.getInt(1));
                            } else {
                                throw new SQLException("No se pudo obtener el id_cliente generado.");
                            }
                        }
                    }
                }

                try (PreparedStatement consulta = conexion.prepareStatement(SQL_INSERTAR)) {
                    completarParametrosComunes(consulta, contrato);
                    consulta.setString(13, contrato.getIdContrato());
                    consulta.executeUpdate();
                }

                conexion.commit();
            } catch (Exception e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("No se pudo insertar: el ID de contrato ya existe o el cliente asociado no es válido.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar el contrato: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(ContratoEspacio contratoEspacio) throws PersistenciaException {
        if (contratoEspacio == null) {
            throw new PersistenciaException("El contrato a actualizar no puede ser nulo.");
        }

        try (Connection conexion = Conexion.getConnection()) {
            conexion.setAutoCommit(false);

            try {
                verificarNoTerminado(conexion, contratoEspacio.getIdContrato());

                try (PreparedStatement psCliente = conexion.prepareStatement(SQL_ACTUALIZAR_CLIENTE)) {
                    psCliente.setString(1, contratoEspacio.getCliente().getRutCliente());
                    psCliente.setString(2, contratoEspacio.getCliente().getNombre());
                    psCliente.setString(3, contratoEspacio.getCliente().getCorreo());
                    psCliente.setInt(4, contratoEspacio.getCliente().getId_cliente());
                    psCliente.executeUpdate();
                }

                try (PreparedStatement consulta = conexion.prepareStatement(SQL_ACTUALIZAR)) {
                    completarParametrosComunes(consulta, contratoEspacio);
                    consulta.setString(13, contratoEspacio.getIdContrato());
                    consulta.executeUpdate();
                }

                conexion.commit();
            } catch (Exception e) {
                conexion.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el contrato: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String idContrato) throws PersistenciaException {
        if (idContrato == null || idContrato.isBlank()) {
            throw new PersistenciaException("Debe indicar un ID de contrato válido para eliminar.");
        }

        try (Connection conexion = Conexion.getConnection()) {
            verificarNoTerminado(conexion, idContrato);

            try (PreparedStatement consulta = conexion.prepareStatement(SQL_ELIMINAR)) {
                consulta.setString(1, idContrato);
                consulta.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el contrato: " + e.getMessage(), e);
        }
    }

    private void verificarNoTerminado(Connection conexion, String idContrato)
            throws SQLException, PersistenciaException {
        try (PreparedStatement consultaEstado = conexion.prepareStatement(SQL_BUSCAR_ESTADO)) {
            consultaEstado.setString(1, idContrato);
            try (ResultSet rs = consultaEstado.executeQuery()) {
                if (!rs.next()) {
                    throw new PersistenciaException("No existe un contrato registrado con el ID: " + idContrato);
                }
                String estadoActual = rs.getString("estado_contrato");
                if ("TERMINADO".equals(estadoActual)) {
                    throw new PersistenciaException("Regla R1: Un contrato en estado TERMINADO no puede ser modificado ni eliminado.");
                }
            }
        }
    }

    private void verificarCapacidadDisponible(Connection conexion, ContratoEspacio contrato)
            throws SQLException, PersistenciaException {
        String tipo;
        int maximo;
        String nombreTipo;

        if (contrato instanceof PuestoFlexible) {
            tipo = "F";
            maximo = 50;
            nombreTipo = "Puesto flexible";
        } else if (contrato instanceof OficinaPrivada) {
            tipo = "O";
            maximo = 8;
            nombreTipo = "Oficina privada";
        } else if (contrato instanceof SalaReunion) {
            tipo = "S";
            maximo = 20;
            nombreTipo = "Sala de reuniones";
        } else {
            throw new PersistenciaException("Tipo de contrato desconocido.");
        }

        try (PreparedStatement consulta = conexion.prepareStatement(SQL_CONTAR_ACTIVOS_POR_TIPO)) {
            consulta.setString(1, tipo);
            try (ResultSet rs = consulta.executeQuery()) {
                if (rs.next()) {
                    int activos = rs.getInt(1);
                    if (activos >= maximo) {
                        throw new PersistenciaException(
                                "Regla R3: Cupo máximo alcanzado para " + nombreTipo
                                        + " (" + maximo + " contratos activos permitidos)."
                        );
                    }
                }
            }
        }
    }

    private void completarParametrosComunes(PreparedStatement consulta, ContratoEspacio contrato)
            throws SQLException {
        consulta.setInt(1, contrato.getFechaInicio());
        consulta.setInt(2, contrato.getPiso());
        consulta.setBoolean(3, contrato.isFacturaEmpresa());
        consulta.setString(4, contrato.getEstadoContrato().name());
        consulta.setInt(5, contrato.getCliente().getId_cliente());

        consulta.setNull(7, Types.INTEGER);
        consulta.setNull(8, Types.BOOLEAN);
        consulta.setNull(9, Types.INTEGER);
        consulta.setNull(10, Types.INTEGER);
        consulta.setNull(11, Types.INTEGER);
        consulta.setNull(12, Types.BOOLEAN);

        if (contrato instanceof PuestoFlexible puesto) {
            consulta.setString(6, "F");
            consulta.setInt(7, puesto.getDiaAlMes());
            consulta.setBoolean(8, puesto.isCasillero());
        } else if (contrato instanceof OficinaPrivada oficina) {
            consulta.setString(6, "O");
            consulta.setInt(9, oficina.getPorPersona());
            consulta.setInt(10, oficina.getIncluidasAlMes());
        } else if (contrato instanceof SalaReunion sala) {
            consulta.setString(6, "S");
            consulta.setInt(11, sala.getHorasReunion());
            consulta.setBoolean(12, sala.isServicioCafe());
        } else {
            throw new IllegalArgumentException("Tipo de contrato desconocido");
        }
    }

    private ContratoEspacio leerContrato(ResultSet fila) throws SQLException {
        Cliente cliente = new Cliente(
                fila.getInt("id_cliente"),
                fila.getString("nombre"),
                fila.getString("correo")
        );
        cliente.setRutCliente(fila.getString("rut_cliente"));

        ContratoEspacio contrato;

        switch (fila.getString("tipo")) {
            case "F" -> {
                PuestoFlexible puesto = new PuestoFlexible();
                puesto.setDiaAlMes(fila.getInt("dia_al_mes"));
                puesto.setCasillero(fila.getBoolean("casillero"));
                contrato = puesto;
            }
            case "O" -> {
                OficinaPrivada oficina = new OficinaPrivada();
                oficina.setPorPersona(fila.getInt("por_persona"));
                oficina.setIncluidasAlMes(fila.getInt("incluidas_al_mes"));
                contrato = oficina;
            }
            case "S" -> {
                SalaReunion sala = new SalaReunion();
                sala.setHorasReunion(fila.getInt("horas_reunion"));
                sala.setServicioCafe(fila.getBoolean("servicio_cafe"));
                contrato = sala;
            }
            default -> throw new SQLException("Tipo de contrato desconocido en la base");
        }

        contrato.setIdContrato(fila.getString("id_contrato"));
        contrato.setFechaInicio(fila.getInt("fecha_inicio"));
        contrato.setPiso(fila.getInt("piso"));
        contrato.setFacturaEmpresa(fila.getBoolean("factura_empresa"));
        contrato.setCliente(cliente);

        EstadoContrato estadoGuardado = EstadoContrato.valueOf(fila.getString("estado_contrato"));

        while (contrato.getEstadoContrato() != estadoGuardado
                && contrato.getEstadoContrato() != EstadoContrato.TERMINADO) {
            contrato.avanzarEstado();
        }
        return contrato;
    }
}