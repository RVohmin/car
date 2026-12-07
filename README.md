# car

Учебный проект по Hibernate: «Автомобили, водители, двигатели».

## Стек

- Java 14
- Hibernate 5, PostgreSQL
- JUnit 4
- Maven (упаковка WAR, есть заготовка webapp с `index.jsp`)

## Что внутри

- `persistence` — сущности `Car`, `Driver`, `Engine`, `MarkCar`, `ModelCar`;
- `HbmRun` — консольный запуск;
- `HbmCarLogicTest` — тесты.

## Запуск

1. Создайте базу данных и укажите подключение в
   `src/main/resources/hibernate.cfg.xml`.
2. Консольный прогон: `src/main/java/persistence/HbmRun.java`.
3. Тесты: `mvn test`.
