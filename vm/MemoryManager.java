package vm;

public class MemoryManager {

    // --- Basic VM constants ---
    static final int PAGE_SIZE = 256;          // bytes
    static final int OFFSET_BITS = 8;          // log2(256)
    static final int NUM_VIRTUAL_PAGES = 256;  // 16-bit VA with 8-bit offset -> 256 pages
    static final int NUM_FRAMES = 4;           // small physical memory

    // Replacement policy options
    public enum ReplacementPolicy {
        LRU,
        FIFO
    }

    private final PageTable pageTable;
    private final PhysicalMemory physicalMemory;
    private final ReplacementPolicy policy;
    private final FIFOPageReplacement fifoHelper;
    private final boolean verbose;

    // Metrics
    private long pageFaults = 0;
    private long translations = 0;

    // Default: LRU + verbose (used by VirtualMemorySimulator)
    public MemoryManager() {
        this(ReplacementPolicy.LRU, true);
    }

    // Constructor used for benchmark (policy + quiet)
    public MemoryManager(ReplacementPolicy policy, boolean verbose) {
        this.pageTable = new PageTable(NUM_VIRTUAL_PAGES);
        this.physicalMemory = new PhysicalMemory(NUM_FRAMES);
        this.policy = policy;
        this.verbose = verbose;

        if (policy == ReplacementPolicy.FIFO) {
            this.fifoHelper = new FIFOPageReplacement(NUM_FRAMES);
        } else {
            this.fifoHelper = null;
        }
    }

    public long getPageFaults() {
        return pageFaults;
    }

    public long getTranslations() {
        return translations;
    }

    /**
     * Translate virtual → physical address.
     */
    public int translateAddress(int virtualAddress) {
        translations++;

        int vpn = virtualAddress >>> OFFSET_BITS;
        int offset = virtualAddress & (PAGE_SIZE - 1);

        if (verbose) {
            System.out.println("VPN = " + vpn + ", Offset = " + offset);
        }

        PageTableEntry entry = pageTable.getEntry(vpn);
        int frameIndex;

        if (!entry.valid) {
            // PAGE FAULT
            pageFaults++;
            if (verbose) {
                System.out.println("PAGE FAULT for VPN " + vpn);
            }

            // Try free frame
            int freeFrame = physicalMemory.findFreeFrame();
            if (freeFrame != -1) {
                if (verbose) {
                    System.out.println("Using free frame " + freeFrame);
                }
                physicalMemory.allocateFrame(freeFrame, vpn);
                pageTable.map(vpn, freeFrame);
                frameIndex = freeFrame;
            } else {
                // Replacement
                FrameInfo[] frames = physicalMemory.getFrames();
                int victim;

                if (policy == ReplacementPolicy.LRU) {
                    victim = LRUPageReplacement.chooseVictimFrame(frames);
                } else {
                    victim = fifoHelper.chooseVictimFrame();
                }

                if (verbose) {
                    System.out.println("Evicting VPN " + frames[victim].vpn + " from frame " + victim);
                }

                pageTable.invalidate(frames[victim].vpn);

                physicalMemory.allocateFrame(victim, vpn);
                pageTable.map(vpn, victim);
                frameIndex = victim;
            }

        } else {
            // PAGE HIT
            frameIndex = entry.frameNumber;
            if (verbose) {
                System.out.println("PAGE HIT: VPN " + vpn + " is in frame " + frameIndex);
            }
            physicalMemory.updateUsage(frameIndex);
            entry.referenced = true;
        }

        int physicalAddress = frameIndex * PAGE_SIZE + offset;

        if (verbose) {
            System.out.println("Physical Address = " + physicalAddress);
        }

        return physicalAddress;
    }
}
