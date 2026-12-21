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
            "See you out on the road.",
            "The festival stage is open near the coast.",
            "I heard the hill route is looking good today."
        };
    }

    public static String[] annoyedLines() {
        return new String[] {
            "Hey! Watch where you're driving!",
            "This is a pedestrian area. Slow down!",
            "That was too close. Give people some room.",
            "I'm reporting that to the festival marshal."
        };
    }

    public static String[] stepAsideLines() {
        return new String[] {
            "Car coming through. I'll move over.",
            "I'll wait here until the road is clear.",
            "No thanks. I'll take the footpath."
        };
    }

    public static String[] reportIncidentLines() {
        return new String[] {
            "Marshal, please check the pedestrian crossing.",
            "A driver came too close to the crowd.",
            "Could someone keep the festival lane clear?"
        };
    }
}
