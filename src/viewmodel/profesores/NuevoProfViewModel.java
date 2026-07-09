package viewmodel.profesores;

import model.clases.Clase;
import model.profesores.Profesor;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;
import java.util.ArrayList;

public class NuevoProfViewModel {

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

    public void agregarProfesor(String nombre, String tel, String correo, String direccion,
                                String carrera, String antecedentes, String clase, String notas,
                                Callback callback) {
        
        if (nombre == null || nombre.trim().isEmpty()) {
            callback.onError("Por favor llenar todos los campos requeridos");
            return;
        }

        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Profesor profesor = new Profesor();
            profesor.setNombre(nombre);
            profesor.setNumtel(tel);
            profesor.setCorreo(correo);
            profesor.setDireccion(direccion);
            profesor.setAntecedentes(antecedentes);
            profesor.setCarrera(carrera);
            profesor.setClase(clase);
            profesor.setNotas(notas);
            
            session.persist(profesor);
            tx.commit();
            callback.onSuccess("Profesor registrado con exito");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            callback.onError("Error al registrar profesor: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
