package autoservice.demo;

import autoservice.entity.Car;
import autoservice.entity.Maintenance;
import autoservice.entity.Owner;
import autoservice.service.AutoService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Демонстрационный класс для показа работы автосервиса
 * Использует сервисный слой для выполнения бизнес-операций
 */
public class AutoServiceDemo {
    private static AutoService autoService;

    public static void main(String[] args) {
        autoService = new AutoService();
        
        try {
            System.out.println("=== АВТОСЕРВИС - ДЕМОНСТРАЦИЯ ===\n");
            
            // Создаем владельцев
            System.out.println("1. Создание владельцев автомобилей:");
            Owner owner1 = createOwnerWithLogging("Иван", "Петров", "+7-900-123-45-67", "ivan.petrov@email.com");
            Owner owner2 = createOwnerWithLogging("Мария", "Сидорова", "+7-900-234-56-78", "maria.sidorova@email.com");
            Owner owner3 = createOwnerWithLogging("Алексей", "Козлов", "+7-900-345-67-89", "alexey.kozlov@email.com");
            
            // Создаем автомобили
            System.out.println("\n2. Создание автомобилей:");
            Car car1 = createCarWithLogging("Toyota", "Camry", 2018, "1HGBH41JXMN109186", "А123БВ777");
            Car car2 = createCarWithLogging("BMW", "X5", 2020, "WBAFR9C50BC123456", "В456ГД777");
            Car car3 = createCarWithLogging("Mercedes", "C-Class", 2019, "WDD2050461A123456", "С789ЕЖ777");
            
            // Назначаем владельцев автомобилям (в прошлом, до первого ТО)
            System.out.println("\n3. Назначение владельцев автомобилям:");
            assignCarToOwnerWithLogging(car1, owner1, LocalDate.of(2023, 1, 1));
            assignCarToOwnerWithLogging(car2, owner2, LocalDate.of(2023, 1, 1));
            assignCarToOwnerWithLogging(car3, owner1, LocalDate.of(2023, 1, 1));
            
            // Первые заезды на обслуживание
            System.out.println("\n4. Первые заезды на техническое обслуживание:");
            createMaintenanceWithLogging(car1, LocalDate.of(2023, 1, 15), "Замена масла и фильтров",
                            new BigDecimal("2500.00"), 45000, "ТО-1");
            createMaintenanceWithLogging(car2, LocalDate.of(2023, 2, 10), "Диагностика и замена тормозных колодок",
                            new BigDecimal("8500.00"), 25000, "ТО-1");
            createMaintenanceWithLogging(car3, LocalDate.of(2023, 3, 5), "Замена свечей зажигания",
                            new BigDecimal("3200.00"), 38000, "ТО-1");
            
            // Смена владельцев
            System.out.println("\n5. Смена владельцев автомобилей:");
            System.out.println("Мария Сидорова продает BMW X5 Алексею Козлову");
            changeCarOwnerWithLogging(car2, owner3, LocalDate.of(2023, 6, 1));
            
            System.out.println("Иван Петров продает Mercedes C-Class Марии Сидоровой");
            changeCarOwnerWithLogging(car3, owner2, LocalDate.of(2023, 6, 1));
            
            // Заезды на обслуживание с новыми владельцами
            System.out.println("\n6. Заезды на обслуживание с новыми владельцами:");
            createMaintenanceWithLogging(car2, LocalDate.of(2023, 6, 20), "Замена масла и диагностика",
                            new BigDecimal("4200.00"), 32000, "ТО-2");
            createMaintenanceWithLogging(car3, LocalDate.of(2023, 7, 12), "Замена ремня ГРМ",
                            new BigDecimal("12000.00"), 45000, "ТО-2");
            
            // Дополнительные заезды
            System.out.println("\n7. Дополнительные заезды на обслуживание:");
            createMaintenanceWithLogging(car1, LocalDate.of(2023, 8, 30), "Замена тормозной жидкости",
                            new BigDecimal("1800.00"), 52000, "ТО-2");
            createMaintenanceWithLogging(car2, LocalDate.of(2023, 9, 15), "Замена воздушного фильтра",
                            new BigDecimal("1500.00"), 38000, "ТО-3");
            createMaintenanceWithLogging(car3, LocalDate.of(2023, 10, 8), "Диагностика кондиционера",
                            new BigDecimal("3500.00"), 48000, "ТО-3");
            
            // Выводим итоговый отчет
            System.out.println("\n" + "=".repeat(80));
            System.out.println("ИТОГОВЫЙ ОТЧЕТ ПО ТЕХНИЧЕСКОМУ ОБСЛУЖИВАНИЮ");
            System.out.println("=".repeat(80));
            
            printMaintenanceReport();
        } catch (RuntimeException exception) {
            exception.printStackTrace();
        }
    }
    
    // Методы с логированием для демонстрации
    private static Owner createOwnerWithLogging(String firstName, String lastName, String phone, String email) {
        Owner owner = autoService.createOwner(firstName, lastName, phone, email);
        System.out.println("Создан владелец: " + owner);
        return owner;
    }
    
    private static Car createCarWithLogging(String brand, String model, Integer year, String vin, String licensePlate) {
        Car car = autoService.createCar(brand, model, year, vin, licensePlate);
        System.out.println("Создан автомобиль: " + car);
        return car;
    }
    
    private static void assignCarToOwnerWithLogging(Car car, Owner owner) {
        autoService.assignCarToOwner(car, owner);
        System.out.println("Автомобиль " + car.getBrand() + " " + car.getModel() + 
                          " назначен владельцу " + owner.getFirstName() + " " + owner.getLastName());
    }
    
    private static void assignCarToOwnerWithLogging(Car car, Owner owner, LocalDate ownershipDate) {
        autoService.assignCarToOwner(car, owner, ownershipDate);
        System.out.println("Автомобиль " + car.getBrand() + " " + car.getModel() + 
                          " назначен владельцу " + owner.getFirstName() + " " + owner.getLastName() + 
                          " с " + ownershipDate);
    }

    private static void changeCarOwnerWithLogging(Car car, Owner newOwner, LocalDate changeDate) {
        Owner oldOwner = car.getOwner();
        autoService.changeCarOwner(car, newOwner, changeDate);
        System.out.println("Автомобиль " + car.getBrand() + " " + car.getModel() + 
                          " передан от " + (oldOwner != null ? oldOwner.getFirstName() + " " + oldOwner.getLastName() : "неизвестного") +
                          " к " + newOwner.getFirstName() + " " + newOwner.getLastName() + 
                          " с " + changeDate);
    }
    
    private static void createMaintenanceWithLogging(Car car, LocalDate date, String description,
                                        BigDecimal cost, Integer mileage, String serviceType) {
        autoService.createMaintenance(car, date, description, cost, mileage, serviceType);
        System.out.println("Обслуживание: " + car.getBrand() + " " + car.getModel() + 
                          " - " + description + " (" + cost + " руб.)");
    }
    
    /**
     * Выводит отчет по техническому обслуживанию
     */
    private static void printMaintenanceReport() {
        List<Car> cars = autoService.getAllCars();
        
        for (Car car : cars) {
            System.out.println("\n" + "-".repeat(60));
            System.out.println("АВТОМОБИЛЬ: " + car.getBrand() + " " + car.getModel() + 
                             " (" + car.getLicensePlate() + ")");
            System.out.println("ТЕКУЩИЙ ВЛАДЕЛЕЦ: " + 
                             (car.getOwner() != null ? 
                              car.getOwner().getFirstName() + " " + car.getOwner().getLastName() : 
                              "Не назначен"));
            System.out.println("-".repeat(60));
            
            List<Maintenance> maintenances = autoService.getMaintenancesForCar(car);
            
            if (maintenances.isEmpty()) {
                System.out.println("Техническое обслуживание не проводилось");
            } else {
                System.out.printf("%-12s %-25s %-12s %-8s %-15s%n", 
                                "Дата", "Описание", "Стоимость", "Пробег", "Тип ТО");
                System.out.println("-".repeat(80));
                
                for (Maintenance maintenance : maintenances) {
                    // Получаем владельца на момент обслуживания
                    String ownerAtTime = autoService.getOwnerAtMaintenanceTime(car, maintenance.getMaintenanceDate());
                    
                    System.out.printf("%-12s %-25s %-12s %-8d %-15s%n",
                                    maintenance.getMaintenanceDate(),
                                    maintenance.getDescription().length() > 25 ? 
                                        maintenance.getDescription().substring(0, 22) + "..." :
                                        maintenance.getDescription(),
                                    maintenance.getCost() + " руб.",
                                    maintenance.getMileage(),
                                    maintenance.getServiceType());
                    System.out.println("    Владелец на момент ТО: " + ownerAtTime);
                }
            }
        }
        
        // Общая статистика
        System.out.println("\n" + "=".repeat(60));
        System.out.println("ОБЩАЯ СТАТИСТИКА:");
        
        Long totalMaintenances = autoService.getTotalMaintenanceCount();
        BigDecimal totalCost = autoService.getTotalMaintenanceCost();
        
        System.out.println("Всего проведено ТО: " + totalMaintenances);
        System.out.println("Общая стоимость обслуживания: " + totalCost + " руб.");
        System.out.println("=".repeat(60));
    }
}