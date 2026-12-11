package io.github.efkrdnz.maidlink.ai;

/**
 * Tells when you start and stop talking, from how loud the microphone is: so a call with a
 * maid works without a push-to-talk key. Speech starts when it is loud for a moment, and ends
 * after a pause. Times are in milliseconds since the recording began.
 */
public final class SpeechGate {
    /** Louder than this starts speech; it must last {@link #START_MS}. */
    public static final float START = 0.08F;
    /** Quieter than this, for {@link #PAUSE_MS}, ends it. */
    public static final float KEEP = 0.04F;
    public static final int START_MS = 120;
    public static final int PAUSE_MS = 900;
    /** Shorter speech is a cough or a click: thrown away. */
    public static final int SHORTEST_MS = 450;
    /** Longer speech is cut here and sent. */
    public static final int LONGEST_MS = 20_000;
    /** How much sound before speech starts to keep, so the first word isn't clipped. */
    public static final int LEAD_MS = 300;

    public enum Event {
        /** Nothing to do. */
        NONE,
        /** Speech has started. */
        STARTED,
        /** Speech has ended: send it (from {@link #from()} to {@link #to()}). */
        ENDED,
        /** It was too short: throw it away. */
        DROPPED
    }

    private long loudSince = -1;
    private long startedAt = -1;
    private long lastLoud = -1;
    private long from;
    private long to;

    /** Whether you're talking now. */
    public boolean talking() {
        return startedAt >= 0;
    }

    /** Where the speech to send starts, ms into the recording. */
    public long from() {
        return from;
    }

    /** Where it ends. */
    public long to() {
        return to;
    }

    /** How loud ({@code level}, 0 to 1) it is {@code at} ms into the recording. */
    public Event feed(float level, long at) {
        if (startedAt < 0) {
            if (level >= START) {
                if (loudSince < 0) {
                    loudSince = at;
                }
                if (at - loudSince >= START_MS) {
                    startedAt = loudSince;
                    lastLoud = at;
                    return Event.STARTED;
                }
            } else {
                loudSince = -1;
            }
            return Event.NONE;
        }
        if (level >= KEEP) {
            lastLoud = at;
        }
        boolean paused = at - lastLoud >= PAUSE_MS;
        if (paused || at - startedAt >= LONGEST_MS) {
            from = Math.max(0, startedAt - LEAD_MS);
            to = paused ? lastLoud + 200 : at;
            long length = lastLoud - startedAt;
            reset();
            return length < SHORTEST_MS && paused ? Event.DROPPED : Event.ENDED;
        }
        return Event.NONE;
    }

    /** Forgets any speech under way. */
    public void reset() {
        loudSince = -1;
        startedAt = -1;
        lastLoud = -1;
    }
}
