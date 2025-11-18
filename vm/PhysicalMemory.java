package vm;

/**
 * PhysicalMemory represents physical RAM containing a fixed number of frames.
 *
 * Each frame:
 *  - may be free or occupied
 *  - stores a VPN (virtual page number)
 *  - tracks lastUsedTime for LRU page replacement
 */
public class PhysicalMemory {

    // Number of frames in physical memory
    private final int frameCount;

    // Array of frame metadata
    private final FrameInfo[] frames;

    // Global time counter (incremented on each access)
    private int timeCounter;

    /**
     * Constructor: initialize all frames as free.
     */
    public PhysicalMemory(int frameCount) {
        this.frameCount = frameCount;
        this.frames = new FrameInfo[frameCount];
        this.timeCounter = 0;

        for (int i = 0; i < frameCount; i++) {
            frames[i] = new FrameInfo();  // each frame starts empty
        }
    }

    /**
     * Try to find a free frame. Returns index or -1 if none.
     */
    public int findFreeFrame() {
        for (int i = 0; i < frameCount; i++) {
            if (frames[i].free) {
                return i;
            }
        }
        return -1; // no free frame
    }

    /**
     * Allocate a frame to a given virtual page number (VPN).
     * Called when there is a free frame.
     */
    public void allocateFrame(int frameIndex, int vpn) {
        frames[frameIndex].free = false;
        frames[frameIndex].vpn = vpn;
        updateUsage(frameIndex);
    }

    /**
     * Mark frame as recently used.
     */
    public void updateUsage(int frameIndex) {
        timeCounter++;
        frames[frameIndex].lastUsedTime = timeCounter;
    }

    /**
     * Get the FrameInfo array (needed for LRUPageReplacement).
     */
    public FrameInfo[] getFrames() {
        return frames;
    }

    /**
     * Get VPN currently stored in frame.
     */
    public int getVpnInFrame(int frameIndex) {
        return frames[frameIndex].vpn;
    }
}

/**
 * FrameInfo describes a single physical frame.
 */
class FrameInfo {
    boolean free;
    int vpn;              // which virtual page currently occupies this frame
    int lastUsedTime;     // used for LRU eviction policy

    public FrameInfo() {
        this.free = true;       // starts free
        this.vpn = -1;          // no page stored yet
        this.lastUsedTime = 0;  // not used yet
    }
}
