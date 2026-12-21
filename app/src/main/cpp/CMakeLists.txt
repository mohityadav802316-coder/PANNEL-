cmake_minimum_required(VERSION 3.22.1)

project("vgl_engine" LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(
    vgl_engine
    SHARED
    logger.cpp
    state_manager.cpp
    config_manager.cpp
    feature_manager.cpp
    core_engine.cpp
    jni_bridge.cpp
)

target_include_directories(vgl_engine PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})

find_library(log-lib log)

target_link_libraries(
    vgl_engine
    ${log-lib}
)
