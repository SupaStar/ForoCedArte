package viewmodel.profesores;

import model.clases.Clase;
import model.profesores.Profesor;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;
import java.util.ArrayList;

public class VerProfeViewModel {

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

    public void modificarProfesor(String nombre_profesor, String tel_profesor, String correo_profesor,
                                  String direccion_profesor, String carrera_profesor, String antecedentes_profesor,
                                  String clase_asignada, String notas_profesor, Callback callback) {
        
        if (nombre_profesor == null || nombre_profesor.trim().isEmpty()) {
            callback.onError("Nombre del profesor vacío");
            return;
        }

        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Profesor profesor = session.createQuery("from Profesor where nombre = :nomb", Profesor.class)
                                       .setParameter("nomb", nombre_profesor)
                                       .uniqueResult();
            if (profesor != null) {
                profesor.setNumtel(tel_profesor);
                profesor.setCorreo(correo_profesor);
                profesor.setDireccion(direccion_profesor);
                profesor.setAntecedentes(antecedentes_profesor);
                profesor.setCarrera(carrera_profesor);
                profesor.setClase(clase_asignada);
                profesor.setNotas(notas_profesor);
                session.merge(profesor);
                tx.commit();
                callback.onSuccess("Profesor modificado con exito");
            } else {
                callback.onError("Profesor no encontrado");
            }
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            callback.onError("Error al modificar profesor: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
