package vm;

public class TLB {

    private int[] vpnCache;
    private int[] frameCache;

    // simple TLB with N entries
    public TLB(int size) {
        vpnCache = new int[size];
        frameCache = new int[size];
        for (int i = 0; i < size; i++) vpnCache[i] = -1;
    }

    public int lookup(int vpn) {
        for (int i = 0; i < vpnCache.length; i++) {
            if (vpnCache[i] == vpn) {
                return frameCache[i];  // TLB HIT
            }
        }
        return -1; // TLB MISS
    }

    public void insert(int vpn, int frame) {
        // naive insertion: overwrite index 0
        vpnCache[0] = vpn;
        frameCache[0] = frame;
    }
}
