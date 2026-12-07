
#include <iostream>
#include <string>
using namespace std;

int main() {

    string bits;

    cout << "Enter a binary bit sequence: ";
    getline(cin, bits);

    // Validate that the input is non-empty and contains only 0 and 1.
    if (bits.empty()) {
        cout << "Error: Input cannot be empty.\n";
        return 1;
    }

    for (char bit : bits) {
        if (bit != '0' && bit != '1') {
            cout << "Error: Enter only binary digits (0 and 1).\n";
            return 1;
        }
    }

    // Variables to store the encoded output.
    string unipolar, polar, nrzi, bipolar, manchester, differentialManchester;

    // Initial voltage levels for transition-based encoding.
    char nrziLevel = 'L';
    char differentialLevel = 'H';

    // First mark in Bipolar AMI will be High.
    char nextBipolarLevel = 'H';

    // Process every input bit.
    for (char bit : bits) {

        // Unipolar NRZ: 1 = High, 0 = Zero.
        unipolar += (bit == '1') ? 'H' : 'Z';

        // Polar NRZ-L: 1 = High, 0 = Low.
        polar += (bit == '1') ? 'H' : 'L';

        // NRZ-I: A 1 causes a transition; 0 causes no transition.
        if (bit == '1') {
            nrziLevel = (nrziLevel == 'H') ? 'L' : 'H';
        }
        nrzi += nrziLevel;

        // Bipolar AMI: Every 1 alternates between High and Low.
        if (bit == '1') {
            bipolar += nextBipolarLevel;
            nextBipolarLevel = (nextBipolarLevel == 'H') ? 'L' : 'H';
        } else {
            bipolar += 'Z';
        }

        // Manchester: 0 = High-Low, 1 = Low-High.
        if (bit == '0') {
            manchester += "HL ";
        } else {
            manchester += "LH ";
        }

        // Differential Manchester: Always transition in the middle.
        // A 0 also causes a transition at the beginning of the bit.
        if (bit == '0') {
            differentialLevel =
                (differentialLevel == 'H') ? 'L' : 'H';
        }

        differentialManchester += differentialLevel;

        // Mandatory middle transition.
        differentialLevel =
            (differentialLevel == 'H') ? 'L' : 'H';

        differentialManchester += differentialLevel;
        differentialManchester += ' ';
    }

    // Display all encoding results.
    cout << "\nInput Bits: " << bits << "\n";

    cout << "\n--- Line Encoding Results ---\n";

    cout << "Unipolar NRZ             : " << unipolar << "\n";
    cout << "Polar NRZ-L              : " << polar << "\n";
    cout << "NRZ-I                    : " << nrzi << "\n";
    cout << "Bipolar AMI              : " << bipolar << "\n";
    cout << "Manchester               : " << manchester << "\n";
    cout << "Differential Manchester  : "
         << differentialManchester << "\n";

    return 0;
}

/*
======================== TEST CASES ========================

TEST CASE 1: Normal input
Input: 10110

Expected:
Unipolar NRZ             : H Z H H Z
Polar NRZ-L              : H L H H L
NRZ-I                    : H H L H H
Bipolar AMI              : H Z L H Z
Manchester               : LH HL LH LH HL
Differential Manchester  : HL HL LH HL HL

TEST CASE 2: All zeros
Input: 0000

Expected:
Unipolar NRZ             : Z Z Z Z
Polar NRZ-L              : L L L L
NRZ-I                    : L L L L
Bipolar AMI              : Z Z Z Z
Manchester               : HL HL HL HL
Differential Manchester  : LH LH LH LH

TEST CASE 3: All ones
Input: 1111

Expected:
Unipolar NRZ             : H H H H
Polar NRZ-L              : H H H H
NRZ-I                    : H L H L
Bipolar AMI              : H L H L
Manchester               : LH LH LH LH
Differential Manchester  : HL LH HL LH

TEST CASE 4: Single zero
Input: 0

Expected:
Unipolar NRZ             : Z
Polar NRZ-L              : L
NRZ-I                    : L
Bipolar AMI              : Z
Manchester               : HL
Differential Manchester  : LH

TEST CASE 5: Single one
Input: 1

Expected:
Unipolar NRZ             : H
Polar NRZ-L              : H
NRZ-I                    : H
Bipolar AMI              : H
Manchester               : LH
Differential Manchester  : HL

TEST CASE 6: Invalid digit
Input: 10201

Expected:
Error: Enter only binary digits (0 and 1).

TEST CASE 7: Alphabetic input
Input: 10A01

Expected:
Error: Enter only binary digits (0 and 1).

TEST CASE 8: Empty input

Expected:
Error: Input cannot be empty.

============================================================
*/
