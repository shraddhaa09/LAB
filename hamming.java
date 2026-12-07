
import java.util.Scanner;

public class HammingCode {

    static int[] code;
    static int n, m, r;

    // Function to calculate parity bits
    static void calculateParityBits() {
        r = 0;
        while (Math.pow(2, r) < m + r + 1) {
            r++;
        }
        n = m + r;
    }

    // Function to place data bits
    static void placeData(String data) {
        code = new int[n + 1];

        int j = 0;

        for (int i = 1; i <= n; i++) {
            if ((i & (i - 1)) != 0) {
                code[i] = data.charAt(j) - '0';
                j++;
            }
        }
    }

    // Function to calculate parity bits
    static void setParity() {
        for (int p = 1; p <= n; p = p * 2) {
            int parity = 0;

            for (int i = 1; i <= n; i++) {
                if ((i & p) != 0) {
                    parity = parity ^ code[i];
                }
            }

            code[p] = parity;
        }
    }

    // Function to display code
    static void display() {
        for (int i = 1; i <= n; i++) {
            System.out.print(code[i]);
        }
        System.out.println();
    }

    // Function to introduce error
    static void introduceError(int pos) {
        if (pos != 0) {
            code[pos] = 1 - code[pos];
        }
    }

    // Function to detect error
    static int detectError() {
        int syndrome = 0;

        for (int p = 1; p <= n; p = p * 2) {
            int parity = 0;

            for (int i = 1; i <= n; i++) {
                if ((i & p) != 0) {
                    parity = parity ^ code[i];
                }
            }

            if (parity != 0) {
                syndrome = syndrome + p;
            }
        }

        return syndrome;
    }

    // Function to correct error
    static void correctError(int pos) {
        if (pos > 0 && pos <= n) {
            code[pos] = 1 - code[pos];
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter 7-bit or 8-bit data: ");
        String data = sc.next();

        m = data.length();

        if ((m != 7 && m != 8) || !data.matches("[01]+")) {
            System.out.println("Invalid input!");
            sc.close();
            return;
        }

        calculateParityBits();
        placeData(data);
        setParity();

        System.out.print("Hamming Code: ");
        display();

        System.out.print("Enter error position (0 for no error): ");
        int pos = sc.nextInt();

        if (pos < 0 || pos > n) {
            System.out.println("Invalid position!");
            sc.close();
            return;
        }

        introduceError(pos);

        System.out.print("Received Code: ");
        display();

        int error = detectError();

        System.out.println("Syndrome: " + error);

        if (error == 0) {
            System.out.println("No error detected.");
        } else {
            System.out.println("Error at position: " + error);

            correctError(error);

            System.out.println("Error corrected.");
        }

        System.out.print("Corrected Code: ");
        display();

        sc.close();
    }
}
