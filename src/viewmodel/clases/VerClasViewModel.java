package viewmodel.clases;

import model.clases.Clase;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;
import java.util.ArrayList;

public class VerClasViewModel {

    public interface Callback {
        void onSuccess(String mensaje);
        void onError(String mensaje);
    }

    public List<String> obtenerNombresClases() {
        List<String> nombres_clases = new ArrayList<>();
        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        try {
            List<Clase> clases = session.createQuery("from Clase", Clase.class).list();
            for (Clase c : clases) {
                nombres_clases.add(c.getNombre());
            }
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            session.close();
        }
        return nombres_clases;
    }

    public Clase obtenerDetallesClase(String nombre_clase) {
        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createQuery("from Clase where nombre = :nomb", Clase.class)
                          .setParameter("nomb", nombre_clase)
                          .uniqueResult();
        } catch (Exception e) {
            System.out.println(e);
            return null;
        } finally {
            session.close();
        }
    }

    public void modificarClase(String nombre_clase, int costo_clase, String dias_clase,
                               String lunes_hora, String martes_hora, String miercoles_hora,
                               String jueves_hora, String viernes_hora, String sabado_hora,
                               String domingo_hora, Callback callback) {
        
        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Clase clase = session.createQuery("from Clase where nombre = :nomb", Clase.class)
                                 .setParameter("nomb", nombre_clase)
                                 .uniqueResult();
            if (clase != null) {
                clase.setCosto(costo_clase);
                clase.setDias(dias_clase);
                clase.setLunes(lunes_hora);
                clase.setMartes(martes_hora);
                clase.setMiercoles(miercoles_hora);
                clase.setJueves(jueves_hora);
                clase.setViernes(viernes_hora);
                clase.setSabado(sabado_hora);
                clase.setDomingo(domingo_hora);
                session.merge(clase);
                tx.commit();
                callback.onSuccess("Clase modificada con exito");
            } else {
                callback.onError("Clase no encontrada");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            callback.onError("Error al modificar la clase: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
