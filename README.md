# ShopChain — Дүкендер желісін басқару жүйесі

«Java тіліндегі объектіге бағытталған бағдарламалау» пәні бойынша емтихан жобасы (тақырып №8).
Java 17 · Swing · JDBC · H2 · Maven · JUnit 5 · таза архитектура (Clean Architecture).

## Іске қосу
```bash
mvn clean package          # тесттерді іске қосып, runnable JAR жасайды
java -jar target/shopchain-1.0.0.jar
```
IntelliJ IDEA: **File → Open → pom.xml**, содан кейін `com.shopchain.Main` классын іске қосыңыз.
Бірінші іске қосуда `./data/shopchain` дерекқоры жасалып, демо деректермен толтырылады (3 филиал, 15 тауар, 9 қызметкер, 8 клиент, 150 сатылым).
Дерекқорды тазалау үшін `data/` папкасын жойыңыз.

## Архитектура (слайдтағы құрылымға сай)
```
com.shopchain
├── domain            entity · repository (интерфейс) · factory · strategy · exception
├── application       usecase (интерфейс) · service · dto
├── infrastructure    datasource (DatabaseConfig, JdbcTemplate, DataSeeder) · repository (JDBC)
├── presentation      controller · mapper · ui (theme, components, panels, dialogs, util)
├── AppContext        composition root
└── Main
src/main/resources    db.properties · schema.sql
```
Тәуелділік бағыты: `presentation → application → domain ← infrastructure`.

## Негізгі мүмкіндіктер
- Басқару тақтасы: көрсеткіштер, 14 күндік түсім диаграммасы, филиалдар үлесі, үздік тауарлар, қойма ескертулері (30 с сайын автожаңару)
- Касса (POS): себет, адалдық жеңілдігі, транзакциялық төлем және қойма қалдығын азайту, чек
- CRUD: тауарлар, филиалдар, қызметкерлер, клиенттер; қойма қабылдауы мен түзетуі
- Жарық / қараңғы тема

## OOP және паттерндер
Мұрагерлік (`Product`, `Employee`), абстракция, инкапсуляция, полиморфизм (`currentPrice()`, `bonusRate()`), интерфейстер,
композиция (`Sale`–`SaleItem`), ассоциация (`StockItem`), Singleton, Factory Method, Strategy, Template Method, Observer.

## Тесттер
`mvn test` — `ShopChainTest` (10 интеграциялық тест: CRUD, валидация, транзакцияны қайтару, жеңілдік, есептер).


## Талаптар қайда орындалған
Барлық жол `src/main/java/com/shopchain/` ішінде (басқаша көрсетілмесе).

| Талап | Қай жерде |
|---|---|
| Кластар, объектілер, конструкторлар, әдістер | `domain/entity/*` (`Branch`, `Customer`, `Sale`, `StockItem`) |
| Мұрагерлік | `BaseEntity` → `Product` → `GroceryProduct`, `ElectronicsProduct`, `ClothingProduct`; `Person` → `Employee` → `Cashier`, `Manager`, `Storekeeper`; `Person` → `Customer` |
| Абстракция | `BaseEntity`, `Product`, `Person`, `Employee`, `AbstractCrudService`, `AbstractJdbcRepository`, `CrudPanel` |
| Инкапсуляция | private өрістер; `Sale.getItems()` өзгертілмейтін тізім қайтарады, жол тек `addItem()` арқылы қосылады |
| Полиморфизм | `Product.currentPrice()` (`GroceryProduct`-та −20%), `Employee.bonusRate()`, `calculateSalary()` |
| Композиция | `Sale` – `SaleItem` (`domain/entity/Sale.java`) |
| Ассоциация | `StockItem` (филиал мен тауар), `Employee.branchId`, `Sale.employeeId/customerId` |
| Интерфейстер | `domain/repository/*`, `application/usecase/*`, `domain/strategy/DiscountStrategy` |
| Design Patterns | Singleton: `DatabaseConfig`; Factory: `ProductFactory`, `EmployeeFactory`; Strategy: `domain/strategy/*`; Template Method: `AbstractCrudService`, `AbstractJdbcRepository`, `CrudPanel`; Observer: `presentation/ui/util/AppEvents` |
| SOLID | S: `application/service/*`; O: `domain/strategy/*`; I: `domain/repository/*`; D: `AppContext.java` |
| Таза архитектура | `domain`, `application`, `infrastructure`, `presentation`; байланыстырады `AppContext.java` |
| Дерекқор құрылымы | `src/main/resources/schema.sql`, демо деректер `infrastructure/datasource/DataSeeder.java` |
| JDBC | `infrastructure/datasource/JdbcTemplate.java`, `DatabaseConfig.java`, `infrastructure/repository/Jdbc*Repository.java` |
| Транзакция | `JdbcSaleRepository.checkout()` |
| Swing GUI | `presentation/ui/MainFrame.java`, `panels/*`, `dialogs/*`, `components/*`, `theme/Theme.java` |
| Коллекциялар | `List`, `Map`, `LinkedHashMap`, `HashMap`, `Set`, Stream: `ReportService`, `SaleDialog`, `controller/*` |
| Көпағындылық | `presentation/ui/util/AsyncRunner.java` (`ExecutorService`, `ScheduledExecutorService`); `SwingWorker` — `CrudPanel.reload()`; автожаңару — `DashboardPanel` |
| try-catch, throw, throws | `domain/exception/*`; `JdbcTemplate.translate()`; `FormDialog.open()`; `JdbcSaleRepository.checkout()` |
| Entity ↔ DTO | `application/dto/*`, `presentation/mapper/Mapper.java` |
| CRUD тестілеу | `src/test/java/com/shopchain/ShopChainTest.java` |
