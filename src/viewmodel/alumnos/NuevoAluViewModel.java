package viewmodel.alumnos;

import model.alumnos.Alumno;

import org.hibernate.Session;
import org.hibernate.Transaction;

public class NuevoAluViewModel {

    public interface Callback {
        void onSuccess(String mensaje);
        void onError(String mensaje);
    }

    public void agregarAlumno(String nombre_completo, String edad_alumno, Callback callback) {
        if (nombre_completo == null || nombre_completo.trim().isEmpty() || edad_alumno == null || edad_alumno.trim().isEmpty()) {
            callback.onError("Por favor llenar todos los campos requeridos");
            return;
        }

        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Alumno nuevo_alumno = new Alumno(nombre_completo, edad_alumno, "");
            session.persist(nuevo_alumno);
            tx.commit();
            callback.onSuccess("Alumno registrado con exito");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            callback.onError("Error al registrar alumno: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
