package vm;
/**
 * Simple FIFO page replacement helper.
 * Keeps a pointer and evicts frames in round-robin order.
 */
public class FIFOPageReplacement {
    
    private final int numFrames;
    private int nextVictim;

    public FIFOPageReplacement(int numFrames) {
        this.numFrames = numFrames;
        this.nextVictim = 0;
    }

    public int chooseVictimFrame() {
        int victim = nextVictim;
        nextVictim = (nextVictim + 1) % numFrames;
        return victim;
    }
}
