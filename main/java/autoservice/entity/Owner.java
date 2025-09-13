package autoservice.entity;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Сущность владельца автомобиля
 * @Entity - указывает, что это JPA сущность
 * @Table(name = "owners") - маппинг на таблицу "owners" в базе данных
 */
@Entity
@Table(name = "owners")
public class Owner {
    
    /**
     * Уникальный идентификатор владельца
     * @Id - первичный ключ
     * @GeneratedValue(strategy = GenerationType.IDENTITY) - автоинкремент, база данных сама генерирует значения
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Имя владельца
     * @Column(name = "first_name", nullable = false) - маппинг на колонку "first_name", поле обязательное
     */
    @Column(name = "first_name", nullable = false)
    private String firstName;

    /**
     * Фамилия владельца
     * @Column(name = "last_name", nullable = false) - маппинг на колонку "last_name", поле обязательное
     */
    @Column(name = "last_name", nullable = false)
    private String lastName;

    /**
     * Номер телефона владельца
     * @Column(name = "phone") - маппинг на колонку "phone", поле необязательное
     */
    @Column(name = "phone")
    private String phone;

    /**
     * Email адрес владельца
     * @Column(name = "email") - маппинг на колонку "email", поле необязательное
     */
    @Column(name = "email")
    private String email;

    /**
     * Список автомобилей, принадлежащих владельцу
     * @OneToMany - связь "один ко многим" (один владелец может иметь много автомобилей)
     * mappedBy = "owner" - связь управляется полем "owner" в сущности Car
     * cascade = CascadeType.ALL - все операции (сохранение, обновление, удаление) каскадируются на связанные автомобили
     * fetch = FetchType.LAZY - ленивая загрузка (автомобили загружаются только при обращении)
     */
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Car> cars = new ArrayList<>();

    public Owner() {}

    public Owner(String firstName, String lastName, String phone, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Car> getCars() {
        return cars;
    }

    public void setCars(List<Car> cars) {
        this.cars = cars;
    }

    public void addCar(Car car) {
        cars.add(car);
        car.setOwner(this);
    }

    public void removeCar(Car car) {
        cars.remove(car);
        car.setOwner(null);
    }

    @Override
    public String toString() {
        return "Owner{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
