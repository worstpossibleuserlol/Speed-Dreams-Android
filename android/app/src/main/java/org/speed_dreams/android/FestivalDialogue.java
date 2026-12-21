package org.speed_dreams.android;

/** Short original text dialogue for future pedestrian and festival-marshal events. */
public final class FestivalDialogue {
    private FestivalDialogue() { }

    public static String[] nearMissLines() {
        return new String[] {
            "Whoa! Watch where you're going!",
            "That was close. Slow down near the festival crowd.",
            "I'm getting out of the way!",
            "I'm telling a marshal about that."
        };
    }

    public static String[] marshalLines() {
        return new String[] {
            "Keep the paddock lane clear, please.",
            "Take it easy around the festival village.",
            "The next event is lining up at the start area.",
            "Nice clean driving. Keep it consistent."
        };
    }

    public static String[] friendlyLines() {
        return new String[] {
            "That car looks great.",
            "Are you joining the next event?",
            "See you out on the road."
        };
    }
}
