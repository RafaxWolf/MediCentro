package com.duoc.medicentro.Models;

public class MedicamentoReceta extends Farmaco {
    public static final String TIPO = "Medicamento con receta";
    private String principioActivo, condicionVenta;
    private int dosisMg;
    public MedicamentoReceta(String c,String n,String l,int p,int s,Paciente x,String e,String activo,int dosis,String condicion) { super(c,n,l,p,s,x,e); setPrincipioActivo(activo); setDosisMg(dosis); setCondicionVenta(condicion); }
    public String getPrincipioActivo(){return principioActivo;} public void setPrincipioActivo(String v){requerido(v,"El principio activo");principioActivo=v.trim();}
    public int getDosisMg(){return dosisMg;} public void setDosisMg(int v){if(v<1||v>2000)throw new IllegalArgumentException("La dosis debe estar entre 1 y 2.000 mg.");dosisMg=v;}
    public String getCondicionVenta(){return condicionVenta;} public void setCondicionVenta(String v){if(!java.util.List.of("Receta simple","Receta retenida").contains(v))throw new IllegalArgumentException("Seleccione receta simple o receta retenida.");condicionVenta=v;}
    public String getTipo(){return TIPO;} public int calcularPrecio(){return getPrecioBase()+("Receta retenida".equals(condicionVenta)?1500:0);}
    public String generarEtiqueta(){return getNombre()+" | "+principioActivo+" "+dosisMg+" mg"+("Receta retenida".equals(condicionVenta)?" | Venta con receta retenida":"");}
}
