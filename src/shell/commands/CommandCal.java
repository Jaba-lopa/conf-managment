package shell.commands;

import java.time.LocalDate;
import java.time.YearMonth;

public class CommandCal extends Command {

    @Override
    public boolean execute(String[] args) {
        LocalDate today = LocalDate.now();
        printCalendar(today);
        return true;
    }

    private void printCalendar(LocalDate today) {
        String daysOfWeek = "Mo Tu We Th Fr Sa Su";

        System.out.println("    %s %d".formatted(today.getMonth(), today.getYear()));

        System.out.println(daysOfWeek);

        YearMonth yearMonth = YearMonth.of(today.getYear(), today.getMonthValue());

        LocalDate firsDate = yearMonth.atDay(1);
        int daysInMonth = yearMonth.lengthOfMonth();
        int firstDayOfWeek = firsDate.getDayOfWeek().getValue();

        for (int i = 1; i < firstDayOfWeek; i++) {
            System.out.print("   ");
        }

        for (int day = 1; day <= daysInMonth; day++) {
            System.out.printf("%2d ", day);
            if ((firstDayOfWeek - 1 + day) % 7 == 0) {
                System.out.println();
            }
        }
        System.out.println();
        System.out.println();
    }
};
