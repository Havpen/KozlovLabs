import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ShiftPlanFixed {

    static final double MAX_HOURS_PER_SHIFT = 10.0;
    static final String PLAN_FILE = "наряд.txt";

    private static int failedChecks = 0;

    public static void main(String[] args) throws IOException {
        List<Brigade> safeSample = new ArrayList<>();
        safeSample.add(new Brigade("Иванов", 8.0, true));
        safeSample.add(new Brigade("Петров", 4.0, true));
        safeSample.add(new Brigade("Сидоров", 6.0, true));
        String safePlan = make(safeSample, 2);
        check("на трёх годных бригадах наряд совпадает со старым методом",
                "Иванов; Петров; ".equals(safePlan));
        check("исходный список после расчёта цел", safeSample.size() == 3);

        List<Brigade> issuedSample = new ArrayList<>();
        issuedSample.add(new Brigade("Иванов", 11.0, true));
        issuedSample.add(new Brigade("Петров", 0.0, true));
        issuedSample.add(new Brigade("Сидоров", 4.5, false));
        issuedSample.add(new Brigade("Козлов", 8.0, true));
        String issuedPlan = make(issuedSample, 2);
        check("из выданного примера в наряд входят Петров и Козлов",
                "Петров; Козлов; ".equals(issuedPlan));
        check("выданный список не потерял бригады",
                issuedSample.size() == 4 && "Иванов".equals(issuedSample.get(0).lastName()));

        List<Brigade> onTheLimit = new ArrayList<>();
        onTheLimit.add(new Brigade("Орлов", 10.0, true));
        String limitPlan = make(onTheLimit, 1);
        check("ровно десять часов не считаются переработкой", "Орлов; ".equals(limitPlan));
        writePlan(limitPlan);
        String written = Files.readString(Path.of(PLAN_FILE), StandardCharsets.UTF_8);
        check("файл наряда совпадает со строкой этого же вызова", limitPlan.equals(written));

        check("если годных бригад меньше запроса, это ошибка аргумента",
                throwsIllegalArgument(issuedSample, 3, "подходящих бригад"));
        check("отрицательные часы отклоняются",
                throwsOnBrigade("Новиков", -1.0, "отрицательными"));
        check("нечисловые часы отклоняются",
                throwsOnBrigade("Сомов", Double.NaN, "числом"));
        check("отрицательное число мест отклоняется",
                throwsIllegalArgument(safeSample, -1, "отрицательным"));

        finishChecks();
    }

    static String make(List<Brigade> brigades, int requiredBrigades) {
        if (brigades == null) {
            throw new IllegalArgumentException("список бригад не задан");
        }
        if (requiredBrigades < 0) {
            throw new IllegalArgumentException("число мест в наряде не может быть отрицательным");
        }
        List<Brigade> suitable = new ArrayList<>();
        for (Brigade brigade : brigades) {
            if (brigade == null || brigade.lastName() == null || brigade.lastName().isBlank()) {
                throw new IllegalArgumentException("у бригады нет фамилии");
            }
            if (!Double.isFinite(brigade.hoursPerShift())) {
                throw new IllegalArgumentException("часы смены должны быть числом");
            }
            if (brigade.hoursPerShift() < 0) {
                throw new IllegalArgumentException("часы смены не могут быть отрицательными");
            }
            if (brigade.hoursPerShift() > MAX_HOURS_PER_SHIFT || !brigade.admitted()) {
                continue;
            }
            suitable.add(brigade);
        }
        if (suitable.size() < requiredBrigades) {
            throw new IllegalArgumentException(
                    "подходящих бригад " + suitable.size() + ", требуется " + requiredBrigades);
        }
        StringBuilder plan = new StringBuilder();
        for (int index = 0; index < requiredBrigades; index++) {
            plan.append(suitable.get(index).lastName()).append("; ");
        }
        return plan.toString();
    }

    static void writePlan(String result) {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(PLAN_FILE), StandardCharsets.UTF_8)) {
            writer.write(result);
        } catch (IOException exception) {
            throw new IllegalStateException("файл наряда не записан", exception);
        }
    }

    static boolean throwsIllegalArgument(List<Brigade> brigades, int requiredBrigades, String expectedText) {
        try {
            make(brigades, requiredBrigades);
        } catch (IllegalArgumentException exception) {
            String message = exception.getMessage();
            return message != null && message.contains(expectedText);
        }
        return false;
    }

    static boolean throwsOnBrigade(String lastName, double hours, String expectedText) {
        try {
            new Brigade(lastName, hours, true);
        } catch (IllegalArgumentException exception) {
            String message = exception.getMessage();
            return message != null && message.contains(expectedText);
        }
        return false;
    }

    static void check(String checkName, boolean passed) {
        System.out.println((passed ? "[OK]   " : "[FAIL] ") + checkName);
        if (!passed) {
            failedChecks++;
        }
    }

    static void finishChecks() {
        if (failedChecks > 0) {
            throw new AssertionError("не пройдено проверок: " + failedChecks);
        }
        System.out.println();
        System.out.println("Все проверки пройдены.");
    }
}

class Brigade {
    private final String lastName;
    private final double hoursPerShift;
    private final boolean admitted;

    Brigade(String lastName, double hoursPerShift, boolean admitted) {
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("у бригады нет фамилии");
        }
        if (!Double.isFinite(hoursPerShift)) {
            throw new IllegalArgumentException("часы смены должны быть числом");
        }
        if (hoursPerShift < 0) {
            throw new IllegalArgumentException("часы смены не могут быть отрицательными");
        }
        this.lastName = lastName;
        this.hoursPerShift = hoursPerShift;
        this.admitted = admitted;
    }

    String lastName() {
        return lastName;
    }

    double hoursPerShift() {
        return hoursPerShift;
    }

    boolean admitted() {
        return admitted;
    }
}
