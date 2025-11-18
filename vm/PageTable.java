package vm;

public class PageTable {

    private final PageTableEntry[] entries;

    public PageTable(int numVirtualPages) {
        entries = new PageTableEntry[numVirtualPages];
        for (int i = 0; i < numVirtualPages; i++) {
            entries[i] = new PageTableEntry();
        }
    }

    // Return the PageTableEntry object for a given virtual page number
    public PageTableEntry getEntry(int vpn) {
        return entries[vpn];
    }

    // Map a VPN to a physical frame (mark as valid)
    public void map(int vpn, int frameNumber) {
        PageTableEntry entry = entries[vpn];
        entry.valid = true;
        entry.referenced = true;
        entry.modified = false;
        entry.frameNumber = frameNumber;
        entry.permissionBits = 0b111; // read + write + execute
    }

    // Invalidate a VPN when it is evicted
    public void invalidate(int vpn) {
        PageTableEntry entry = entries[vpn];
        entry.valid = false;
        entry.frameNumber = -1;
        entry.referenced = false;
        entry.modified = false;
    }
}
