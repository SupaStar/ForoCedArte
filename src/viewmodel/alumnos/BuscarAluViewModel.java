package viewmodel.alumnos;

import model.alumnos.Alumno;

import org.hibernate.Session;
import java.util.List;
import java.util.ArrayList;

public class BuscarAluViewModel {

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

    public String[] obtenerClasesAlumno(String nombre_alumno) {
        String[] clases_array = new String[7];
        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        try {
            Alumno alumno = session.createQuery("from Alumno where nombre = :nomb", Alumno.class)
                                   .setParameter("nomb", nombre_alumno)
                                   .uniqueResult();
            if (alumno != null && alumno.getClases() != null && !alumno.getClases().isEmpty()) {
                String[] split_clases = alumno.getClases().split(",", -1);
                for (int i = 0; i < 7 && i < split_clases.length; i++) {
                    clases_array[i] = split_clases[i];
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            session.close();
        }
        return clases_array;
    }

    /**
     * Devuelve la lista de clases asignadas al alumno como List<String>.
     * Soporta N clases sin límite fijo.
     */
    public List<String> obtenerListaClasesAlumno(String nombre_alumno) {
        List<String> clases_lista = new ArrayList<>();
        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        try {
            Alumno alumno = session.createQuery("from Alumno where nombre = :nomb", Alumno.class)
                                   .setParameter("nomb", nombre_alumno)
                                   .uniqueResult();
            if (alumno != null && alumno.getClases() != null && !alumno.getClases().isEmpty()) {
                String[] split_clases = alumno.getClases().split(",", -1);
                for (String c : split_clases) {
                    if (c != null && !c.isBlank()) {
                        clases_lista.add(c.trim());
                    }
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            session.close();
        }
        return clases_lista;
    }
}
