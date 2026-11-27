package hei.school;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** Calculates the late-submission penalty applied to a grade out of 20. */
public final class LatePenalty {

    private static final int MAX_PENALTY_DAYS = 5;
    private static final BigDecimal DAILY_PENALTY = new BigDecimal("0.10");

    private LatePenalty() {
    }

    public static long daysLate(LocalDate deadline, LocalDateTime submittedAt) {
        if (deadline == null || !submittedAt.toLocalDate().isAfter(deadline)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(deadline, submittedAt.toLocalDate());
    }

    public static BigDecimal grade(double rawPoints, double maxPoints,
                                   LocalDate deadline, LocalDateTime submittedAt) {
        BigDecimal rawGrade = BigDecimal.valueOf(rawPoints)
                .multiply(BigDecimal.valueOf(20))
                .divide(BigDecimal.valueOf(maxPoints), 10, RoundingMode.HALF_UP);
        long daysLate = Math.min(daysLate(deadline, submittedAt), MAX_PENALTY_DAYS);
        BigDecimal factor = BigDecimal.ONE.subtract(DAILY_PENALTY.multiply(BigDecimal.valueOf(daysLate)));
        return rawGrade.multiply(factor).setScale(1, RoundingMode.HALF_UP);
    }
}
