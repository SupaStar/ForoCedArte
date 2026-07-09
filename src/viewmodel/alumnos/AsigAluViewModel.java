package viewmodel.alumnos;

import model.alumnos.Alumno;
import model.clases.Clase;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;
import java.util.ArrayList;

public class AsigAluViewModel {

    public interface Callback {
        void onSuccess(String mensaje);
        void onError(String mensaje);
    }

    public List<String> obtenerNombresClases() {
        List<String> nombres_clases = new ArrayList<>();
        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        try {
            List<model.clases.Clase> clases = session.createQuery("from Clase", model.clases.Clase.class).list();
            for (model.clases.Clase c : clases) {
                nombres_clases.add(c.getNombre());
            }
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            session.close();
        }
        return nombres_clases;
    }

    public List<String> obtenerListaClasesAlumno(String nombre_alumno) {
        List<String> clases_lista = new ArrayList<>();
        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        try {
            Alumno alumno = session.createQuery("from Alumno where nombre = :nomb", Alumno.class)
                                   .setParameter("nomb", nombre_alumno)
                                   .uniqueResult();
            if (alumno != null && alumno.getClases() != null && !alumno.getClases().isEmpty()) {
                for (String c : alumno.getClases().split(",", -1)) {
                    if (c != null && !c.isBlank()) clases_lista.add(c.trim());
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            session.close();
        }
        return clases_lista;
    }

    public void asignarClases(String nombre_alumno, String clases_concatenadas, Callback callback) {
        if (nombre_alumno == null || nombre_alumno.trim().isEmpty()) {
            callback.onError("Alumno no especificado");
            return;
        }

        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Alumno alumno = session.createQuery("from Alumno where nombre = :nomb", Alumno.class)
                                   .setParameter("nomb", nombre_alumno)
                                   .uniqueResult();
            if (alumno != null) {
                alumno.setClases(clases_concatenadas);
                session.merge(alumno);
                tx.commit();
                callback.onSuccess("Clases asignadas");
            } else {
                callback.onError("Alumno no encontrado");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            callback.onError("Error al asignar clases: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
