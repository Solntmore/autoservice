package autoservice.service;

import autoservice.entity.Car;
import autoservice.entity.CarOwnership;
import autoservice.entity.Maintenance;
import autoservice.entity.Owner;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Сервисный класс для работы с автосервисом
 * Содержит бизнес-логику для управления владельцами, автомобилями и обслуживанием
 */
public class AutoService {
    private static final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("autoservice-h2");

    /**
     * Создает нового владельца автомобиля
     */
    public Owner createOwner(String firstName, String lastName, String phone, String email) {
        EntityManager entityManager = emf.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            Owner owner = new Owner(firstName, lastName, phone, email);
            entityManager.persist(owner);
            entityManager.getTransaction().commit();
            return owner;
        } finally {
            entityManager.close();
        }
    }

    /**
     * Создает новый автомобиль
     */
    public Car createCar(String brand, String model, Integer year, String vin, String licensePlate) {
        EntityManager entityManager = emf.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            Car car = new Car(brand, model, year, vin, licensePlate);
            entityManager.persist(car);
            entityManager.getTransaction().commit();
            return car;
        } finally {
            entityManager.close();
        }
    }

    /**
     * Назначает автомобиль владельцу
     */
    public void assignCarToOwner(Car car, Owner owner) {
        assignCarToOwner(car, owner, LocalDate.now());
    }

    /**
     * Назначает автомобиль владельцу с указанной датой начала владения
     */
    public void assignCarToOwner(Car car, Owner owner, LocalDate ownershipStartDate) {
        EntityManager entityManager = emf.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            car.setOwner(owner);
            owner.addCar(car);

            // Создаем запись в истории владения
            CarOwnership ownership = new CarOwnership(car, owner, ownershipStartDate);
            entityManager.persist(ownership);

            entityManager.merge(car);
            entityManager.merge(owner);
            entityManager.getTransaction().commit();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Меняет владельца автомобиля
     */
    public void changeCarOwner(Car car, Owner newOwner) {
        changeCarOwner(car, newOwner, LocalDate.now());
    }

    /**
     * Меняет владельца автомобиля с указанной датой смены
     */
    public void changeCarOwner(Car car, Owner newOwner, LocalDate changeDate) {
        EntityManager entityManager = emf.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            Owner oldOwner = car.getOwner();

            // Завершаем предыдущее владение
            if (oldOwner != null) {
                oldOwner.removeCar(car);
                entityManager.merge(oldOwner);

                // Находим и закрываем активное владение
                TypedQuery<CarOwnership> activeOwnershipQuery = entityManager.createQuery(
                        "SELECT co FROM CarOwnership co WHERE co.car = :car AND co.endDate IS NULL",
                        CarOwnership.class);
                activeOwnershipQuery.setParameter("car", car);
                List<CarOwnership> activeOwnerships = activeOwnershipQuery.getResultList();

                for (CarOwnership ownership : activeOwnerships) {
                    ownership.setEndDate(changeDate);
                    entityManager.merge(ownership);
                }
            }

            // Назначаем нового владельца
            car.setOwner(newOwner);
            newOwner.addCar(car);

            // Создаем новую запись в истории владения
            CarOwnership newOwnership = new CarOwnership(car, newOwner, changeDate);
            entityManager.persist(newOwnership);

            entityManager.merge(car);
            entityManager.merge(newOwner);
            entityManager.getTransaction().commit();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Создает запись о техническом обслуживании
     */
    public Maintenance createMaintenance(Car car, LocalDate date, String description,
                                         BigDecimal cost, Integer mileage, String serviceType) {
        EntityManager entityManager = emf.createEntityManager();
        try {
            entityManager.getTransaction().begin();
            Maintenance maintenance = new Maintenance(date, description, cost, mileage, serviceType);
            maintenance.setCar(car);
            car.addMaintenance(maintenance);
            entityManager.persist(maintenance);
            entityManager.merge(car);
            entityManager.getTransaction().commit();
            return maintenance;
        } finally {
            entityManager.close();
        }
    }

    /**
     * Получает всех автомобилей, отсортированных по марке и модели
     * (хороший пример с JOIN FETCH или без)
     */
    public List<Car> getAllCars() {
        EntityManager entityManager = emf.createEntityManager();
        try {
            TypedQuery<Car> carQuery = entityManager.createQuery(
                    "SELECT c FROM Car c LEFT JOIN FETCH c.owner ORDER BY c.brand, c.model", Car.class);
            return carQuery.getResultList();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Получает все записи обслуживания для конкретного автомобиля
     */
    public List<Maintenance> getMaintenancesForCar(Car car) {
        EntityManager entityManager = emf.createEntityManager();
        try {
            TypedQuery<Maintenance> maintenanceQuery = entityManager.createQuery(
                    "SELECT m FROM Maintenance m WHERE m.car = :car ORDER BY m.maintenanceDate",
                    Maintenance.class);
            maintenanceQuery.setParameter("car", car);
            return maintenanceQuery.getResultList();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Получает общее количество проведенных ТО
     */
    public Long getTotalMaintenanceCount() {
        EntityManager entityManager = emf.createEntityManager();
        try {
            TypedQuery<Long> totalMaintenanceQuery =
                    entityManager.createQuery("SELECT COUNT(m) FROM Maintenance m", Long.class);
            return totalMaintenanceQuery.getSingleResult();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Получает общую стоимость всех ТО
     */
    public BigDecimal getTotalMaintenanceCost() {
        EntityManager entityManager = emf.createEntityManager();
        try {
            TypedQuery<BigDecimal> totalCostQuery =
                    entityManager.createQuery("SELECT SUM(m.cost) FROM Maintenance m", BigDecimal.class);
            return totalCostQuery.getSingleResult();
        } finally {
            entityManager.close();
        }
    }

    /**
     * Получает владельца автомобиля на момент обслуживания
     */
    public String getOwnerAtMaintenanceTime(Car car, LocalDate maintenanceDate) {
        EntityManager entityManager = emf.createEntityManager();
        try {
            TypedQuery<CarOwnership> ownershipQuery = entityManager.createQuery(
                    "SELECT co FROM CarOwnership co WHERE co.car = :car AND " +
                            "co.startDate <= :maintenanceDate AND " +
                            "(co.endDate IS NULL OR co.endDate >= :maintenanceDate) " +
                            "ORDER BY co.startDate DESC",
                    CarOwnership.class);
            ownershipQuery.setParameter("car", car);
            ownershipQuery.setParameter("maintenanceDate", maintenanceDate);

            List<CarOwnership> ownerships = ownershipQuery.getResultList();

            if (ownerships.isEmpty()) {
                return "Неизвестен";
            }

            Owner owner = ownerships.get(0).getOwner();
            return owner.getFirstName() + " " + owner.getLastName();
        } finally {
            entityManager.close();
        }
    }
}