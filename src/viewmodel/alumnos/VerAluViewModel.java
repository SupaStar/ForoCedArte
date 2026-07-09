package viewmodel.alumnos;

import model.alumnos.Alumno;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;
import java.util.ArrayList;

public class VerAluViewModel {

    public interface Callback {
        void onSuccess(String mensaje);
        void onError(String mensaje);
    }

    public List<String> buscarNombresAlumnos(String filtro_nombre) {
        List<String> nombres_alumnos = new ArrayList<>();
        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        try {
            List<Alumno> alumnos = session.createQuery("from Alumno where nombre like :nomb", Alumno.class)
                                           .setParameter("nomb", "%" + filtro_nombre + "%")
                                           .list();
            for (Alumno a : alumnos) {
                nombres_alumnos.add(a.getNombre());
            }
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            session.close();
        }
        return nombres_alumnos;
    }

    public void eliminarAlumno(String nombre_alumno, Callback callback) {
        if (nombre_alumno == null || nombre_alumno.trim().isEmpty()) {
            callback.onError("Nombre de alumno no especificado");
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
                session.remove(alumno);
                tx.commit();
                callback.onSuccess("Alumno eliminado");
            } else {
                callback.onError("Alumno no encontrado");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            callback.onError("Error al eliminar alumno: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
