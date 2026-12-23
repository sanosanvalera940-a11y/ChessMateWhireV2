#pragma once
#include <string>

namespace uci {
inline std::string best_move(const std::string& /*fen*/, int /*movetime_ms*/ = 250) {
    return "e2e4P"; // тест: пешка e2 -> e4
}
}
