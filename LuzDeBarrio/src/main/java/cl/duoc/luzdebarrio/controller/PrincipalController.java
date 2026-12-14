package cl.duoc.luzdebarrio.controller;

import cl.duoc.luzdebarrio.dao.PersistenciaException;

import cl.duoc.luzdebarrio.config.FabricaRepositorios;
import cl.duoc.luzdebarrio.repository.SesionFotograficaRepositorio;

import cl.duoc.luzdebarrio.model.SesionFotografica;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.control.TableRow;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

public class PrincipalController {

    private final SesionFotograficaRepositorio sesionRepositorio =
            FabricaRepositorios.crearSesionRepositorio();

    private final ObservableList<SesionFotografica> sesiones =
            FXCollections.observableArrayList();

    private final FilteredList<SesionFotografica> sesionesFiltradas =
            new FilteredList<>(sesiones, sesion -> true);

    private final NumberFormat formatoMoneda =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("es-CL")
            );

    @FXML
    private TextField campoBusqueda;

    @FXML
    private TableView<SesionFotografica> tablaSesiones;

    @FXML
    private TableColumn<SesionFotografica, String> columnaCodigo;

    @FXML
    private TableColumn<SesionFotografica, String> columnaTipo;

    @FXML
    private TableColumn<SesionFotografica, String> columnaCliente;

    @FXML
    private TableColumn<SesionFotografica, String> columnaDescripcion;

    @FXML
    private TableColumn<SesionFotografica, String> columnaEstado;

    @FXML
    private TableColumn<SesionFotografica, String> columnaValor;

    @FXML
    private Label etiquetaMensaje;

    @FXML
    public void initialize() {
        configurarTabla();

        tablaSesiones.setItems(sesionesFiltradas);

        campoBusqueda.textProperty().addListener(
                (observable, anterior, nuevo) ->
                        aplicarFiltro(nuevo)
        );

        cargarSesiones();
    }

    private void configurarTabla() {
        columnaCodigo.setCellValueFactory(
                datos -> new SimpleStringProperty(
                        datos.getValue().getCodigo()
                )
        );

        columnaTipo.setCellValueFactory(
                datos -> new SimpleStringProperty(
                        datos.getValue().getTipo()
                )
        );

        columnaCliente.setCellValueFactory(
                datos -> new SimpleStringProperty(
                        datos.getValue()
                                .getCliente()
                                .getNombre()
                )
        );

        columnaDescripcion.setCellValueFactory(
                datos -> new SimpleStringProperty(
                        datos.getValue().getDescripcion()
                )
        );

        columnaEstado.setCellValueFactory(
                datos -> new SimpleStringProperty(
                        datos.getValue()
                                .getEstado()
                                .toString()
                )
        );

        columnaValor.setCellValueFactory(
                datos -> new SimpleStringProperty(
                        formatoMoneda.format(
                                datos.getValue().calcularValor()
                        )
                )
        );

        tablaSesiones.setRowFactory(tabla -> new TableRow<>() {
            @Override
            protected void updateItem(SesionFotografica sesion, boolean vacia) {
                super.updateItem(sesion, vacia);

                getStyleClass().removeAll(
                        "fila-registrado",
                        "fila-en-proceso",
                        "fila-listo",
                        "fila-cerrado"
                );

                if (vacia || sesion == null || sesion.getEstado() == null) {
                    return;
                }

                switch (sesion.getEstado()) {
                    case REGISTRADO -> getStyleClass().add("fila-registrado");
                    case EN_PROCESO -> getStyleClass().add("fila-en-proceso");
                    case LISTO -> getStyleClass().add("fila-listo");
                    case CERRADO -> getStyleClass().add("fila-cerrado");
                }
            }
        });
    }
    private void cargarSesiones() {
        try {
            sesiones.setAll(sesionRepositorio.obtenerTodas());

            etiquetaMensaje.setText("");

        } catch (PersistenciaException ex) {
            sesiones.clear();
            etiquetaMensaje.setText(ex.getMessage());
        }
    }

    private void aplicarFiltro(String texto) {
        if (texto == null || texto.isBlank()) {
            sesionesFiltradas.setPredicate(
                    sesion -> true
            );

            return;
        }

        String filtro = texto
                .trim()
                .toLowerCase();

        sesionesFiltradas.setPredicate(
                sesion ->
                        sesion.getCodigo()
                                .toLowerCase()
                                .contains(filtro)
                                ||
                                sesion.getCliente()
                                        .getNombre()
                                        .toLowerCase()
                                        .contains(filtro)
        );
    }

    @FXML
    private void abrirNuevaSesion() {
        abrirFormulario(null);
    }

    @FXML
    private void editarSesion() {
        SesionFotografica seleccionada =
                tablaSesiones
                        .getSelectionModel()
                        .getSelectedItem();

        if (seleccionada == null) {
            etiquetaMensaje.setText(
                    "Selecciona una sesión para editar."
            );
            return;
        }

        abrirFormulario(seleccionada);
    }

    @FXML
    private void eliminarSesion() {
        SesionFotografica seleccionada =
                tablaSesiones
                        .getSelectionModel()
                        .getSelectedItem();

        if (seleccionada == null) {
            etiquetaMensaje.setText(
                    "Selecciona una sesión para eliminar."
            );
            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Deseas eliminar la sesión "
                        + seleccionada.getCodigo()
                        + "?",
                ButtonType.YES,
                ButtonType.NO
        );

        confirmacion.setTitle(
                "Confirmar eliminación"
        );

        confirmacion.setHeaderText(
                "Eliminar sesión fotográfica"
        );

        if (confirmacion.showAndWait()
                .orElse(ButtonType.NO)
                != ButtonType.YES) {
            return;
        }

        try {
            sesionRepositorio.eliminar(seleccionada.getCodigo());


            cargarSesiones();

            etiquetaMensaje.setText(
                    "Sesión eliminada correctamente."
            );

        } catch (PersistenciaException ex) {
            etiquetaMensaje.setText(
                    ex.getMessage()
            );
        }
    }

    private void abrirFormulario(
            SesionFotografica sesion
    ) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/cl/duoc/luzdebarrio/formulario-sesion.fxml"
                    )
            );

            Parent raiz = loader.load();

            FormularioSesionController controller =
                    loader.getController();

            if (sesion != null) {
                controller.setSesionEditar(sesion);
            }

            Stage ventana = new Stage();

            ventana.setTitle(
                    sesion == null
                            ? "Nueva sesión"
                            : "Editar sesión"
            );

            ventana.setScene(
                    new Scene(raiz)
            );

            ventana.initOwner(
                    tablaSesiones
                            .getScene()
                            .getWindow()
            );

            ventana.initModality(
                    Modality.WINDOW_MODAL
            );

            ventana.setResizable(false);
            ventana.showAndWait();

            if (controller.isGuardado()) {
                cargarSesiones();

                etiquetaMensaje.setText(
                        sesion == null
                                ? "Sesión registrada correctamente."
                                : "Sesión actualizada correctamente."
                );
            }

        } catch (IOException ex) {
            etiquetaMensaje.setText(
                    "No fue posible abrir el formulario."
            );
        }
    }
}