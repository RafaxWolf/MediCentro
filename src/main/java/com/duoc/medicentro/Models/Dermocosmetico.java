package com.duoc.medicentro.Models;

import java.util.List;

public class Dermocosmetico extends Farmaco {
    public static final String TIPO="Producto dermocosmético";
    private String tipoPiel; private int contenido;
    public Dermocosmetico(String c,String n,String l,int p,int s,Paciente x,String e,String piel,int contenido){super(c,n,l,p,s,x,e);setTipoPiel(piel);setContenido(contenido);}
    public String getTipoPiel(){return tipoPiel;} public void setTipoPiel(String v){if(!List.of("Seca","Mixta","Grasa","Sensible").contains(v))throw new IllegalArgumentException("Seleccione un tipo de piel válido.");tipoPiel=v;}
    public int getContenido(){return contenido;} public void setContenido(int v){if(v<15||v>1000)throw new IllegalArgumentException("El contenido debe estar entre 15 y 1.000 ml/g.");contenido=v;}
    public String getTipo(){return TIPO;} public int calcularPrecio(){return getPrecioBase()-(contenido>200?Math.min(2000,getPrecioBase()):0);}
    public String generarEtiqueta(){return getNombre()+" | Piel "+tipoPiel+" | "+contenido+" ml/g | Uso externo";}
}
