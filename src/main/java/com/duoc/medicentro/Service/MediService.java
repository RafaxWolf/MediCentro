package com.duoc.medicentro.Service;

import com.duoc.medicentro.Conexion.ConnDB;
import com.duoc.medicentro.DAO.FarmacoDAO;
import com.duoc.medicentro.DAO.PersistenciaException;
import com.duoc.medicentro.Models.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MediService implements FarmacoDAO {
    private static final String SELECT = "SELECT f.*,p.rut,p.nombre_completo,p.fono FROM farmaco f JOIN paciente p ON p.id=f.paciente_id ORDER BY f.id DESC";

    @Override public List<Farmaco> obtenerTodo() throws PersistenciaException {
        List<Farmaco> lista=new ArrayList<>();
        try(Connection c=ConnDB.getConnection(); PreparedStatement ps=c.prepareStatement(SELECT); ResultSet r=ps.executeQuery()) {
            while(r.next()) {
                Paciente p=new Paciente(r.getInt("paciente_id"),r.getString("rut"),r.getString("nombre_completo"),r.getString("fono"));
                String tipo=r.getString("tipo"), estado=r.getString("estado");
                Farmaco f;
                if(MedicamentoReceta.TIPO.equals(tipo)) f=new MedicamentoReceta(r.getString("codigo_interno"),r.getString("nombre_comercial"),r.getString("lab_fabricante"),r.getInt("precio_base"),r.getInt("stock_disponible"),p,estado,r.getString("principio_activo"),r.getInt("dosis_mg"),r.getString("condicion_venta"));
                else if(FormulaMagistral.TIPO.equals(tipo)) f=new FormulaMagistral(r.getString("codigo_interno"),r.getString("nombre_comercial"),r.getString("lab_fabricante"),r.getInt("precio_base"),r.getInt("stock_disponible"),p,estado,r.getString("forma_farmaceutica"),r.getInt("dias_vigencia"));
                else if(Dermocosmetico.TIPO.equals(tipo)) f=new Dermocosmetico(r.getString("codigo_interno"),r.getString("nombre_comercial"),r.getString("lab_fabricante"),r.getInt("precio_base"),r.getInt("stock_disponible"),p,estado,r.getString("tipo_piel"),r.getInt("contenido"));
                else throw new SQLException("Tipo de producto desconocido: "+tipo);
                f.setId(r.getInt("id")); lista.add(f);
            }
            return lista;
        } catch(SQLException|IllegalArgumentException e){throw new PersistenciaException("No se pudieron cargar los productos: "+e.getMessage(),e);}
    }

    @Override public List<Paciente> obtenerPacientes() throws PersistenciaException {
        List<Paciente> lista=new ArrayList<>();
        try(Connection c=ConnDB.getConnection();PreparedStatement ps=c.prepareStatement("SELECT id,rut,nombre_completo,fono FROM paciente ORDER BY nombre_completo");ResultSet r=ps.executeQuery()){
            while(r.next())lista.add(new Paciente(r.getInt("id"),r.getString("rut"),r.getString("nombre_completo"),r.getString("fono"))); return lista;
        }catch(SQLException|IllegalArgumentException e){throw new PersistenciaException("No se pudieron cargar los pacientes: "+e.getMessage(),e);}
    }

    @Override public void insertar(Farmaco f) throws PersistenciaException { guardar(f,false); }
    @Override public void actualizar(Farmaco f) throws PersistenciaException { guardar(f,true); }
    private void guardar(Farmaco f,boolean editar) throws PersistenciaException {
        if(f==null)throw new PersistenciaException("Seleccione un producto.");
        if(editar&&f.esTerminal())throw new PersistenciaException("Los productos entregados ya no se pueden editar.");
        String sql=editar?"UPDATE farmaco SET tipo=?,nombre_comercial=?,lab_fabricante=?,precio_base=?,stock_disponible=?,paciente_id=?,principio_activo=?,dosis_mg=?,condicion_venta=?,forma_farmaceutica=?,dias_vigencia=?,tipo_piel=?,contenido=? WHERE id=?":"INSERT INTO farmaco(tipo,codigo_interno,nombre_comercial,lab_fabricante,precio_base,stock_disponible,paciente_id,estado,principio_activo,dosis_mg,condicion_venta,forma_farmaceutica,dias_vigencia,tipo_piel,contenido) VALUES(?,?,?,?,?,?,?,'Ingresado',?,?,?,?,?,?,?)";
        try(Connection c=ConnDB.getConnection()) {
            c.setAutoCommit(false);
            try {
                int pacienteId=guardarPaciente(c,f.getPaciente()); validarCapacidades(c,f,pacienteId,editar);
                try(PreparedStatement ps=c.prepareStatement(sql)) {
                    int i=1; ps.setString(i++,f.getTipo()); if(!editar)ps.setString(i++,f.getCodigoInterno());
                    ps.setString(i++,f.getNombre());ps.setString(i++,f.getLaboratorio());ps.setInt(i++,f.getPrecioBase());ps.setInt(i++,f.getStockDisponible());ps.setInt(i++,pacienteId);
                    if(editar)ps.setString(i++,f.getEstado());
                    asignarEspecificos(ps,i,f);
                    if(editar)ps.setInt(15,f.getId());
                    if(ps.executeUpdate()==0)throw new SQLException("No existe el registro que intenta modificar.");
                }
                c.commit();
            }catch(Exception e){c.rollback();throw e;}
        }catch(Exception e){throw new PersistenciaException("No se pudo "+(editar?"actualizar":"registrar")+" el producto: "+e.getMessage(),e);}
    }

    private int guardarPaciente(Connection c,Paciente p)throws SQLException {
        try(PreparedStatement find=c.prepareStatement("SELECT id FROM paciente WHERE rut=?")){find.setString(1,p.getRut());try(ResultSet r=find.executeQuery()){if(r.next()){int id=r.getInt(1);try(PreparedStatement up=c.prepareStatement("UPDATE paciente SET nombre_completo=?,fono=? WHERE id=?")){up.setString(1,p.getNombreCompleto());up.setString(2,p.getFono());up.setInt(3,id);up.executeUpdate();}return id;}}}
        try(PreparedStatement ps=c.prepareStatement("INSERT INTO paciente(rut,nombre_completo,fono) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){ps.setString(1,p.getRut());ps.setString(2,p.getNombreCompleto());ps.setString(3,p.getFono());ps.executeUpdate();try(ResultSet r=ps.getGeneratedKeys()){if(r.next())return r.getInt(1);}}
        throw new SQLException("No se pudo asignar identificador al paciente.");
    }

    private void validarCapacidades(Connection c,Farmaco f,int pacienteId,boolean editar)throws SQLException {
        String op=editar?" AND id<>?":"";
        try(PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM farmaco WHERE paciente_id=? AND estado<>'Entregado'"+op)){ps.setInt(1,pacienteId);if(editar)ps.setInt(2,f.getId());try(ResultSet r=ps.executeQuery()){r.next();if(r.getInt(1)>=4)throw new SQLException("El paciente ya tiene 4 productos activos; entregue uno antes de registrar otro.");}}
        int cap=f instanceof FormulaMagistral?5:f instanceof MedicamentoReceta?10:15;
        try(PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM farmaco WHERE tipo=? AND estado<>'Entregado'"+op)){ps.setString(1,f.getTipo());if(editar)ps.setInt(2,f.getId());try(ResultSet r=ps.executeQuery()){r.next();if(r.getInt(1)>=cap)throw new SQLException("Se alcanzó la capacidad activa de "+cap+" para "+f.getTipo()+".");}}
    }

    private void asignarEspecificos(PreparedStatement ps,int i,Farmaco f)throws SQLException {
        if(f instanceof MedicamentoReceta x){ps.setString(i++,x.getPrincipioActivo());ps.setInt(i++,x.getDosisMg());ps.setString(i++,x.getCondicionVenta());ps.setNull(i++,Types.VARCHAR);ps.setNull(i++,Types.INTEGER);ps.setNull(i++,Types.VARCHAR);ps.setNull(i,Types.INTEGER);}
        else if(f instanceof FormulaMagistral x){ps.setNull(i++,Types.VARCHAR);ps.setNull(i++,Types.INTEGER);ps.setNull(i++,Types.VARCHAR);ps.setString(i++,x.getForma());ps.setInt(i++,x.getDiasVigencia());ps.setNull(i++,Types.VARCHAR);ps.setNull(i,Types.INTEGER);}
        else if(f instanceof Dermocosmetico x){ps.setNull(i++,Types.VARCHAR);ps.setNull(i++,Types.INTEGER);ps.setNull(i++,Types.VARCHAR);ps.setNull(i++,Types.VARCHAR);ps.setNull(i++,Types.INTEGER);ps.setString(i++,x.getTipoPiel());ps.setInt(i,x.getContenido());}
    }

    @Override public void eliminar(int id)throws PersistenciaException {ejecutar("DELETE FROM farmaco WHERE id=? AND estado<>'Entregado'",id,"No se pudo eliminar el producto: solo se pueden eliminar registros no entregados.");}
    @Override public void avanzarEstado(int id)throws PersistenciaException {
        try(Connection c=ConnDB.getConnection();PreparedStatement q=c.prepareStatement("SELECT estado FROM farmaco WHERE id=?")){q.setInt(1,id);try(ResultSet r=q.executeQuery()){if(!r.next())throw new PersistenciaException("No existe el registro seleccionado.");int pos=Farmaco.ESTADOS.indexOf(r.getString(1));if(pos<0||pos==Farmaco.ESTADOS.size()-1)throw new PersistenciaException("El producto ya fue entregado.");try(PreparedStatement u=c.prepareStatement("UPDATE farmaco SET estado=? WHERE id=?")){u.setString(1,Farmaco.ESTADOS.get(pos+1));u.setInt(2,id);u.executeUpdate();}}}catch(SQLException e){throw new PersistenciaException("No se pudo avanzar el estado: "+e.getMessage(),e);}
    }
    private void ejecutar(String sql,int id,String mensaje)throws PersistenciaException {try(Connection c=ConnDB.getConnection();PreparedStatement ps=c.prepareStatement(sql)){ps.setInt(1,id);if(ps.executeUpdate()==0)throw new PersistenciaException(mensaje);}catch(SQLException e){throw new PersistenciaException(mensaje+" "+e.getMessage(),e);}}
}
