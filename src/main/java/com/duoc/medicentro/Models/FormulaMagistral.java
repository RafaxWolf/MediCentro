package com.duoc.medicentro.Models;

import java.time.LocalDate;
import java.util.List;

public class FormulaMagistral extends Farmaco {
    public static final String TIPO="Fórmula magistral";
    private String forma; private int diasVigencia;
    public FormulaMagistral(String c,String n,String l,int p,int s,Paciente x,String e,String forma,int dias){super(c,n,l,p,s,x,e);setForma(forma);setDiasVigencia(dias);}
    public String getForma(){return forma;} public void setForma(String v){if(!List.of("Crema","Jarabe","Cápsulas").contains(v))throw new IllegalArgumentException("Seleccione crema, jarabe o cápsulas.");forma=v;}
    public int getDiasVigencia(){return diasVigencia;} public void setDiasVigencia(int v){if(v<7||v>90)throw new IllegalArgumentException("La vigencia debe estar entre 7 y 90 días.");diasVigencia=v;}
    public String getTipo(){return TIPO;} public int calcularPrecio(){return getPrecioBase()+4500+("Cápsulas".equals(forma)?1000:0);}
    public String generarEtiqueta(){return getNombre()+" | "+forma+" | Vence: "+LocalDate.now().plusDays(diasVigencia);}
}
