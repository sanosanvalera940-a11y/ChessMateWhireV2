#pragma once
#include <cstdint>
#include <vector>
#include <array>
#include <climits>

struct Cell { char piece; };

struct BoardDetector {
    int bx = 0, by = 704, size = 1080;
    std::vector<std::array<uint8_t, 256>> templates;
    std::vector<char> template_piece;

    int cell_px() const { return size / 8; }

    char classify(const uint8_t* pix, int w, int h, int stride, int cx, int cy) const {
        uint8_t g[256]{};
        int rad = cell_px() / 2;
        for (int y = 0; y < 16; ++y)
            for (int x = 0; x < 16; ++x) {
                int sx = cx - rad + (x * 2 * rad) / 16;
                int sy = cy - rad + (y * 2 * rad) / 16;
                if (sx < 0 || sy < 0 || sx >= w || sy >= h) { g[y * 16 + x] = 0; continue; }
                const uint8_t* p = pix + sy * stride + sx * 4;
                g[y * 16 + x] = (p[0] * 29 + p[1] * 150 + p[2] * 77) >> 8;
            }

        int mn = 255, mx = 0;
        for (int i = 0; i < 256; ++i) { mn = std::min(mn, (int)g[i]); mx = std::max(mx, (int)g[i]); }
        if (mx - mn < 40) return '.';

        if (templates.empty()) return '?';
        int best = INT_MAX; char bp = '?';
        for (size_t k = 0; k < templates.size(); ++k) {
            int s = 0;
            for (int i = 0; i < 256; ++i) { int d = int(g[i]) - int(templates[k][i]); s += d * d; }
            if (s < best) { best = s; bp = template_piece[k]; }
        }
        return bp;
    }

    std::vector<Cell> read(const uint8_t* pix, int w, int h, int stride) const {
        std::vector<Cell> out(64, {'.'});
        int cs = cell_px();
        for (int r = 0; r < 8; ++r)
            for (int c = 0; c < 8; ++c) {
                int cx = bx + c * cs + cs / 2;
                int cy = by + r * cs + cs / 2;
                out[r * 8 + c].piece = classify(pix, w, h, stride, cx, cy);
            }
        return out;
    }
};
