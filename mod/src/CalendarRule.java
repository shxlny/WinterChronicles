package winterchronicles;

final class CalendarRule {
    static int next(int days, int lastDate, int today) {
        return days < 0 || days >= 31 || today <= lastDate ? 0 : days + 1;
    }
}
