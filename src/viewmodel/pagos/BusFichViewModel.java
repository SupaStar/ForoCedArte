package viewmodel.pagos;

import model.alumnos.Alumno;

import org.hibernate.Session;
import java.util.List;
import java.util.ArrayList;

public class BusFichViewModel {

    public List<String> buscarNombresAlumnos(String filtro_nombre) {
        List<String> nombres_alumnos = new ArrayList<>();
        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        try {
            List<model.alumnos.Alumno> alumnos = session.createQuery("from Alumno where nombre like :nomb", model.alumnos.Alumno.class)
                                                           .setParameter("nomb", "%" + filtro_nombre + "%")
                                                           .list();
            for (model.alumnos.Alumno a : alumnos) {
                nombres_alumnos.add(a.getNombre());
            }
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            session.close();
        }
        return nombres_alumnos;
    }
}
