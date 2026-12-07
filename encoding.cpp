#include <iostream>
#include <vector>
using namespace std;

// 1. Unipolar NRZ
void unipolar(vector<int> bits) {
    cout << "\nUnipolar NRZ: ";
    for (int bit : bits)
        cout << (bit == 1 ? 1 : 0) << " ";
}

// 2. Polar NRZ
void polar(vector<int> bits) {
    cout << "\nPolar NRZ: ";
    for (int bit : bits)
        cout << (bit == 1 ? 1 : -1) << " ";
}

// 3. NRZ Inverted
void nrzi(vector<int> bits) {
    int level = -1;

    cout << "\nNRZ-I: ";
    for (int bit : bits) {
        if (bit == 1)
            level = -level;

        cout << level << " ";
    }
}

// 4. Bipolar AMI
void bipolar(vector<int> bits) {
    int level = -1;

    cout << "\nBipolar AMI: ";
    for (int bit : bits) {
        if (bit == 1) {
            level = -level;
            cout << level << " ";
        } else {
            cout << 0 << " ";
        }
    }
}

// 5. Manchester Encoding
void manchester(vector<int> bits) {
    cout << "\nManchester: ";
    for (int bit : bits) {
        if (bit == 0)
            cout << "+1 -1 ";
        else
            cout << "-1 +1 ";
    }
}

// 6. Differential Manchester
void differentialManchester(vector<int> bits) {
    int level = 1;

    cout << "\nDifferential Manchester: ";

    for (int bit : bits) {
        // 0 means transition at beginning
        if (bit == 0)
            level = -level;

        cout << level << " ";

        // Always transition in the middle
        level = -level;

        cout << level << " ";
    }
}

int main() {
    int n;

    cout << "Enter number of bits: ";
    cin >> n;

    vector<int> bits(n);

    cout << "Enter binary bits: ";
    for (int i = 0; i < n; i++) {
        cin >> bits[i];

        if (bits[i] != 0 && bits[i] != 1) {
            cout << "Invalid bit!";
            return 0;
        }
    }

    unipolar(bits);
    polar(bits);
    nrzi(bits);
    bipolar(bits);
    manchester(bits);
    differentialManchester(bits);

    cout << endl;

    return 0;
}
