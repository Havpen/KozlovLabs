// Вариант 1. Грузовая станция: фабрика создаёт тип вагона.
// main работает с WagonCreator и Wagon и не разбирает тип строкой.
public class FactoryAfter {

    private static int failedChecks = 0;

    public static void main(String[] args) {
        WagonCreator coveredCreator = new CoveredWagonCreator();
        WagonCreator platformCreator = new PlatformCreator();
        WagonCreator tankCreator = new TankWagonCreator();
        WagonCreator hopperCreator = new HopperWagonCreator();

        Wagon covered = coveredCreator.createWagon(68);
        Wagon platform = platformCreator.createWagon(71);
        Wagon tank = tankCreator.createWagon(66);
        Wagon hopper = hopperCreator.createWagon(70);

        check("крытый вагон описан так же, как в коде до",
                "Крытый вагон: грузоподъёмность 68.0 т, тарные и штучные грузы".equals(covered.description()));
        check("в описании крытого вагона есть грузоподъёмность",
                covered.description().contains("68.0") && covered.capacityTons() == 68.0);
        check("создатель крытого вагона дал CoveredWagon", covered instanceof CoveredWagon);

        check("платформа описана так же, как в коде до",
                "Платформа: грузоподъёмность 71.0 т, длинномерные и тяжеловесные грузы".equals(platform.description()));
        check("создатель платформы дал Platform", platform instanceof Platform);

        check("цистерна описана так же, как в коде до",
                "Цистерна: грузоподъёмность 66.0 т, наливные грузы".equals(tank.description()));
        check("создатель цистерны дал TankWagon", tank instanceof TankWagon);

        check("зерновоз добавлен новым классом и описан вместе с грузоподъёмностью",
                hopper instanceof HopperWagon
                        && hopper.description().contains("Зерновоз")
                        && hopper.description().contains("70.0")
                        && hopper.capacityTons() == 70.0);

        finishChecks();
    }

    static void finishChecks() {
        if (failedChecks > 0) {
            throw new AssertionError("не пройдено проверок: " + failedChecks);
        }
        System.out.println();
        System.out.println("Все проверки пройдены.");
    }

    static void check(String checkName, boolean passed) {
        System.out.println((passed ? "[OK]   " : "[FAIL] ") + checkName);
        if (!passed) {
            failedChecks++;
        }
    }
}

interface Wagon {
    String description();

    double capacityTons();
}

abstract class WagonCreator {
    abstract Wagon createWagon(double capacityTons);
}

class CoveredWagon implements Wagon {
    private final double capacityTons;

    CoveredWagon(double capacityTons) {
        this.capacityTons = capacityTons;
    }

    public String description() {
        return "Крытый вагон: грузоподъёмность " + capacityTons + " т, тарные и штучные грузы";
    }

    public double capacityTons() {
        return capacityTons;
    }
}

class CoveredWagonCreator extends WagonCreator {
    Wagon createWagon(double capacityTons) {
        return new CoveredWagon(capacityTons);
    }
}

class Platform implements Wagon {
    private final double capacityTons;

    Platform(double capacityTons) {
        this.capacityTons = capacityTons;
    }

    public String description() {
        return "Платформа: грузоподъёмность " + capacityTons + " т, длинномерные и тяжеловесные грузы";
    }

    public double capacityTons() {
        return capacityTons;
    }
}

class PlatformCreator extends WagonCreator {
    Wagon createWagon(double capacityTons) {
        return new Platform(capacityTons);
    }
}

class TankWagon implements Wagon {
    private final double capacityTons;

    TankWagon(double capacityTons) {
        this.capacityTons = capacityTons;
    }

    public String description() {
        return "Цистерна: грузоподъёмность " + capacityTons + " т, наливные грузы";
    }

    public double capacityTons() {
        return capacityTons;
    }
}

class TankWagonCreator extends WagonCreator {
    Wagon createWagon(double capacityTons) {
        return new TankWagon(capacityTons);
    }
}

class HopperWagon implements Wagon {
    private final double capacityTons;

    HopperWagon(double capacityTons) {
        this.capacityTons = capacityTons;
    }

    public String description() {
        return "Зерновоз: грузоподъёмность " + capacityTons + " т, зерновые грузы";
    }

    public double capacityTons() {
        return capacityTons;
    }
}

class HopperWagonCreator extends WagonCreator {
    Wagon createWagon(double capacityTons) {
        return new HopperWagon(capacityTons);
    }
}
