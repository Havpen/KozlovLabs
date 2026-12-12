// Вариант 1. Грузовая станция: событие «вагон подан под погрузку».
// Станция знает только LoadingListener и не знает конкретные классы получателей.
import java.util.ArrayList;
import java.util.List;

public class ObserverAfter {

    private static int failedChecks = 0;

    public static void main(String[] args) {
        List<String> order = new ArrayList<>();
        FreightStation station = new FreightStation("Орша-Центральная");
        BoardDisplay board = new BoardDisplay(order);
        LoadingJournal journal = new LoadingJournal(order);
        NotificationMailing mailing = new NotificationMailing(order);
        AsuTransfer asu = new AsuTransfer(order);

        station.addListener(board);
        station.addListener(journal);
        station.addListener(mailing);
        station.wagonPlaced("51278431");

        System.out.println("Порядок первого события: " + order);

        check("после одного события в журнале ровно одна запись", journal.records.size() == 1);
        check("табло, журнал и рассылка получили один и тот же вагон",
                "51278431".equals(board.lastWagon)
                        && journal.records.get(0).contains("51278431")
                        && "51278431".equals(mailing.lastWagon));
        check("порядок совпадает с порядком подписки",
                order.equals(List.of("табло", "журнал", "рассылка")));

        station.removeListener(mailing);
        order.clear();
        station.wagonPlaced("24519006");
        check("после отписки рассылка новых вагонов не получает", mailing.received == 1);
        check("журнал накопил вторую запись", journal.records.size() == 2);

        station.addListener(asu);
        order.clear();
        station.wagonPlaced("67330018");
        check("четвёртый получатель подключён без правки FreightStation",
                "67330018".equals(asu.lastWagon) && order.equals(List.of("табло", "журнал", "АСУ")));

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

interface LoadingListener {
    void onWagonPlaced(String stationName, String wagonNumber);
}

class FreightStation {
    private final String stationName;
    private final List<LoadingListener> listeners = new ArrayList<>();

    FreightStation(String stationName) {
        this.stationName = stationName;
    }

    void addListener(LoadingListener listener) {
        listeners.add(listener);
    }

    void removeListener(LoadingListener listener) {
        listeners.remove(listener);
    }

    void wagonPlaced(String wagonNumber) {
        for (int index = 0; index < listeners.size(); index++) {
            listeners.get(index).onWagonPlaced(stationName, wagonNumber);
        }
    }
}

class BoardDisplay implements LoadingListener {
    private final List<String> order;
    String lastWagon = "";

    BoardDisplay(List<String> order) {
        this.order = order;
    }

    public void onWagonPlaced(String stationName, String wagonNumber) {
        order.add("табло");
        lastWagon = wagonNumber;
        System.out.println("[табло]  " + stationName + ": вагон " + wagonNumber + " подан под погрузку");
    }
}

class LoadingJournal implements LoadingListener {
    private final List<String> order;
    final List<String> records = new ArrayList<>();

    LoadingJournal(List<String> order) {
        this.order = order;
    }

    public void onWagonPlaced(String stationName, String wagonNumber) {
        order.add("журнал");
        records.add(stationName + ": вагон " + wagonNumber + " подан под погрузку");
        System.out.println("[журнал] " + records.get(records.size() - 1));
    }
}

class NotificationMailing implements LoadingListener {
    private final List<String> order;
    int received = 0;
    String lastWagon = "";

    NotificationMailing(List<String> order) {
        this.order = order;
    }

    public void onWagonPlaced(String stationName, String wagonNumber) {
        order.add("рассылка");
        received++;
        lastWagon = wagonNumber;
        System.out.println("[рассылка] " + stationName + ", вагон " + wagonNumber);
    }
}

class AsuTransfer implements LoadingListener {
    private final List<String> order;
    String lastWagon = "";

    AsuTransfer(List<String> order) {
        this.order = order;
    }

    public void onWagonPlaced(String stationName, String wagonNumber) {
        order.add("АСУ");
        lastWagon = wagonNumber;
        System.out.println("[АСУ]    " + stationName + ": передан вагон " + wagonNumber);
    }
}
