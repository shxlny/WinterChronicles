package winterchronicles;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;

final class CalendarScreen extends GuiContainer {
    private static final int COLUMNS = 7;
    private static final int STEP = 28;
    private static final int CELL = 24;
    private static final int LEFT = 16;
    private static final int TOP = 45;
    private static final int GOLD = 0xfff5cc84;
    private final int days;

    CalendarScreen(int days) {
        super(new AdventCalendar.CalendarContainer());
        this.days = Math.max(0, Math.min(CalendarRule.LAST_DAY, days));
        field_146999_f = 224;
        field_147000_g = 208;
    }

    @Override
    protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
        int left = field_147003_i;
        int top = field_147009_r;
        func_73734_a(left, top, left + field_146999_f, top + field_147000_g, 0xff54838c);
        func_73734_a(left + 1, top + 1, left + field_146999_f - 1, top + field_147000_g - 1, 0xff142b40);
        func_73734_a(left + 1, top + 1, left + field_146999_f - 1, top + 41, 0xff234762);

        int center = left + field_146999_f / 2;
        func_73732_a(field_146289_q, I18n.func_135052_a("wc.calendar.title"), center, top + 10, GOLD);
        func_73732_a(field_146289_q, I18n.func_135052_a("wc.calendar.progress", days, CalendarRule.LAST_DAY),
                center, top + 24, 0xffe6f7ff);

        for (int day = 1; day <= CalendarRule.LAST_DAY; day++) {
            int x = left + LEFT + (day - 1) % COLUMNS * STEP;
            int y = top + TOP + (day - 1) / COLUMNS * STEP;
            boolean received = day <= days;
            boolean bonus = CalendarRule.giftCount(day) > 1;
            int border = day == days + 1 ? GOLD : received ? 0xff7acaa0 : 0xff365569;
            func_73734_a(x, y, x + CELL, y + CELL, border);
            func_73734_a(x + 1, y + 1, x + CELL - 1, y + CELL - 1, received ? 0xff286450 : 0xff1a3348);
            func_73732_a(field_146289_q, Integer.toString(day), x + CELL / 2, y + 8,
                    bonus ? GOLD : received ? 0xffeffff7 : 0xffb7d2df);
            if (bonus) func_73734_a(x + 10, y + 19, x + 14, y + 21, GOLD);
        }
        func_73732_a(field_146289_q, I18n.func_135052_a("wc.calendar.footer"),
                center, top + 191, 0xffb7d2df);
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        super.func_73863_a(mouseX, mouseY, partialTicks);
        int x = mouseX - field_147003_i - LEFT;
        int y = mouseY - field_147009_r - TOP;
        if (x < 0 || y < 0 || x / STEP >= COLUMNS || x % STEP >= CELL || y % STEP >= CELL) return;
        int day = y / STEP * COLUMNS + x / STEP + 1;
        if (day > CalendarRule.LAST_DAY) return;
        String tooltip = day <= days ? "wc.calendar.received" : "wc.calendar.pending";
        func_146279_a(I18n.func_135052_a(tooltip, CalendarRule.giftCount(day)), mouseX, mouseY);
    }
}
