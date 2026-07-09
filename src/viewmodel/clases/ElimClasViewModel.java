package viewmodel.clases;

import model.clases.Clase;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;
import java.util.ArrayList;

public class ElimClasViewModel {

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

    public void eliminarClase(String nombre_clase, Callback callback) {
        if (nombre_clase == null || nombre_clase.trim().isEmpty() || nombre_clase.equals("Selecciona una clase")) {
            callback.onError("Por favor selecciona una clase");
            return;
        }

        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Clase clase = session.createQuery("from Clase where nombre = :nomb", Clase.class)
                                 .setParameter("nomb", nombre_clase)
                                 .uniqueResult();
            if (clase != null) {
                session.remove(clase);
                tx.commit();
                callback.onSuccess("Clase eliminada con exito");
            } else {
                callback.onError("Clase no encontrada");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            callback.onError("Error al eliminar la clase: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
