package com.duoc.medicentro.Models;

public class Paciente {
    private int id;
    private String rut;
    private String nombreCompleto;
    private String fono;

    public Paciente(int id, String rut, String nombreCompleto, String fono) {
        setId(id); setRut(rut); setNombreCompleto(nombreCompleto); setFono(fono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) { if(id<0) throw new IllegalArgumentException("El id del paciente no puede ser negativo."); this.id = id; }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) { Farmaco.requerido(rut,"El RUT"); if(!rut.trim().matches("(?i)[0-9]{7,8}-[0-9k]")) throw new IllegalArgumentException("Ingrese el RUT con formato 12345678-9."); this.rut = rut.trim().toUpperCase(); }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) { Farmaco.requerido(nombreCompleto,"El nombre del paciente"); this.nombreCompleto = nombreCompleto.trim(); }

    public String getFono() {
        return fono;
    }

    public void setFono(String fono) { Farmaco.requerido(fono,"El teléfono"); if(!fono.matches("[0-9]{9}")) throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos."); this.fono = fono; }
    @Override public String toString() { return nombreCompleto + " · " + rut; }
}
