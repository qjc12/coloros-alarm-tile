package io.jieh.alarmtile;

final class AlarmState {
    private AlarmState() {}

    static boolean hasUpcoming(Long triggerMillis, long nowMillis) {
        return triggerMillis != null && triggerMillis > nowMillis;
    }
}
