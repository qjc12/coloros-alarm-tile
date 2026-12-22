package io.jieh.alarmtile;

public final class AlarmStateTest {
    public static void main(String[] args) {
        check(!AlarmState.hasUpcoming(null, 1000), "none");
        check(!AlarmState.hasUpcoming(100L, 1000), "expired");
        check(!AlarmState.hasUpcoming(1000L, 1000), "already due");
        check(AlarmState.hasUpcoming(1001L, 1000), "next alarm");
        check(!AlarmState.hasUpcoming(null, 1000), "removed alarm");
        System.out.println("PASS 5 next-alarm state checks");
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }
}
