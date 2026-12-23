#include <jni.h>
#include <string>
#include "board_detect.hpp"
#include "fen.hpp"
#include "uci_bridge.hpp"

static BoardDetector g_det;
static std::string g_best;

extern "C" JNIEXPORT void JNICALL
Java_com_donix_chessmatewhite_NativeBridge_onFrame(
        JNIEnv* env, jclass, jobject buf, jint w, jint h, jint stride) {
    void* p = env->GetDirectBufferAddress(buf);
    if (!p) return;
    auto cells = g_det.read(static_cast<const uint8_t*>(p), w, h, stride);
    std::string fen = to_fen(cells);
    g_best = uci::best_move(fen, 300);
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_donix_chessmatewhite_NativeBridge_bestMove(JNIEnv* env, jclass) {
    return env->NewStringUTF(g_best.c_str());
}

extern "C" JNIEXPORT void JNICALL
Java_com_donix_chessmatewhite_NativeBridge_setBoardProfile(
        JNIEnv*, jclass, jint bx, jint by, jint size) {
    g_det.bx = bx; g_det.by = by; g_det.size = size;
}

extern "C" JNIEXPORT void JNICALL
Java_com_donix_chessmatewhite_NativeBridge_resetGame(JNIEnv*, jclass) {
    g_best.clear();
}
