package org.example.testvisualcoworkingnodoone.main_controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.testvisualcoworkingnodoone.dao.ContratoEspacioDAO;
import org.example.testvisualcoworkingnodoone.dao.ContratoEspacioDAOImpl;
import org.example.testvisualcoworkingnodoone.dao.PersistenciaException;
import org.example.testvisualcoworkingnodoone.model.*;

import java.time.LocalDate;

public class CrudController {


    //En este controlador lo dividiremospor secciones y estapa como en el formulario para contruirlo de forma ordenada

    //Partiremos con la informacion de cliente :

    @FXML
    private TextField txtRut;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtCorreoElectronico;

    //Datos del contrato :

    @FXML
    private TextField txtPisoIdentificador;

    @FXML
    private DatePicker dtpFechaInicio;

    @FXML
    private TextField txtPiso;

    //La seccion de Factura nombre de la empresa

    @FXML
    private CheckBox chkSiFacturaNombreEmpresa;

    @FXML
    private CheckBox chkNoFacturaNombreEmpresa;


    //Los estados de contrato

    @FXML
    private RadioButton rbSolicitadoEstado;

    @FXML
    private RadioButton rbVigenteEstado;

    @FXML
    private RadioButton rbEnRenovacionEstado;

    @FXML
    private RadioButton rbTerminadoEstado;

    //Empezaremos con la eleccion de espacio de trabajo el cual sera encargado de asignacion

    @FXML
    private RadioButton rbHorarioFlexible;

    @FXML
    private RadioButton rbOficinaPrivada;

    @FXML
    private RadioButton rbSalaDeReunion;

    //Eleccion de detalle

    //Panel de eleccion

    @FXML
    private TitledPane pnlEleccionDeDetalle;

    //Horario flexible eleccion de casillero

    @FXML
    private CheckBox chkSiCasillero;

    @FXML
    private CheckBox chkNoCasillero;

    //Sala de reuniones solicitud de cafe

    @FXML
    private CheckBox chkSiServicioCafe;

    @FXML
    private CheckBox chkNoServicioCafe;

    //Estimacion de hora

    //Panel de funcionamiento

    @FXML
    private TitledPane pnlEstimacionHora;

    //Se agrega donde se colocara la informacion con sus nombre de reconocimiento

    //Horario flexible

    @FXML
    private TextField txtDiaMes;

    //Oficina privada

    @FXML
    private TextField txtCantidadPersona;

    @FXML
    private TextField txtHoraDeReunionIncluida;

    //Sala de reuniones

    @FXML
    private TextField txtHoraReservada;

    //Los botones que nos permiten guardar y cancelar

    @FXML
    private Button bttnGuardar;

    @FXML
    private Button bttnCancelar;

    //Mensaje que mostrara para infgrmar

    @FXML
    private Label lblMensajeFormulario;

    //Llamamos contrato edicion para hacer que funcione sus condiciones de plantilla

    private ContratoEspacio contratoEnEdicion;

    private ContratoEspacioDAO contrato = new ContratoEspacioDAOImpl();

    //En esta area estara las aginaciones de editar para causar limites y permitir modificaciones :
    public void cargarContratoParaEditar(ContratoEspacio contrato) {
        this.contratoEnEdicion = contrato;

        // Identificadores bloqueados al editar
        txtPisoIdentificador.setText(contrato.getIdContrato());
        txtPisoIdentificador.setDisable(true);

        txtRut.setText(contrato.getCliente().getRutCliente());
        txtRut.setDisable(true);

        // Datos editables del cliente
        txtNombre.setText(contrato.getCliente().getNombre());
        txtCorreoElectronico.setText(contrato.getCliente().getCorreo());

        // Datos del contrato (AAAAMMDD -> LocalDate)
        int fecha = contrato.getFechaInicio();
        dtpFechaInicio.setValue(LocalDate.of(fecha / 10000, (fecha / 100) % 100, fecha % 100));
        txtPiso.setText(String.valueOf(contrato.getPiso()));

        chkSiFacturaNombreEmpresa.setSelected(contrato.isFacturaEmpresa());
        chkNoFacturaNombreEmpresa.setSelected(!contrato.isFacturaEmpresa());

        // Limpiar y marcar estado actual
        rbSolicitadoEstado.setSelected(false);
        rbVigenteEstado.setSelected(false);
        rbEnRenovacionEstado.setSelected(false);
        rbTerminadoEstado.setSelected(false);

        switch (contrato.getEstadoContrato()) {
            case SOLICITADO -> rbSolicitadoEstado.setSelected(true);
            case VIGENTE -> rbVigenteEstado.setSelected(true);
            case EN_RENOVACION -> rbEnRenovacionEstado.setSelected(true);
            case TERMINADO -> rbTerminadoEstado.setSelected(true);
        }

        // Limpiar selección previa de espacio antes de asignar
        rbHorarioFlexible.setSelected(false);
        rbOficinaPrivada.setSelected(false);
        rbSalaDeReunion.setSelected(false);

        if (contrato instanceof PuestoFlexible puesto) {
            rbHorarioFlexible.setSelected(true);
            activarHorarioFlexible();
            txtDiaMes.setText(String.valueOf(puesto.getDiaAlMes()));
            chkSiCasillero.setSelected(puesto.isCasillero());
            chkNoCasillero.setSelected(!puesto.isCasillero());

        } else if (contrato instanceof OficinaPrivada oficina) {
            rbOficinaPrivada.setSelected(true);
            activarOficinaPrivada();
            txtCantidadPersona.setText(String.valueOf(oficina.getPorPersona()));
            txtHoraDeReunionIncluida.setText(String.valueOf(oficina.getIncluidasAlMes()));

        } else if (contrato instanceof SalaReunion sala) {
            rbSalaDeReunion.setSelected(true);
            activarSalaDeReunion();
            txtHoraReservada.setText(String.valueOf(sala.getHorasReunion()));
            chkSiServicioCafe.setSelected(sala.isServicioCafe());
            chkNoServicioCafe.setSelected(!sala.isServicioCafe());
        }

        // No permitir cambiar el tipo de espacio al editar un contrato existente
        rbHorarioFlexible.setDisable(true);
        rbOficinaPrivada.setDisable(true);
        rbSalaDeReunion.setDisable(true);

        // Si está TERMINADO, bloquear guardado y dejar en solo lectura
        if (contrato.getEstadoContrato() == EstadoContrato.TERMINADO) {
            lblMensajeFormulario.setText("Este contrato está TERMINADO: solo lectura / no se puede modificar.");
            bttnGuardar.setDisable(true);
            txtNombre.setDisable(true);
            txtCorreoElectronico.setDisable(true);
            dtpFechaInicio.setDisable(true);
            txtPiso.setDisable(true);
            chkSiFacturaNombreEmpresa.setDisable(true);
            chkNoFacturaNombreEmpresa.setDisable(true);
            rbSolicitadoEstado.setDisable(true);
            rbVigenteEstado.setDisable(true);
            rbEnRenovacionEstado.setDisable(true);
            rbTerminadoEstado.setDisable(true);
            deshabilitarCamposEspacio();
        } else {
            bttnGuardar.setDisable(false);
            lblMensajeFormulario.setText("");
        }
    }

    //Agregamos la parte de guardar que permite tomar los datos y guardar los cambios o cosas recien agregadas :

    //Agregamos la parte de guardar que permite tomar los datos y guardar los cambios o cosas recien agregadas :

    @FXML
    private void onGuardar() {
        try {
            Cliente cliente = construirClienteDesdeFormulario();
            ContratoEspacio contratoFinal = construirContratoSegunEspacio(cliente);

            if (contratoEnEdicion == null) {
                contrato.insertar(contratoFinal);
            } else {
                contrato.actualizar(contratoFinal);
            }

            cerrarVentana();
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblMensajeFormulario.setText(e.getMessage());
        }
    }

    //Cancelamos el formulario lo cual nos devuelve a la vista principal :

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) bttnCancelar.getScene().getWindow();
        stage.close();
    }

    //Formulario area de cliente :

    //Enfocamos en contruir la parte cliente con sus validaciones para que cada seccion no se rompa
    private Cliente construirClienteDesdeFormulario() {
        Cliente cliente = new Cliente();
        cliente.setRutCliente(txtRut.getText());
        cliente.setNombre(txtNombre.getText());
        cliente.setCorreo(txtCorreoElectronico.getText());

        // Si estamos editando, conservamos el id_cliente autoincremental que ya tenía en MySQL
        if (contratoEnEdicion != null) {
            cliente.setId_cliente(contratoEnEdicion.getCliente().getId_cliente());
        }

        return cliente;
    }

    //Datos del contrato :

    //Constructor que permite que la asignacion de dato de contrato se valide su asignacion y no se rompa en el proceso
    private void completarDatosContrato(ContratoEspacio contrato, Cliente cliente) {
        // 1. Identificador del contrato (no editable una vez registrado)
        contrato.setIdContrato(txtPisoIdentificador.getText());

        // 2. Fecha de inicio en formato AAAAMMDD
        contrato.setFechaInicio(obtenerFechaInicioDesdePicker());

        // 3. Piso (1 a 4)
        contrato.setPisoDesdeTexto(txtPiso.getText());

        // 4. Factura a nombre de empresa (Sí / No)
        contrato.setFacturaEmpresa(obtenerFacturaEmpresaDesdeCheckBox());

        // 5. Estado del contrato (Regla R1)
        EstadoContrato estadoElegido = obtenerEstadoSeleccionado();
        if (contratoEnEdicion == null) {
            if (estadoElegido != EstadoContrato.SOLICITADO) {
                throw new IllegalArgumentException("Error: Todo contrato nuevo debe iniciar en estado SOLICITADO.");
            }
            contrato.setEstadoContrato(EstadoContrato.SOLICITADO);
        } else {
            if (contratoEnEdicion.getEstadoContrato() == EstadoContrato.TERMINADO) {
                throw new IllegalArgumentException("Error: Un contrato en estado TERMINADO no se puede modificar.");
            }
            while (contrato.getEstadoContrato() != contratoEnEdicion.getEstadoContrato()
                    && contrato.getEstadoContrato() != EstadoContrato.TERMINADO) {
                contrato.avanzarEstado();
            }
            contrato.setEstadoContrato(estadoElegido);
        }

        // 6. Cliente asociado
        contrato.setCliente(cliente);
    }

    private int obtenerFechaInicioDesdePicker() {
        LocalDate fecha = dtpFechaInicio.getValue();
        if (fecha == null) {
            throw new IllegalArgumentException("Error: debe seleccionar una fecha de inicio.");
        }
        return fecha.getYear() * 10000 + fecha.getMonthValue() * 100 + fecha.getDayOfMonth();
    }

    private boolean obtenerFacturaEmpresaDesdeCheckBox() {
        return obtenerSeleccionBinariaCheckBox(
                chkSiFacturaNombreEmpresa,
                chkNoFacturaNombreEmpresa,
                "factura a nombre de empresa"
        );
    }

    private boolean obtenerSeleccionBinariaCheckBox(CheckBox chkSi, CheckBox chkNo, String nombreCampo) {
        boolean si = chkSi.isSelected();
        boolean no = chkNo.isSelected();

        if (!si && !no) {
            throw new IllegalArgumentException("Error: Debe indicar si requiere " + nombreCampo + " (Sí o No).");
        }
        if (si && no) {
            throw new IllegalArgumentException("Error: Seleccione solo una opción en " + nombreCampo + " (Sí o No).");
        }
        return si;
    }

    //Estado de las etapas :

    //Validamos que las etapas cumplan estos cambios

    private EstadoContrato obtenerEstadoSeleccionado() {
        if (rbSolicitadoEstado.isSelected()) {
            return EstadoContrato.SOLICITADO;
        }
        if (rbVigenteEstado.isSelected()) {
            return EstadoContrato.VIGENTE;
        }
        if (rbEnRenovacionEstado.isSelected()) {
            return EstadoContrato.EN_RENOVACION;
        }
        if (rbTerminadoEstado.isSelected()) {
            return EstadoContrato.TERMINADO;
        }
        throw new IllegalArgumentException("Error: debe seleccionar un estado para el contrato.");
    }

    //Selector de espacio

    //Ahora hacemos la seleccion de espacio de trabajo uno cada uno

    private void validarSeleccionUnicaEspacio() {
        boolean esFlexible = rbHorarioFlexible.isSelected();
        boolean esOficina = rbOficinaPrivada.isSelected();
        boolean esSala = rbSalaDeReunion.isSelected();

        int seleccionados = 0;
        if (esFlexible) seleccionados++;
        if (esOficina) seleccionados++;
        if (esSala) seleccionados++;

        if (seleccionados == 0) {
            throw new IllegalArgumentException("Error: debe seleccionar un tipo de espacio de trabajo.");
        }

        if (seleccionados > 1) {
            throw new IllegalArgumentException("Error: solo puede seleccionar un tipo de espacio de trabajo a la vez.");
        }
    }

    //Creamos initilizate para poder evaluar cuando entremos a una de las tres selecciones que nos dan

    //Asi iniciamos un evento aislado que nos permitira que no se junten

    @FXML
    public void initialize() {
        rbSolicitadoEstado.setSelected(true);

        // Exclusividad de CheckBox de factura
        chkSiFacturaNombreEmpresa.setOnAction(e -> {
            if (chkSiFacturaNombreEmpresa.isSelected()) {
                chkNoFacturaNombreEmpresa.setSelected(false);
            }
        });
        chkNoFacturaNombreEmpresa.setOnAction(e -> {
            if (chkNoFacturaNombreEmpresa.isSelected()) {
                chkSiFacturaNombreEmpresa.setSelected(false);
            }
        });

        // Exclusividad de CheckBox de casillero
        chkSiCasillero.setOnAction(e -> {
            if (chkSiCasillero.isSelected()) {
                chkNoCasillero.setSelected(false);
            }
        });
        chkNoCasillero.setOnAction(e -> {
            if (chkNoCasillero.isSelected()) {
                chkSiCasillero.setSelected(false);
            }
        });

        // Exclusividad de CheckBox de servicio de café
        chkSiServicioCafe.setOnAction(e -> {
            if (chkSiServicioCafe.isSelected()) {
                chkNoServicioCafe.setSelected(false);
            }
        });
        chkNoServicioCafe.setOnAction(e -> {
            if (chkNoServicioCafe.isSelected()) {
                chkSiServicioCafe.setSelected(false);
            }
        });

        // 1. Horario flexible
        rbHorarioFlexible.setOnAction(e -> {
            if (rbHorarioFlexible.isSelected()) {
                rbOficinaPrivada.setSelected(false);
                rbSalaDeReunion.setSelected(false);
                activarHorarioFlexible();
            }
        });

        // 2. Oficina privada
        rbOficinaPrivada.setOnAction(e -> {
            if (rbOficinaPrivada.isSelected()) {
                rbHorarioFlexible.setSelected(false);
                rbSalaDeReunion.setSelected(false);
                activarOficinaPrivada();
            }
        });

        // 3. Sala de reuniones
        rbSalaDeReunion.setOnAction(e -> {
            if (rbSalaDeReunion.isSelected()) {
                rbHorarioFlexible.setSelected(false);
                rbOficinaPrivada.setSelected(false);
                activarSalaDeReunion();
            }
        });

        // Dejamos bloqueados los campos específicos hasta que se elija un espacio
        deshabilitarCamposEspacio();
    }

    private void deshabilitarCamposEspacio() {
        txtDiaMes.setDisable(true);
        chkSiCasillero.setDisable(true);
        chkNoCasillero.setDisable(true);

        txtCantidadPersona.setDisable(true);
        txtHoraDeReunionIncluida.setDisable(true);

        txtHoraReservada.setDisable(true);
        chkSiServicioCafe.setDisable(true);
        chkNoServicioCafe.setDisable(true);
    }

    //Horario flexible :

    private void activarHorarioFlexible() {
        // Activamos los controles de Horario flexible
        txtDiaMes.setDisable(false);
        chkSiCasillero.setDisable(false);
        chkNoCasillero.setDisable(false);

        // Mantenemos desactivados y limpios los controles de los otros dos espacios
        txtCantidadPersona.setDisable(true);
        txtHoraDeReunionIncluida.setDisable(true);
        txtCantidadPersona.clear();
        txtHoraDeReunionIncluida.clear();

        txtHoraReservada.setDisable(true);
        txtHoraReservada.clear();
        chkSiServicioCafe.setDisable(true);
        chkNoServicioCafe.setDisable(true);
        chkSiServicioCafe.setSelected(false);
        chkNoServicioCafe.setSelected(false);
    }

    //Oficina privada :

    //Activamos oficina privada
    private void activarOficinaPrivada() {
        // Activamos solo los campos de Oficina privada
        txtCantidadPersona.setDisable(false);
        txtHoraDeReunionIncluida.setDisable(false);

        // Desactivamos y limpiamos los detalles de Horario flexible
        txtDiaMes.setDisable(true);
        txtDiaMes.clear();
        chkSiCasillero.setDisable(true);
        chkNoCasillero.setDisable(true);
        chkSiCasillero.setSelected(false);
        chkNoCasillero.setSelected(false);

        // Desactivamos y limpiamos los detalles de Sala de reuniones
        txtHoraReservada.setDisable(true);
        txtHoraReservada.clear();
        chkSiServicioCafe.setDisable(true);
        chkNoServicioCafe.setDisable(true);
        chkSiServicioCafe.setSelected(false);
        chkNoServicioCafe.setSelected(false);
    }

    //Sala reuniones :

    private void activarSalaDeReunion() {
        // Activamos solo los campos de Sala de reuniones
        txtHoraReservada.setDisable(false);
        chkSiServicioCafe.setDisable(false);
        chkNoServicioCafe.setDisable(false);

        // Desactivamos y limpiamos los controles de Horario flexible
        txtDiaMes.setDisable(true);
        txtDiaMes.clear();
        chkSiCasillero.setDisable(true);
        chkNoCasillero.setDisable(true);
        chkSiCasillero.setSelected(false);
        chkNoCasillero.setSelected(false);

        // Desactivamos y limpiamos los controles de Oficina privada
        txtCantidadPersona.setDisable(true);
        txtHoraDeReunionIncluida.setDisable(true);
        txtCantidadPersona.clear();
        txtHoraDeReunionIncluida.clear();
    }

    //Nos permite darle estructura al contrato y validacion para no romper parametros

    private ContratoEspacio construirContratoSegunEspacio(Cliente cliente) {
        validarSeleccionUnicaEspacio();

        ContratoEspacio contratoCreado;

        if (rbHorarioFlexible.isSelected()) {
            PuestoFlexible puesto = new PuestoFlexible();
            puesto.setDiaAlMesDesdeTexto(txtDiaMes.getText());
            puesto.setCasillero(obtenerCasilleroDesdeCheckBox());
            contratoCreado = puesto;

        } else if (rbOficinaPrivada.isSelected()) {
            OficinaPrivada oficina = new OficinaPrivada();
            oficina.setPorPersonaDesdeTexto(txtCantidadPersona.getText());
            oficina.setIncluidasAlMesDesdeTexto(txtHoraDeReunionIncluida.getText());
            contratoCreado = oficina;

        } else {
            SalaReunion sala = new SalaReunion();
            sala.setHorasReunionDesdeTexto(txtHoraReservada.getText());
            sala.setServicioCafe(obtenerServicioCafeDesdeCheckBox());
            contratoCreado = sala;
        }

        // Cargamos los 6 datos comunes de ContratoEspacio en orden
        completarDatosContrato(contratoCreado, cliente);
        return contratoCreado;
    }

    //Validamos los chk para poder hacer la toma de informacion y sacar el valor
    private boolean obtenerCasilleroDesdeCheckBox() {
        boolean si = chkSiCasillero.isSelected();
        boolean no = chkNoCasillero.isSelected();

        if (!si && !no) {
            throw new IllegalArgumentException("Error: Debe indicar si incluye casillero (Sí o No).");
        }
        if (si && no) {
            throw new IllegalArgumentException("Error: Seleccione solo una opción para casillero (Sí o No).");
        }
        return si;
    }

    private boolean obtenerServicioCafeDesdeCheckBox() {
        boolean si = chkSiServicioCafe.isSelected();
        boolean no = chkNoServicioCafe.isSelected();

        if (!si && !no) {
            throw new IllegalArgumentException("Error : Debe indicar si incluye servicio de café (Sí o No).");
        }
        if (si && no) {
            throw new IllegalArgumentException("Error : Seleccione solo una opción para servicio de café (Sí o No).");
        }
        return si;
    }
}