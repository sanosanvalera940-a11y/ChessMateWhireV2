#pragma once
#include <string>
#include <vector>
#include "board_detect.hpp"

inline std::string to_fen(const std::vector<Cell>& b) {
    std::string s;
    for (int r = 0; r < 8; ++r) {
        int e = 0;
        for (int c = 0; c < 8; ++c) {
            char p = b[r * 8 + c].piece;
            if (p == '.' || p == '?') { ++e; continue; }
            if (e) { s += char('0' + e); e = 0; }
            s += p;
        }
        if (e) s += char('0' + e);
        if (r < 7) s += '/';
    }
    s += " w - - 0 1";
    return s;
}
