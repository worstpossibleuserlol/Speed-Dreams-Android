cmake_minimum_required(VERSION 3.22.1)

project(SpeedDreamsAndroidPort LANGUAGES C CXX)

if(NOT ANDROID)
    message(FATAL_ERROR "Configure this directory with the Android NDK toolchain.")
endif()

set(SD_ENGINE_SOURCE "${CMAKE_CURRENT_LIST_DIR}/../engine/speed-dreams-code")
set(GL4ES_SOURCE "${CMAKE_CURRENT_LIST_DIR}/../third_party/gl4es")
if(NOT EXISTS "${SD_ENGINE_SOURCE}/CMakeLists.txt")
    message(FATAL_ERROR "Engine submodule missing: ${SD_ENGINE_SOURCE}")
endif()
if(NOT EXISTS "${GL4ES_SOURCE}/CMakeLists.txt")
    message(FATAL_ERROR "GL4ES submodule missing: ${GL4ES_SOURCE}")
endif()

# GL4ES uses the SDL-created EGL/GLES context; it must not create a
# separate EGL or X11 window/context of its own.
set(ANDROID ON CACHE BOOL "Build GL4ES for Android" FORCE)
set(NOX11 ON CACHE BOOL "Disable X11 in GL4ES" FORCE)
set(NOEGL ON CACHE BOOL "Use the SDL-created EGL context" FORCE)
set(DEFAULT_ES 2 CACHE STRING "Default GL4ES backend: GLES 2" FORCE)
set(USE_ANDROID_LOG ON CACHE BOOL "Use Android logcat" FORCE)
set(GL4ES_AS_LIB ON CACHE BOOL "Embed GL4ES as a CMake subproject" FORCE)

add_subdirectory("${GL4ES_SOURCE}" "${CMAKE_BINARY_DIR}/gl4es")
set_target_properties(GL PROPERTIES OUTPUT_NAME GL SUFFIX ".so")

set(GL4ES_INCLUDE_DIR "${GL4ES_SOURCE}/include" CACHE PATH "Pinned GL4ES public headers" FORCE)
# The legacy Speed Dreams targets include <GL/gl.h> directly; GL4ES provides those headers.
include_directories("${GL4ES_INCLUDE_DIR}")
add_library(speed_dreams_glu_compat STATIC src/glu_compat.cpp)
target_include_directories(speed_dreams_glu_compat PUBLIC "${GL4ES_INCLUDE_DIR}")
target_link_libraries(speed_dreams_glu_compat PUBLIC GL)

list(PREPEND CMAKE_MODULE_PATH "${CMAKE_CURRENT_LIST_DIR}/cmake")

# Start with the existing legacy renderer through GL4ES. OpenSceneGraph
# and its Android build are deliberately a later milestone.
set(OPTION_OSGGRAPH OFF CACHE BOOL "Build OSG renderer" FORCE)
set(OPTION_XRANDR OFF CACHE BOOL "Disable XRandR on Android" FORCE)
set(OPTION_GLEXTPROTOTYPES OFF CACHE BOOL "Do not use desktop GL extension prototypes" FORCE)
set(OPTION_TRACKEDITOR OFF CACHE BOOL "Do not build desktop TrackEditor tools" FORCE)
set(SD_ASSUME_DATADIR ON CACHE BOOL "Allow engine compilation before game data is packaged" FORCE)

add_subdirectory("${SD_ENGINE_SOURCE}" "${CMAKE_BINARY_DIR}/speed-dreams-engine")
