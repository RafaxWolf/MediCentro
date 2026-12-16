package com.duoc.medicentro.Controller;

import com.duoc.medicentro.DAO.FarmacoDAO;
import com.duoc.medicentro.DAO.PersistenciaException;
import com.duoc.medicentro.Models.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.stage.Stage;
import javafx.scene.control.*;
import java.util.List;

public class FormController {
    @FXML private TextField codigo,nombre,laboratorio,precio,stock,rut,pacienteNombre,fono,principio,dosis,dias,contenido;
    @FXML private ComboBox<String> tipo,condicion,forma,piel;
    @FXML private ComboBox<Paciente> pacientes;
    @FXML private Label mensaje,etiqueta;
    @FXML private javafx.scene.layout.VBox camposReceta,camposFormula,camposDerma;
    private FarmacoDAO dao; private Farmaco original; private Stage stage; private boolean guardado;

    @FXML private void initialize(){tipo.setItems(FXCollections.observableArrayList(MedicamentoReceta.TIPO,FormulaMagistral.TIPO,Dermocosmetico.TIPO));condicion.setItems(FXCollections.observableArrayList("Receta simple","Receta retenida"));forma.setItems(FXCollections.observableArrayList("Crema","Jarabe","Cápsulas"));piel.setItems(FXCollections.observableArrayList("Seca","Mixta","Grasa","Sensible"));tipo.valueProperty().addListener((o,a,b)->actualizarTipo());pacientes.valueProperty().addListener((o,a,p)->{if(p!=null){rut.setText(p.getRut());pacienteNombre.setText(p.getNombreCompleto());fono.setText(p.getFono());}});}
    public void preparar(Farmaco f,FarmacoDAO dao){this.dao=dao;this.original=f;try{List<Paciente> ps=dao.obtenerPacientes();pacientes.setItems(FXCollections.observableArrayList(ps));}catch(PersistenciaException e){mensaje.setText(e.getMessage());}
        if(f==null){tipo.getSelectionModel().selectFirst();return;}codigo.setText(f.getCodigoInterno());codigo.setDisable(true);nombre.setText(f.getNombre());laboratorio.setText(f.getLaboratorio());precio.setText(String.valueOf(f.getPrecioBase()));stock.setText(String.valueOf(f.getStockDisponible()));Paciente p=f.getPaciente();for(Paciente x:pacientes.getItems())if(x.getId()==p.getId()){pacientes.getSelectionModel().select(x);break;}rut.setText(p.getRut());pacienteNombre.setText(p.getNombreCompleto());fono.setText(p.getFono());tipo.setValue(f.getTipo());
        if(f instanceof MedicamentoReceta x){principio.setText(x.getPrincipioActivo());dosis.setText(String.valueOf(x.getDosisMg()));condicion.setValue(x.getCondicionVenta());}
        if(f instanceof FormulaMagistral x){forma.setValue(x.getForma());dias.setText(String.valueOf(x.getDiasVigencia()));}
        if(f instanceof Dermocosmetico x){piel.setValue(x.getTipoPiel());contenido.setText(String.valueOf(x.getContenido()));}
    }
    private void actualizarTipo(){String t=tipo.getValue();camposReceta.setManaged(MedicamentoReceta.TIPO.equals(t));camposReceta.setVisible(MedicamentoReceta.TIPO.equals(t));camposFormula.setManaged(FormulaMagistral.TIPO.equals(t));camposFormula.setVisible(FormulaMagistral.TIPO.equals(t));camposDerma.setManaged(Dermocosmetico.TIPO.equals(t));camposDerma.setVisible(Dermocosmetico.TIPO.equals(t));}
    @FXML private void onGuardar(){try{Paciente p=crearPaciente();Farmaco f;
        if(MedicamentoReceta.TIPO.equals(tipo.getValue()))f=new MedicamentoReceta(valorCodigo(),txt(nombre,"nombre"),txt(laboratorio,"laboratorio"),numero(precio,"precio"),numero(stock,"stock"),p,original==null?"Ingresado":original.getEstado(),txt(principio,"principio activo"),numero(dosis,"dosis"),condicion.getValue());
        else if(FormulaMagistral.TIPO.equals(tipo.getValue()))f=new FormulaMagistral(valorCodigo(),txt(nombre,"nombre"),txt(laboratorio,"laboratorio"),numero(precio,"precio"),numero(stock,"stock"),p,original==null?"Ingresado":original.getEstado(),forma.getValue(),numero(dias,"días de vigencia"));
        else if(Dermocosmetico.TIPO.equals(tipo.getValue()))f=new Dermocosmetico(valorCodigo(),txt(nombre,"nombre"),txt(laboratorio,"laboratorio"),numero(precio,"precio"),numero(stock,"stock"),p,original==null?"Ingresado":original.getEstado(),piel.getValue(),numero(contenido,"contenido"));
        else throw new IllegalArgumentException("Seleccione el tipo de producto.");
        if(original==null)dao.insertar(f);else{f.setId(original.getId());dao.actualizar(f);}guardado=true;stage.close();
    }catch(IllegalArgumentException|PersistenciaException e){mensaje.setText(e.getMessage());}}
    private Paciente crearPaciente(){String r=rut.getText()==null?"":rut.getText().trim();if(r.isEmpty()){Paciente p=pacientes.getValue();if(p==null)throw new IllegalArgumentException("Seleccione un paciente o ingrese sus datos.");return p;}return new Paciente(0,r,txt(pacienteNombre,"nombre del paciente"),txt(fono,"teléfono"));}
    private String valorCodigo(){return original==null?txt(codigo,"código"):original.getCodigoInterno();}
    private static String txt(TextField f,String n){if(f.getText()==null||f.getText().isBlank())throw new IllegalArgumentException("El campo "+n+" es obligatorio.");return f.getText().trim();}
    private static int numero(TextField f,String n){try{return Integer.parseInt(txt(f,n));}catch(NumberFormatException e){throw new IllegalArgumentException("Ingrese un número entero válido para "+n+".");}}
    @FXML private void onCancelar(){stage.close();}
    public void setStage(Stage s){stage=s;} public boolean isGuardado(){return guardado;}
}
