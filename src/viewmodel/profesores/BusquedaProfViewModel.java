package viewmodel.profesores;

import model.profesores.Profesor;

import org.hibernate.Session;
import java.util.List;
import java.util.ArrayList;

public class BusquedaProfViewModel {

    public List<String> buscarNombresProfesores(String filtro_nombre) {
        List<String> nombres_profesores = new ArrayList<>();
        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        try {
            List<Profesor> profesores = session.createQuery("from Profesor where nombre like :nomb", Profesor.class)
                                                 .setParameter("nomb", "%" + filtro_nombre + "%")
                                                 .list();
            for (Profesor p : profesores) {
                nombres_profesores.add(p.getNombre());
            }
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            session.close();
        }
        return nombres_profesores;
    }

    public Profesor obtenerDetallesProfesor(String nombre_profesor) {
        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        try {
            return session.createQuery("from Profesor where nombre = :nomb", Profesor.class)
                          .setParameter("nomb", nombre_profesor)
                          .uniqueResult();
        } catch (Exception e) {
            System.out.println(e);
            return null;
        } finally {
            session.close();
        }
    }
}
