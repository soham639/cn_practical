
#include <iostream>
#include <vector>
#include <string>
#include <algorithm>
using namespace std;

// Function to draw waveform
void drawGraph(string title, vector<int> signal,
               string bits, int samplesPerBit) {

    const int W = 6;
    int n = signal.size();
    int cols = n * W + 1;

    // Rows: +V, 0V and -V
    vector<string> graph(5, string(cols, ' '));

    // Convert voltage into graph row
    auto getRow = [](int level) {
        if (level == 1) return 0;
        if (level == 0) return 2;
        return 4;
    };

    // Place characters in graph
    auto put = [&](int r, int c, char ch) {
        if (graph[r][c] != ' ' && graph[r][c] != ch)
            graph[r][c] = '+';
        else
            graph[r][c] = ch;
    };

    // Draw signal
    for (int i = 0; i < n; i++) {

        int currentRow = getRow(signal[i]);
        int start = i * W;
        int end = start + W;

        // Draw vertical transition
        if (i > 0) {
            int previousRow = getRow(signal[i - 1]);

            if (previousRow != currentRow) {
                int top = min(previousRow, currentRow);
                int bottom = max(previousRow, currentRow);

                for (int r = top; r <= bottom; r++)
                    put(r, start, '|');
            }
        }

        // Draw horizontal signal
        for (int c = start; c <= end; c++)
            put(currentRow, c, '-');
    }

    // Print title
    cout << "\n\n========== " << title
         << " ==========\n";

    // Print input bits above waveform
    string labels(cols, ' ');

    for (int i = 0; i < (int)bits.size(); i++) {
        int center = i * samplesPerBit * W
                     + samplesPerBit * W / 2;

        labels[center] = bits[i];
    }

    cout << "    " << labels << "\n";

    // Print waveform
    string rowLabels[5] = {"+V", " ", "0V", " ", "-V"};

    for (int r = 0; r < 5; r++) {
        cout << rowLabels[r] << "  "
             << graph[r] << "\n";
    }
}


int main() {

    string bits;

    cout << "Enter binary data: ";
    cin >> bits;

    // Validate input
    if (bits.empty()) {
        cout << "Input cannot be empty!\n";
        return 0;
    }

    for (char b : bits) {
        if (b != '0' && b != '1') {
            cout << "Invalid binary input!\n";
            return 0;
        }
    }

    vector<int> signal;

    // 1. UNIPOLAR NRZ
    signal.clear();

    for (char b : bits) {
        signal.push_back(b == '1' ? 1 : 0);
    }

    drawGraph("1. UNIPOLAR NRZ", signal, bits, 1);


    // 2. POLAR NRZ (NRZ-L)
    signal.clear();

    for (char b : bits) {
        signal.push_back(b == '1' ? 1 : -1);
    }

    drawGraph("2. POLAR NRZ", signal, bits, 1);


    // 3. NRZ-I
    signal.clear();

    int level = -1;  // Initial level LOW

    for (char b : bits) {

        if (b == '1')
            level = -level;

        signal.push_back(level);
    }

    drawGraph("3. NRZ-I", signal, bits, 1);


    // 4. BIPOLAR AMI
    signal.clear();

    int last = -1;

    for (char b : bits) {

        if (b == '0') {
            signal.push_back(0);
        }
        else {
            last = -last;
            signal.push_back(last);
        }
    }

    drawGraph("4. BIPOLAR AMI", signal, bits, 1);


    // 5. MANCHESTER
    signal.clear();

    for (char b : bits) {

        if (b == '1') {
            signal.push_back(-1); // LOW
            signal.push_back(1);  // HIGH
        }
        else {
            signal.push_back(1);  // HIGH
            signal.push_back(-1); // LOW
        }
    }

    drawGraph("5. MANCHESTER", signal, bits, 2);


    // 6. DIFFERENTIAL MANCHESTER
    signal.clear();

    level = 1; // Initial level HIGH

    for (char b : bits) {

        // Beginning transition for 0
        if (b == '0')
            level = -level;

        // First half
        signal.push_back(level);

        // Mandatory middle transition
        level = -level;

        // Second half
        signal.push_back(level);
    }

    drawGraph("6. DIFFERENTIAL MANCHESTER",
              signal, bits, 2);

    cout << "\n\nAll six encoding techniques completed!\n";

    return 0;
}
