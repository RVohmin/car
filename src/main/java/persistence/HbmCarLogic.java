package persistence;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public class HbmCarLogic {
    private final StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
            .configure().build();
    private final SessionFactory sf = new MetadataSources(registry)
            .buildMetadata().buildSessionFactory();

    private HbmCarLogic() {
    }

    private static final class Lazy {
        private static final HbmCarLogic INST = new HbmCarLogic();
    }

    public static HbmCarLogic instOf() {
        return Lazy.INST;
    }

    private <T> T execute(final Function<Session, T> command) {
        final Session session = sf.openSession();
        final Transaction tx = session.beginTransaction();
        try {
            T rsl = command.apply(session);
            tx.commit();
            return rsl;
        } catch (final Exception e) {
            session.getTransaction().rollback();
            throw e;
        } finally {
            session.close();
        }
    }

    // Engine Section methods

    public Integer createEngine(Engine engine) {
        return execute(session -> {
            session.persist(engine);
            return engine.getId();
        });
    }

    public List<Engine> findAllEngines() {
        return execute(
                session -> session.createQuery("from Engine", Engine.class).getResultList()
        );
    }

    void update(int id, Engine engine) {
        execute(session -> {
            session.merge(engine);
            return null;
        });
    }

    public Engine findEngineById(int id) {
        return execute(
                session -> session.get(Engine.class, id)
        );
    }

    public void deleteEngine(Engine engine) {
        execute(
                session -> {
                    session.remove(engine);
                    return null;
                });
    }

    // Car Section methods
    public Integer createCar(Car car) {
        return execute(session -> {
            Engine engine = car.getEngine();
            if (engine != null && engine.getId() != 0) {
                car.setEngine(session.merge(engine));
            }
            session.persist(car);
            return car.getId();
        });
    }

    public List<Car> findAllCars() {
        return execute(
                session -> session.createQuery("from Car", Car.class).getResultList()
        );
    }

    void update(int id, Car car) {
        execute(session -> {
            session.merge(car);
            return null;
        });
    }

    public Car findCarById(int id) {
        return execute(
                session -> session.get(Car.class, id)
        );
    }

    public void deleteCar(Car car) {
        execute(
                session -> {
                    session.remove(car);
                    return null;
                });
    }

    // Drivers Section methods
    public Integer createDriver(Driver driver) {
        final Set<Car> original = driver.getCars();
        final Set<Car> refs = new HashSet<>();
        Integer id = execute(session -> {
            // persist-каскад не принимает detached-сущности: подменяем уже сохранённые машины на managed-копии
            for (Car car : original) {
                refs.add(car.getId() == 0 ? car : session.find(Car.class, car.getId()));
            }
            driver.setCars(refs);
            session.persist(driver);
            return driver.getId();
        });
        driver.setCars(original);
        return id;
    }


    public List<Driver> findAllDrivers() {
        return execute(
                session -> session.createQuery("from Driver", Driver.class).getResultList()
        );
    }

    void update(int id, Driver driver) {
        execute(session -> {
            session.merge(driver);
            return null;
        });
    }

    public Driver findDriverById(int id) {
        return execute(
                session -> session.get(Driver.class, id)
        );
    }

    public void deleteDriver(Driver driver) {
        execute(
                session -> {
                    session.remove(driver);
                    return null;
                });
    }
}
