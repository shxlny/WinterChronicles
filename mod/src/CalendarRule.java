package winterchronicles;

final class CalendarRule {
    static final int LAST_DAY = 31;

    static int giftCount(int day) {
        return day == LAST_DAY ? 5 : day % 7 == 0 ? 2 : 1;
    }

    static int next(int days, int lastDate, int today) {
        return days < 0 || days >= LAST_DAY || today <= lastDate ? 0 : days + 1;
    }
}
