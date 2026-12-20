cmake_minimum_required(VERSION 3.22.1)

project(SpeedDreamsAndroidGraphicsFoundation LANGUAGES C CXX)

if(NOT ANDROID)
    message(FATAL_ERROR "Configure this project with the Android NDK toolchain.")
endif()

set(CMAKE_POSITION_INDEPENDENT_CODE ON)

# The GL4ES revision used by the Android compatibility layer is pinned. Fetching
# it at configure time avoids a nested submodule inside the vendored engine tree.
set(NOX11 ON CACHE BOOL "Disable X11 in GL4ES" FORCE)
set(NOEGL ON CACHE BOOL "Use the SDL-created EGL context" FORCE)
set(DEFAULT_ES 2 CACHE STRING "Default GL4ES backend: GLES 2" FORCE)
set(USE_ANDROID_LOG ON CACHE BOOL "Use Android logcat" FORCE)
set(GL4ES_AS_LIB ON CACHE BOOL "Build GL4ES as a CMake subproject" FORCE)

include(FetchContent)
FetchContent_Declare(
    gl4es
    GIT_REPOSITORY https://github.com/ptitSeb/gl4es.git
    GIT_TAG afa2a3466a91b6e84c284e95e7586107c4cbd869
    GIT_SHALLOW FALSE
)
FetchContent_GetProperties(gl4es)
if(NOT gl4es_POPULATED)
    FetchContent_Populate(gl4es)
endif()

set(GL4ES_INCLUDE_DIR "${gl4es_SOURCE_DIR}/include")
if(NOT EXISTS "${GL4ES_INCLUDE_DIR}/GL/gl.h")
    message(FATAL_ERROR "Pinned GL4ES checkout is missing its public GL headers.")
endif()

add_subdirectory("${gl4es_SOURCE_DIR}" "${CMAKE_BINARY_DIR}/gl4es")
if(NOT TARGET GL)
    message(FATAL_ERROR "Pinned GL4ES source did not define the expected GL target.")
endif()
set_target_properties(GL PROPERTIES OUTPUT_NAME GL SUFFIX ".so")

add_library(speed_dreams_glu_compat STATIC src/glu_compat.cpp)
target_include_directories(speed_dreams_glu_compat PUBLIC "${GL4ES_INCLUDE_DIR}")
target_link_libraries(speed_dreams_glu_compat PUBLIC GL)

message(STATUS "Configured GL4ES + GLU Android graphics compatibility foundation.")
message(STATUS "This target does not compile the full Speed Dreams engine or package an APK.")
