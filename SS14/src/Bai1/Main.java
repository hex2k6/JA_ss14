package Bai1;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        String from = args.length > 0 ? args[0] : "ACC01";
        String to   = args.length > 1 ? args[1] : "ACC02";
        BigDecimal amount = args.length > 2 ? new BigDecimal(args[2]) : new BigDecimal("1500.00");

        try {
            SafeTransferOptimized.transfer(from, to, amount);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}

