package cl.duoc.luzdebarrio.controller;

import cl.duoc.luzdebarrio.config.FabricaRepositorios;
import cl.duoc.luzdebarrio.repository.ClienteRepositorio;
import cl.duoc.luzdebarrio.repository.SesionFotograficaRepositorio;
import cl.duoc.luzdebarrio.dao.PersistenciaException;
import cl.duoc.luzdebarrio.model.Cliente;
import cl.duoc.luzdebarrio.model.EstadoSesion;
import cl.duoc.luzdebarrio.model.SesionFotografica;
import cl.duoc.luzdebarrio.model.SesionProductos;
import cl.duoc.luzdebarrio.model.SesionRetrato;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormularioSesionController {

    private final ClienteRepositorio clienteRepositorio =
            FabricaRepositorios.crearClienteRepositorio();

    private final SesionFotograficaRepositorio sesionRepositorio =
            FabricaRepositorios.crearSesionRepositorio();

    private SesionFotografica sesionEditar;

    private boolean guardado;

    @FXML
    private TextField campoCodigoSesion;

    @FXML
    private TextField campoDescripcion;

    @FXML
    private ComboBox<String> comboTipo;

    @FXML
    private ComboBox<EstadoSesion> comboEstado;

    @FXML
    private ComboBox<Cliente> comboCliente;

    @FXML
    private CheckBox checkNuevoCliente;

    @FXML
    private TextField campoCodigoCliente;

    @FXML
    private TextField campoNombreCliente;

    @FXML
    private TextField campoPersonas;

    @FXML
    private TextField campoFotografias;

    @FXML
    private TextField campoProductos;

    @FXML
    private TextField campoFondos;

    @FXML
    private Label etiquetaMensaje;

    @FXML
    public void initialize() {
        comboTipo.setItems(
                FXCollections.observableArrayList(
                        "Retrato",
                        "Productos"
                )
        );

        comboEstado.setItems(
                FXCollections.observableArrayList(
                        EstadoSesion.values()
                )
        );

        comboEstado.setValue(
                EstadoSesion.REGISTRADO
        );

        comboEstado.setDisable(true);

        cargarClientes();
        actualizarModoCliente();
        actualizarCamposTipo();
    }

    private void cargarClientes() {
        try {
            comboCliente.setItems(
                    FXCollections.observableArrayList(
                            clienteRepositorio.obtenerTodos()
                    )
            );

            if (!comboCliente.getItems().isEmpty()) {
                comboCliente
                        .getSelectionModel()
                        .selectFirst();
            }

        } catch (PersistenciaException ex) {
            etiquetaMensaje.setText(
                    ex.getMessage()
            );
        }
    }

    public void setSesionEditar(
            SesionFotografica sesion
    ) {
        this.sesionEditar = sesion;

        campoCodigoSesion.setText(
                sesion.getCodigo()
        );

        campoCodigoSesion.setDisable(true);

        campoDescripcion.setText(
                sesion.getDescripcion()
        );

        comboTipo.setValue(
                sesion.getTipo()
        );

        comboEstado.setValue(
                sesion.getEstado()
        );

        comboEstado.setDisable(false);

        seleccionarCliente(
                sesion.getCliente().getCodigo()
        );

        if (sesion instanceof SesionRetrato retrato) {
            campoPersonas.setText(
                    String.valueOf(
                            retrato.getPersonasParticipantes()
                    )
            );

            campoFotografias.setText(
                    String.valueOf(
                            retrato.getFotografiasEditadas()
                    )
            );
        }

        if (sesion instanceof SesionProductos productos) {
            campoProductos.setText(
                    String.valueOf(
                            productos.getProductosFotografiados()
                    )
            );

            campoFondos.setText(
                    String.valueOf(
                            productos.getFondosUtilizados()
                    )
            );
        }

        actualizarCamposTipo();
    }

    private void seleccionarCliente(
            String codigo
    ) {
        comboCliente.getItems()
                .stream()
                .filter(
                        cliente ->
                                cliente.getCodigo()
                                        .equals(codigo)
                )
                .findFirst()
                .ifPresent(
                        cliente ->
                                comboCliente
                                        .getSelectionModel()
                                        .select(cliente)
                );
    }

    @FXML
    private void actualizarModoCliente() {
        boolean nuevo =
                checkNuevoCliente.isSelected();

        comboCliente.setDisable(nuevo);

        campoCodigoCliente.setDisable(!nuevo);
        campoNombreCliente.setDisable(!nuevo);
    }

    @FXML
    private void actualizarCamposTipo() {
        String tipo = comboTipo.getValue();

        boolean retrato =
                "Retrato".equals(tipo);

        boolean productos =
                "Productos".equals(tipo);

        campoPersonas.setDisable(!retrato);
        campoFotografias.setDisable(!retrato);

        if (!retrato) {
            campoPersonas.clear();
            campoFotografias.clear();
        }

        campoProductos.setDisable(!productos);
        campoFondos.setDisable(!productos);
        if (!productos) {
            campoProductos.clear();
            campoFondos.clear();
        }
    }

    @FXML
    private void guardar() {
        try {
            String codigo =
                    campoCodigoSesion
                            .getText()
                            .trim();

            String descripcion =
                    campoDescripcion
                            .getText()
                            .trim();

            String tipo =
                    comboTipo.getValue();

            if (tipo == null) {
                throw new IllegalArgumentException(
                        "Debes seleccionar un tipo de sesión."
                );
            }

            boolean nuevoCliente =
                    checkNuevoCliente.isSelected();

            Cliente cliente =
                    obtenerCliente();
            if (sesionEditar == null
                    && sesionRepositorio.existeCodigo(codigo)) {

                throw new IllegalArgumentException(
                        "Ya existe una sesión con ese código."
                );
            }

            SesionFotografica sesion =
                    construirSesion(
                            codigo,
                            descripcion,
                            tipo,
                            cliente
                    );

            if (nuevoCliente) {
                clienteRepositorio.registrar(cliente);
            }

            if (sesionEditar == null) {
                sesionRepositorio.registrar(sesion);
            } else {
                sesionRepositorio.actualizar(sesion);
            }
            guardado = true;
            cerrarVentana();

        } catch (IllegalArgumentException
                 | PersistenciaException ex) {

            etiquetaMensaje.setText(
                    ex.getMessage()
            );
        }
    }

    private Cliente obtenerCliente() {
        if (checkNuevoCliente.isSelected()) {
            return new Cliente(
                    campoCodigoCliente
                            .getText()
                            .trim(),
                    campoNombreCliente
                            .getText()
                            .trim()
            );
        }

        Cliente cliente =
                comboCliente.getValue();

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar un cliente."
            );
        }

        return cliente;
    }

    private SesionFotografica construirSesion(
            String codigo,
            String descripcion,
            String tipo,
            Cliente cliente
    ) {
        if ("Retrato".equals(tipo)) {

            int personas = leerEntero(
                    campoPersonas,
                    "personas participantes"
            );

            int fotografias = leerEntero(
                    campoFotografias,
                    "fotografías editadas"
            );

            if (sesionEditar == null) {
                return new SesionRetrato(
                        codigo,
                        descripcion,
                        cliente,
                        personas,
                        fotografias
                );
            }

            return new SesionRetrato(
                    codigo,
                    descripcion,
                    sesionEditar.getFechaRegistro(),
                    comboEstado.getValue(),
                    cliente,
                    personas,
                    fotografias
            );
        }

        int productos = leerEntero(
                campoProductos,
                "productos fotografiados"
        );

        int fondos = leerEntero(
                campoFondos,
                "fondos utilizados"
        );

        if (sesionEditar == null) {
            return new SesionProductos(
                    codigo,
                    descripcion,
                    cliente,
                    productos,
                    fondos
            );
        }

        return new SesionProductos(
                codigo,
                descripcion,
                sesionEditar.getFechaRegistro(),
                comboEstado.getValue(),
                cliente,
                productos,
                fondos
        );
    }

    private int leerEntero(
            TextField campo,
            String nombre
    ) {
        String texto =
                campo.getText().trim();

        if (texto.isBlank()) {
            throw new IllegalArgumentException(
                    "Debes ingresar "
                            + nombre
                            + "."
            );
        }

        try {
            return Integer.parseInt(texto);

        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "El valor de "
                            + nombre
                            + " debe ser numérico."
            );
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage ventana =
                (Stage) campoCodigoSesion
                        .getScene()
                        .getWindow();

        ventana.close();
    }

    public boolean isGuardado() {
        return guardado;
    }
}