package viewmodel.clases;

import model.clases.Clase;

import org.hibernate.Session;
import org.hibernate.Transaction;

public class NuevaClaseViewModel {

    public interface Callback {
        void onSuccess(String mensaje);
        void onError(String mensaje);
    }

    public void agregarClase(String nombre_clase, int costo_clase, String dias_clase,
                             String lunes_hora, String martes_hora, String miercoles_hora,
                             String jueves_hora, String viernes_hora, String sabado_hora,
                             String domingo_hora, Callback callback) {
                             
        if (nombre_clase == null || nombre_clase.trim().isEmpty()) {
            callback.onError("Por favor llenar todos los campos requeridos");
            return;
        }

        Session session = Conexion.HibernateUtil.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Clase nueva_clase = new Clase();
            nueva_clase.setNombre(nombre_clase);
            nueva_clase.setCosto(costo_clase);
            nueva_clase.setDias(dias_clase);
            nueva_clase.setLunes(lunes_hora);
            nueva_clase.setMartes(martes_hora);
            nueva_clase.setMiercoles(miercoles_hora);
            nueva_clase.setJueves(jueves_hora);
            nueva_clase.setViernes(viernes_hora);
            nueva_clase.setSabado(sabado_hora);
            nueva_clase.setDomingo(domingo_hora);
            
            session.persist(nueva_clase);
            tx.commit();
            callback.onSuccess("Clase guardada con exito");
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            callback.onError("Error al guardar clase: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
