package com.foobnix.veliread.knowledge;

/**
 * Pure SM-2 (SuperMemo-2) spaced repetition scheduler for daily highlight review.
 * Quality grades:
 * - Again = 0 (reset reps, review tomorrow)
 * - Hard  = 3
 * - Good  = 4
 * - Easy  = 5
 */
public final class Sm2ReviewScheduler {

    public static final int GRADE_AGAIN = 0;
    public static final int GRADE_HARD = 3;
    public static final int GRADE_GOOD = 4;
    public static final int GRADE_EASY = 5;

    public static final double MIN_EASE = 1.3;
    public static final double DEFAULT_EASE = 2.5;
    public static final long DAY_MS = 24L * 60L * 60L * 1000L;

    public static final class ReviewState {
        public final int repetitions;
        public final int intervalDays;
        public final double easeFactor;
        public final long nextReviewAtMs;

        public ReviewState(int repetitions, int intervalDays, double easeFactor, long nextReviewAtMs) {
            this.repetitions = repetitions;
            this.intervalDays = intervalDays;
            this.easeFactor = easeFactor;
            this.nextReviewAtMs = nextReviewAtMs;
        }
    }

    private Sm2ReviewScheduler() {
    }

    public static ReviewState next(ReviewState current, int quality, long nowMs) {
        int q = Math.max(0, Math.min(5, quality));
        int reps = current == null ? 0 : current.repetitions;
        int interval = current == null ? 0 : current.intervalDays;
        double ease = current == null ? DEFAULT_EASE : current.easeFactor;

        if (q < 3) {
            reps = 0;
            interval = 1;
        } else {
            if (reps == 0) {
                interval = 1;
            } else if (reps == 1) {
                interval = 6;
            } else {
                interval = Math.max(1, (int) Math.round(interval * ease));
            }
            if (q == GRADE_EASY) {
                interval = Math.max(interval + 1, (int) Math.round(interval * 1.3));
            }
            reps += 1;
        }

        double delta = 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02);
        ease = Math.max(MIN_EASE, ease + delta);
        long nextAt = nowMs + interval * DAY_MS;
        return new ReviewState(reps, interval, ease, nextAt);
    }
}
