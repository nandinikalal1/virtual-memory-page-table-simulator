package vm;

/**
 * PageTableEntry represents one row in the page table.
 * It stores metadata about a virtual page.
 */
public class PageTableEntry {

    public boolean valid;        // whether page is in memory
    public boolean referenced;   // used recently
    public boolean modified;     // was written
    public int permissionBits;   // e.g., 0b111 for rwx
    public int frameNumber;      // frame index in physical memory

    /**
     * Default constructor – all values default to "not in memory".
     */
    public PageTableEntry() {
        this.valid = false;
        this.referenced = false;
        this.modified = false;
        this.permissionBits = 0; // no permissions by default
        this.frameNumber = -1;   // not in physical memory
    }
}
