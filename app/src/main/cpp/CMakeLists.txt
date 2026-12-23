cmake_minimum_required(VERSION 3.22.1)
project("chessmate")

add_library(chessmate SHARED jni_bridge.cpp)
target_include_directories(chessmate PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})

find_library(log-lib log)
target_link_libraries(chessmate ${log-lib})
