package autoservice.entity;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Сущность автомобиля
 * @Entity - указывает, что это JPA сущность
 * @Table(name = "cars") - маппинг на таблицу "cars" в базе данных
 */
@Entity
@Table(name = "cars")
public class Car {
    
    /**
     * Уникальный идентификатор автомобиля
     * @Id - первичный ключ
     * @GeneratedValue(strategy = GenerationType.IDENTITY) - автоинкремент, база данных сама генерирует значения
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Марка автомобиля (например, Toyota, BMW, Mercedes)
     * @Column(name = "brand", nullable = false) - маппинг на колонку "brand", поле обязательное
     */
    @Column(name = "brand", nullable = false)
    private String brand;

    /**
     * Модель автомобиля (например, Camry, X5, C-Class)
     * @Column(name = "model", nullable = false) - маппинг на колонку "model", поле обязательное
     */
    @Column(name = "model", nullable = false)
    private String model;

    /**
     * Год выпуска автомобиля
     * @Column(name = "year_manufactured") - маппинг на колонку "year_manufactured", поле необязательное
     */
    @Column(name = "year_manufactured")
    private Integer yearManufactured;

    /**
     * VIN номер автомобиля (Vehicle Identification Number) - уникальный идентификатор
     * @Column(name = "vin", unique = true) - маппинг на колонку "vin", значение должно быть уникальным
     */
    @Column(name = "vin", unique = true)
    private String vin;

    /**
     * Государственный номер автомобиля
     * @Column(name = "license_plate", unique = true) - маппинг на колонку "license_plate", значение должно быть уникальным
     */
    @Column(name = "license_plate", unique = true)
    private String licensePlate;

    /**
     * Текущий владелец автомобиля
     * @ManyToOne - связь "многие к одному" (много автомобилей могут принадлежать одному владельцу)
     * fetch = FetchType.LAZY - ленивая загрузка (владелец загружается только при обращении)
     * @JoinColumn(name = "owner_id") - внешний ключ в таблице cars, ссылается на таблицу owners
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private Owner owner;

    /**
     * Список технических обслуживаний автомобиля
     * @OneToMany - связь "один ко многим" (один автомобиль может иметь много обслуживаний)
     * mappedBy = "car" - связь управляется полем "car" в сущности Maintenance
     * cascade = CascadeType.ALL → все операции над Car будут автоматически применяться к Maintenance. Включает:
     * 	•	PERSIST → сохранение Car сохранит и его Maintenance.
     * 	•	MERGE → обновление Car обновит и связанные Maintenance.
     * 	•	REMOVE → удаление Car удалит и все связанные Maintenance.
     * fetch = FetchType.LAZY - ленивая загрузка (обслуживания загружаются только при обращении)
     */
    @OneToMany(mappedBy = "car", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Maintenance> maintenances = new ArrayList<>();

    public Car() {}

    public Car(String brand, String model, Integer yearManufactured, String vin, String licensePlate) {
        this.brand = brand;
        this.model = model;
        this.yearManufactured = yearManufactured;
        this.vin = vin;
        this.licensePlate = licensePlate;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getYearManufactured() {
        return yearManufactured;
    }

    public void setYearManufactured(Integer yearManufactured) {
        this.yearManufactured = yearManufactured;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public Owner getOwner() {
        return owner;
    }

    public void setOwner(Owner owner) {
        this.owner = owner;
    }

    public List<Maintenance> getMaintenances() {
        return maintenances;
    }

    public void setMaintenances(List<Maintenance> maintenances) {
        this.maintenances = maintenances;
    }

    public void addMaintenance(Maintenance maintenance) {
        maintenances.add(maintenance);
        maintenance.setCar(this);
    }

    public void removeMaintenance(Maintenance maintenance) {
        maintenances.remove(maintenance);
        maintenance.setCar(null);
    }

    @Override
    public String toString() {
        return "Car{" +
                "id=" + id +
                ", brand='" + brand + '\'' +
                ", model='" + model + '\'' +
                ", yearManufactured=" + yearManufactured +
                ", vin='" + vin + '\'' +
                ", licensePlate='" + licensePlate + '\'' +
                '}';
    }
}
