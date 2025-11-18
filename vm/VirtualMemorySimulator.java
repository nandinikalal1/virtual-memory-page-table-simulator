package vm;

import java.util.Scanner;

/**
 * VirtualMemorySimulator
 *
 * This is the main entry point of the project.
 * It reads virtual addresses from the user
 * and asks MemoryManager to translate them
 * into physical addresses.
 */
public class VirtualMemorySimulator {

    public static void main(String[] args) {

        MemoryManager mm = new MemoryManager();
        Scanner scanner = new Scanner(System.in);

        System.out.println("===============================================");
        System.out.println("       Virtual Memory & Page Table Simulator   ");
        System.out.println("===============================================");
        System.out.println("Assumptions:");
        System.out.println("- 16-bit virtual address");
        System.out.println("- Page size: 256 bytes");
        System.out.println("- Offset bits: 8");
        System.out.println("- Physical frames: 4");
        System.out.println("- Replacement: LRU");
        System.out.println();
        System.out.println("Enter addresses like: 0x1FA2 or 8100");
        System.out.println("Type 'q' to exit.");
        System.out.println();

        while (true) {

            System.out.print("Virtual Address > ");
            String input = scanner.next().trim();

            // Exit
            if (input.equalsIgnoreCase("q")) {
                System.out.println("Exiting simulator...");
                break;
            }

            try {
                int virtualAddress;

                // HEX INPUT
                if (input.startsWith("0x") || input.startsWith("0X")) {
                    virtualAddress = Integer.parseInt(input.substring(2), 16);
                }
                // DECIMAL INPUT
                else {
                    virtualAddress = Integer.parseInt(input);
                }

                // Validate 16-bit range
                if (virtualAddress < 0 || virtualAddress >= 65536) {
                    System.out.println("ERROR: Address must be between 0 and 65535 (0x0000 - 0xFFFF)");
                    continue;
                }

                System.out.println("-----------------------------------------------");
                int physicalAddress = mm.translateAddress(virtualAddress);
                System.out.println("FINAL → Physical Address = " + physicalAddress);
                System.out.println("-----------------------------------------------");
                System.out.println();

            } catch (Exception e) {
                System.out.println("Invalid address. Try again.");
            }
        }

        scanner.close();
    }
}
