package org.example.testvisualcoworkingnodoone.main_controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.testvisualcoworkingnodoone.dao.ContratoEspacioDAO;
import org.example.testvisualcoworkingnodoone.dao.ContratoEspacioDAOImpl;
import org.example.testvisualcoworkingnodoone.dao.PersistenciaException;
import org.example.testvisualcoworkingnodoone.model.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class ControlMain {

    //Creamos primero las figuras con sus id para copnectarlos y que los botones como el buscador cumplan su funcion

    //Colocamos el buscador

    @FXML
    private TextField txtBuscador;

    //Luego creamos la tabla y sus columnas para poder acceder a sus datos

    @FXML
    private TableView<ContratoEspacio> tblVista;

    //Sus columnas respectivas son :

    @FXML
    private TableColumn<ContratoEspacio,String> colId;

    @FXML
    private TableColumn<ContratoEspacio,String> colTipoOficina;

    @FXML
    private TableColumn<ContratoEspacio,String> colCliente;

    @FXML
    private TableColumn<ContratoEspacio,String> colEstado;

    @FXML
    private TableColumn<ContratoEspacio,String> colPrecioTtoal;

    //Los botones para hacer los ajustes en la tabla con el fundamento crud

    @FXML
    private Button bttnAgregar;

    @FXML
    private Button bttnEditar;

    @FXML
    private Button bttnEliminar;

    //El mensaje que muestre en pantalla lo que este correcto o malo

    @FXML
    private Label lblMensajeCoworking;


    //Agregamos el elemento ObservableList

    private ObservableList<ContratoEspacio> listaContratos = FXCollections.observableArrayList();
    private FilteredList<ContratoEspacio> listaFiltrada = new FilteredList<>(listaContratos, p -> true);

    private ContratoEspacioDAO contrato = new ContratoEspacioDAOImpl();



    @FXML
    public void initialize() {
        configurarColumnas();
        configurarEstilosFilas();
        tblVista.setItems(listaFiltrada);
        configurarBuscador();
        cargarTabla();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getIdContrato()));

        colTipoOficina.setCellValueFactory(celda -> {
            ContratoEspacio c = celda.getValue();
            String tipo = "Desconocido";
            if (c instanceof PuestoFlexible) {
                tipo = "Horario flexible";
            } else if (c instanceof OficinaPrivada) {
                tipo = "Oficina privada";
            } else if (c instanceof SalaReunion) {
                tipo = "Sala de reuniones";
            }
            return new SimpleStringProperty(tipo);
        });

        colCliente.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getCliente().getNombre()));

        colEstado.setCellValueFactory(celda ->
                new SimpleStringProperty(celda.getValue().getEstadoContrato().name()));

        colPrecioTtoal.setCellValueFactory(celda ->
                new SimpleStringProperty("$" + celda.getValue().calcularValor()));
    }

    //Absorbe los datos requeridos para la tabla y las coloca en su seleccion
    private void cargarTabla() {
        try {
            List<ContratoEspacio> datos = contrato.obtenerTodos();
            listaContratos.setAll(datos);
        } catch (PersistenciaException e) {
            lblMensajeCoworking.setText("Error al cargar los contratos: " + e.getMessage());
        }
    }

    @FXML
    private void onAgregar() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        ContratoEspacio seleccionado = tblVista.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            lblMensajeCoworking.setText("Seleccione un contrato de la tabla para editar.");
            return;
        }

        if (seleccionado.getEstadoContrato() == EstadoContrato.TERMINADO) {
            lblMensajeCoworking.setText("Un contrato TERMINADO no se puede editar.");
            return;
        }

        abrirFormulario(seleccionado);
    }


    //Aca procedemos a abrir el formulario para poder asignar valores
    private void abrirFormulario(ContratoEspacio contratoEditar) {
        //Llamamos a formulario y con Loader accedemos a ese con su controlador
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/testvisualcoworkingnodoone/formulario-view.fxml")
            );
            Parent root = loader.load();

            // Aca ejecutamos el segundo controlador para hacerlo funcionar
            CrudController crudController = loader.getController();

            if (contratoEditar != null) {
                crudController.cargarContratoParaEditar(contratoEditar);
            }

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    java.util.Objects.requireNonNull(
                            getClass().getResource("/org/example/testvisualcoworkingnodoone/estilos.css")
                    ).toExternalForm()
            );

            Stage stage = new Stage();
            stage.setTitle(contratoEditar == null ? "Nuevo Contrato" : "Editar Contrato");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL); // Bloquea la ventana trasera
            stage.setResizable(false);
            stage.showAndWait(); // Espera hasta que se cierre el formulario

            // Al cerrarse el formulario, refrescamos la tabla con los cambios guardados
            cargarTabla();

        } catch (IOException e) {
            lblMensajeCoworking.setText("Error al abrir el formulario: " + e.getMessage());
        }
    }


    //El que genera la alerta de eliminar donde consulta una confirmacion o si desea cancelar con un mensaje en alert emergente

    //Esto busca una confirmacion
    @FXML
    private void onEliminar() {
        ContratoEspacio seleccionado = tblVista.getSelectionModel().getSelectedItem();

        // Validación: si no hay una fila seleccionada en la tabla, avisa en el Label y detiene
        if (seleccionado == null) {
            lblMensajeCoworking.setText("Seleccione un contrato de la tabla para eliminar.");
            return;
        }

        // Validamos la regla R1 que si un contrato ya termino no se debe eliminar
        if (seleccionado.getEstadoContrato() == EstadoContrato.TERMINADO) {
            lblMensajeCoworking.setText("Un contrato TERMINADO no se puede eliminar.");
            return;
        }

        // Ventana pequeña de confirmación con "Confirmar" y "Cancelar"
        Alert ventanaConfirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        ventanaConfirmacion.setTitle("Eliminar contrato");
        ventanaConfirmacion.setHeaderText("¿Desea eliminar el contrato " + seleccionado.getIdContrato() + "?");
        ventanaConfirmacion.setContentText("Cliente: " + seleccionado.getCliente().getNombre());

        ButtonType btnConfirmar = new ButtonType("Confirmar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        ventanaConfirmacion.getButtonTypes().setAll(btnConfirmar, btnCancelar);
        Optional<ButtonType> respuesta = ventanaConfirmacion.showAndWait();

        // Si pulsa "Confirmar", elimina en BD y refresca la tabla; si pulsa "Cancelar", solo cierra
        if (respuesta.isPresent() && respuesta.get() == btnConfirmar) {
            try {
                contrato.eliminar(seleccionado.getIdContrato());
                cargarTabla();
                lblMensajeCoworking.setText("Contrato " + seleccionado.getIdContrato() + " eliminado correctamente.");
            } catch (PersistenciaException e) {
                lblMensajeCoworking.setText("Error al eliminar: " + e.getMessage());
            }
        }
    }

    //Algoritmo de buscador para encontrar por el identificador piso, como su nombre/razón social, RUT o correo

    private void configurarBuscador() {
        txtBuscador.textProperty().addListener((obs, textoAnterior, textoNuevo) -> {
            String busqueda = (textoNuevo == null) ? "" : textoNuevo.trim().toLowerCase();

            listaFiltrada.setPredicate(c -> {
                if (busqueda.isEmpty()) {
                    return true;
                }

                String id = c.getIdContrato().toLowerCase();
                String rut = c.getCliente().getRutCliente().toLowerCase();
                String nombre = c.getCliente().getNombre().toLowerCase();
                String correo = c.getCliente().getCorreo().toLowerCase();

                // 1. Si empieza con "nd", busca por identificador de contrato/piso
                if (busqueda.startsWith("nd")) {
                    return id.contains(busqueda);
                }

                // 2. Si contiene "@", busca por correo
                if (busqueda.contains("@")) {
                    return correo.contains(busqueda);
                }

                // 3. Si empieza con un número, prioriza RUT (limpiando puntos por si el usuario los escribe)
                if (Character.isDigit(busqueda.charAt(0))) {
                    String busquedaSinPuntos = busqueda.replace(".", "");
                    return rut.contains(busquedaSinPuntos) || id.contains(busqueda);
                }

                // 4. Por defecto (letras), busca en nombre/razón social o correo
                return nombre.contains(busqueda) || correo.contains(busqueda);
            });
        });
    }

    //Para cumplir la regla cada fila tendra un cambio de color usando css para destavar cada estado diferente del momento

    private void configurarEstilosFilas() {
        tblVista.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(ContratoEspacio item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll(
                        "fila-solicitado",
                        "fila-vigente",
                        "fila-en-renovacion",
                        "fila-terminado"
                );

                if (!empty && item != null && item.getEstadoContrato() != null) {
                    switch (item.getEstadoContrato()) {
                        case SOLICITADO -> getStyleClass().add("fila-solicitado");
                        case VIGENTE -> getStyleClass().add("fila-vigente");
                        case EN_RENOVACION -> getStyleClass().add("fila-en-renovacion");
                        case TERMINADO -> getStyleClass().add("fila-terminado");
                    }
                }
            }
        });
    }
}