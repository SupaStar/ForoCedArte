package Conexion;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import model.alumnos.Alumno;
import model.clases.Clase;
import model.profesores.Profesor;

public class HibernateUtil {
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration cfg = new Configuration();
            
            // Database Connection Properties
            cfg.setProperty("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver");
            cfg.setProperty("hibernate.connection.url", "jdbc:mysql://localhost:3306/foro");
            cfg.setProperty("hibernate.connection.username", "root");
            cfg.setProperty("hibernate.connection.password", "");
            cfg.setProperty("hibernate.dialect", "org.hibernate.dialect.MariaDBDialect");
            cfg.setProperty("hibernate.show_sql", "true");
            cfg.setProperty("hibernate.current_session_context_class", "thread");
            
            // Register JPA Entities
            cfg.addAnnotatedClass(Alumno.class);
            cfg.addAnnotatedClass(Clase.class);
            cfg.addAnnotatedClass(Profesor.class);

            // Run database migrations before building the session factory
            Conexion.ejecutarMigraciones();

            return cfg.buildSessionFactory();
        } catch (Throwable ex) {
            System.err.println("Initial SessionFactory creation failed. " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
    
    public static void shutdown() {
        getSessionFactory().close();
    }
}
