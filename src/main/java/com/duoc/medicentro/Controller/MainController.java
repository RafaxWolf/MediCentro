package com.duoc.medicentro.Controller;

import com.duoc.medicentro.App;
import com.duoc.medicentro.DAO.FarmacoDAO;
import com.duoc.medicentro.DAO.PersistenciaException;
import com.duoc.medicentro.Service.MediService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.util.Callback;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.List;
import com.duoc.medicentro.Models.*;
import javafx.scene.Parent;

public class MainController {

    private final FarmacoDAO dao = new MediService();

    @FXML private TableView<Farmaco> tabla;
    @FXML private TableColumn<Farmaco,String> colCodigo,colTipo,colNombre,colPaciente,colEstado;
    @FXML private TableColumn<Farmaco,Integer> colValor;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Label lblMensaje,lblCantidad,lblTotal;
    private final javafx.collections.ObservableList<Farmaco> datos=FXCollections.observableArrayList();
    private FilteredList<Farmaco> filtrados;
    private final NumberFormat moneda=NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML private void initialize() {
        colCodigo.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getCodigoInterno()));
        colTipo.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getTipo()));
        colNombre.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getNombre()));
        colPaciente.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getPaciente().getNombreCompleto()));
        colEstado.setCellValueFactory(v->new SimpleStringProperty(v.getValue().getEstado()));
        colValor.setCellValueFactory(v->new SimpleIntegerProperty(v.getValue().calcularPrecio()).asObject());
        colValor.setCellFactory(c->new TableCell<Farmaco,Integer>(){@Override protected void updateItem(Integer n,boolean empty){super.updateItem(n,empty);setText(empty||n==null?null:moneda.format(n));}});
        tabla.setRowFactory(t->new TableRow<Farmaco>(){@Override protected void updateItem(Farmaco f,boolean empty){super.updateItem(f,empty);getStyleClass().removeAll("estado-ingresado","estado-preparacion","estado-listo","estado-entregado");if(!empty&&f!=null){if("Ingresado".equals(f.getEstado()))getStyleClass().add("estado-ingresado");else if("En preparación".equals(f.getEstado()))getStyleClass().add("estado-preparacion");else if("Listo para retiro".equals(f.getEstado()))getStyleClass().add("estado-listo");else getStyleClass().add("estado-entregado");}}});
        cbFiltroTipo.setItems(FXCollections.observableArrayList("Todos",MedicamentoReceta.TIPO,FormulaMagistral.TIPO,Dermocosmetico.TIPO));cbFiltroTipo.getSelectionModel().selectFirst();
        filtrados=new FilteredList<>(datos,f->true);tabla.setItems(filtrados);
        txtBuscar.textProperty().addListener((o,a,b)->aplicarFiltros());cbFiltroTipo.valueProperty().addListener((o,a,b)->aplicarFiltros());
        recargar();
    }
    private void aplicarFiltros(){String q=txtBuscar.getText()==null?"":txtBuscar.getText().toLowerCase(Locale.ROOT);String tipo=cbFiltroTipo.getValue();filtrados.setPredicate(f->("Todos".equals(tipo)||f.getTipo().equals(tipo))&&(f.getCodigoInterno().toLowerCase(Locale.ROOT).contains(q)||f.getPaciente().getRut().toLowerCase(Locale.ROOT).contains(q)||f.getPaciente().getNombreCompleto().toLowerCase(Locale.ROOT).contains(q)));}
    private void recargar(){try{datos.setAll(dao.obtenerTodo());aplicarFiltros();lblCantidad.setText("Registros: "+datos.size());int total=datos.stream().mapToInt(Farmaco::calcularPrecio).sum();lblTotal.setText("Total: "+moneda.format(total));lblMensaje.setText("Conectado a la base de datos.");}catch(PersistenciaException e){lblMensaje.setText(e.getMessage());}}
    @FXML private void onNuevo(){abrirFormulario(null);}
    @FXML private void onEditar(){Farmaco f=tabla.getSelectionModel().getSelectedItem();if(f==null){lblMensaje.setText("Seleccione un producto para editar.");return;}if(f.esTerminal()){lblMensaje.setText("Los productos entregados ya no se pueden editar.");return;}abrirFormulario(f);}
    private void abrirFormulario(Farmaco f){try{FXMLLoader loader=new FXMLLoader(App.class.getResource("form-view.fxml"));Parent root=loader.load();FormController controller=loader.getController();controller.preparar(f,dao);Stage dialog=new Stage();dialog.initOwner(tabla.getScene().getWindow());dialog.initModality(Modality.APPLICATION_MODAL);dialog.setTitle(f==null?"Nuevo despacho":"Editar despacho "+f.getCodigoInterno());Scene scene=new Scene(root);scene.getStylesheets().add(App.class.getResource("medicentro.css").toExternalForm());dialog.setScene(scene);controller.setStage(dialog);dialog.showAndWait();if(controller.isGuardado())recargar();}catch(Exception e){lblMensaje.setText("No se pudo abrir el formulario: "+e.getMessage());}}
    @FXML private void onEliminar(){Farmaco f=tabla.getSelectionModel().getSelectedItem();if(f==null){lblMensaje.setText("Seleccione un producto para eliminar.");return;}if(f.esTerminal()){lblMensaje.setText("Los productos entregados ya no se pueden eliminar.");return;}Alert a=new Alert(Alert.AlertType.CONFIRMATION,"¿Eliminar el despacho "+f.getCodigoInterno()+"?",ButtonType.CANCEL,ButtonType.OK);a.setHeaderText("Confirmar eliminación");if(a.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK)try{dao.eliminar(f.getId());recargar();}catch(PersistenciaException e){lblMensaje.setText(e.getMessage());}}
    @FXML private void onAvanzar(){Farmaco f=tabla.getSelectionModel().getSelectedItem();if(f==null){lblMensaje.setText("Seleccione un producto para avanzar su estado.");return;}if(f.esTerminal()){lblMensaje.setText("El despacho ya fue entregado.");return;}int actual=Farmaco.ESTADOS.indexOf(f.getEstado());if(actual==1){Alert etiqueta=new Alert(Alert.AlertType.INFORMATION,"Etiqueta de rotulado:\n\n"+f.generarEtiqueta(),ButtonType.OK);etiqueta.setHeaderText("Imprimir o revisar etiqueta antes de dejar listo el producto");etiqueta.showAndWait();}try{dao.avanzarEstado(f.getId());recargar();}catch(PersistenciaException e){lblMensaje.setText(e.getMessage());}}
}
