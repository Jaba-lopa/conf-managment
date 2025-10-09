package e2e.fakes;

import java.time.LocalDate;
import java.time.YearMonth;

public class FakeCal {

    public String execute() {
        LocalDate today = LocalDate.now();
        return printCalendar(today);
    }

    private String printCalendar(LocalDate today) {
        String result
                = "    %s %d".formatted(today.getMonth(), today.getYear()) + "\n"
                + "Mo Tu We Th Fr Sa Su" + "\n";

        YearMonth yearMonth = YearMonth.of(today.getYear(), today.getMonthValue());

        LocalDate firsDate = yearMonth.atDay(1);
        int daysInMonth = yearMonth.lengthOfMonth();
        int firstDayOfWeek = firsDate.getDayOfWeek().getValue();

        for (int i = 1; i < firstDayOfWeek; i++) {
            result += "   ";
        }

        for (int day = 1; day <= daysInMonth; day++) {
            result += "%2d ".formatted(day);
            if ((firstDayOfWeek - 1 + day) % 7 == 0) {
                result += "\n";
            }
        }
        result += "\n";

        return result;
    }
};
