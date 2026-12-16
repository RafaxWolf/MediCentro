package com.duoc.medicentro.Models;

import java.time.LocalDate;
import java.util.List;

public abstract class Farmaco implements Etiquetable {
    public static final List<String> ESTADOS = List.of("Ingresado", "En preparación", "Listo para retiro", "Entregado");
    private int id;
    private String codigoInterno, nombre, laboratorio, estado;
    private int precioBase, stockDisponible;
    private Paciente paciente;

    protected Farmaco(String codigo, String nombre, String laboratorio, int precio, int stock, Paciente paciente, String estado) {
        setCodigoInterno(codigo); setNombre(nombre); setLaboratorio(laboratorio); setPrecioBase(precio);
        setStockDisponible(stock); setPaciente(paciente); setEstado(estado);
    }
    public int getId() { return id; }
    public void setId(int id) { if (id < 0) throw new IllegalArgumentException("El identificador no puede ser negativo."); this.id = id; }
    public String getCodigoInterno() { return codigoInterno; }
    public void setCodigoInterno(String v) { requerido(v, "El código"); if (!v.trim().matches("MED-[0-9]{4,8}")) throw new IllegalArgumentException("Use el formato MED- seguido de 4 a 8 dígitos (ejemplo: MED-0001)."); codigoInterno = v.trim().toUpperCase(); }
    public String getNombre() { return nombre; }
    public void setNombre(String v) { requerido(v, "El nombre comercial"); nombre = v.trim(); }
    public String getLaboratorio() { return laboratorio; }
    public void setLaboratorio(String v) { requerido(v, "El laboratorio"); laboratorio = v.trim(); }
    public int getPrecioBase() { return precioBase; }
    public void setPrecioBase(int v) { if (v <= 0) throw new IllegalArgumentException("El precio base debe ser mayor que cero."); precioBase = v; }
    public int getStockDisponible() { return stockDisponible; }
    public void setStockDisponible(int v) { if (v < 0) throw new IllegalArgumentException("El stock no puede ser negativo."); stockDisponible = v; }
    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente p) { if (p == null) throw new IllegalArgumentException("Seleccione o registre un paciente."); paciente = p; }
    public String getEstado() { return estado; }
    public void setEstado(String v) { if (!ESTADOS.contains(v)) throw new IllegalArgumentException("Seleccione un estado válido."); estado = v; }
    public abstract String getTipo();
    public abstract int calcularPrecio();
    public boolean esTerminal() { return "Entregado".equals(estado); }
    public String avanzarEstado() { int i = ESTADOS.indexOf(estado); if (i >= ESTADOS.size() - 1) throw new IllegalStateException("El despacho ya fue entregado."); estado = ESTADOS.get(i + 1); return estado; }
    protected static void requerido(String v, String campo) { if (v == null || v.isBlank()) throw new IllegalArgumentException(campo + " es obligatorio."); }
}
