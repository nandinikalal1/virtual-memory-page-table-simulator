package vm;

public class LRUPageReplacement {

    public static int chooseVictimFrame(FrameInfo[] frames) {
        int lruIndex = 0;
        int oldestTime = frames[0].lastUsedTime;

        for (int i = 1; i < frames.length; i++) {
            if (frames[i].lastUsedTime < oldestTime) {
                oldestTime = frames[i].lastUsedTime;
                lruIndex = i;
            }
        }

        return lruIndex;
    }
}
