
public class HammingUtil {

    // Checks whether a position is a parity bit position.
    static boolean isParityPosition(int position) {
        return (position & (position - 1)) == 0;
    }

    // Finds the number of parity bits required.
    static int getParityCount(int dataLength) {
        int parityCount = 0;

        while (Math.pow(2, parityCount) < dataLength + parityCount + 1) {
            parityCount++;
        }

        return parityCount;
    }

    // Generates Hamming Code using even parity.
    static String encode(String data) {

        int dataLength = data.length();
        int parityCount = getParityCount(dataLength);
        int totalLength = dataLength + parityCount;

        char[] code = new char[totalLength + 1];

        int dataIndex = 0;

        // Place data bits in positions other than parity positions.
        for (int position = 1; position <= totalLength; position++) {

            if (!isParityPosition(position)) {
                code[position] = data.charAt(dataIndex);
                dataIndex++;
            }
        }

        // Calculate each parity bit.
        for (int i = 0; i < parityCount; i++) {

            int parityPosition = (int) Math.pow(2, i);
            int parity = 0;

            for (int position = 1; position <= totalLength; position++) {

                if ((position & parityPosition) != 0) {

                    if (code[position] == '1') {
                        parity = parity ^ 1;
                    }
                }
            }

            code[parityPosition] = (parity == 0) ? '0' : '1';
        }

        return new String(code, 1, totalLength);
    }

    // Detects and corrects a single-bit error.
    static String[] decode(String receivedCode, int dataLength) {

        int parityCount = getParityCount(dataLength);
        int totalLength = dataLength + parityCount;

        char[] code = new char[totalLength + 1];

        // Copy received bits into an array.
        for (int i = 1; i <= totalLength; i++) {
            code[i] = receivedCode.charAt(i - 1);
        }

        int errorPosition = 0;

        // Calculate the syndrome using parity checks.
        for (int i = 0; i < parityCount; i++) {

            int parityPosition = (int) Math.pow(2, i);
            int parity = 0;

            for (int position = 1; position <= totalLength; position++) {

                if ((position & parityPosition) != 0) {

                    if (code[position] == '1') {
                        parity = parity ^ 1;
                    }
                }
            }

            if (parity == 1) {
                errorPosition += parityPosition;
            }
        }

        // Flip the incorrect bit if a valid error position is found.
        if (errorPosition >= 1 && errorPosition <= totalLength) {

            code[errorPosition] =
                    (code[errorPosition] == '0') ? '1' : '0';
        }

        StringBuilder originalData = new StringBuilder();

        // Extract original data bits by skipping parity positions.
        for (int position = 1; position <= totalLength; position++) {

            if (!isParityPosition(position)) {
                originalData.append(code[position]);
            }
        }

        String correctedCode = new String(code, 1, totalLength);

        return new String[] {
            correctedCode,
            originalData.toString(),
            String.valueOf(errorPosition)
        };
    }

    // Checks whether the input contains only binary digits.
    static boolean isBinary(String data) {
        return data != null && data.matches("[01]+");
    }
}
