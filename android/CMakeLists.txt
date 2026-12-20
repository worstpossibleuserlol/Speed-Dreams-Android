cmake_minimum_required(VERSION 3.22.1)

project(SpeedDreamsAndroidPort LANGUAGES C CXX)

if(NOT ANDROID)
    message(FATAL_ERROR "Configure this project with the Android NDK toolchain.")
endif()

# SDL2 is built as a static archive by the Android vcpkg triplet. Its Android
# backend references NDK window, sensor, logging, EGL/GLES and OpenSL ES APIs.
# Apply the platform libraries to engine targets created below.
link_libraries(android log OpenSLES EGL GLESv1_CM GLESv2)

# NDK r27 needs explicit 16 KB ELF segment alignment on every shared object.
add_link_options(
    "-Wl,-z,max-page-size=16384"
    "-Wl,-z,common-page-size=16384"
)

set(CMAKE_POSITION_INDEPENDENT_CODE ON)
set(CMAKE_CXX_STANDARD 11)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

set(SD_ENGINE_SOURCE "${CMAKE_CURRENT_LIST_DIR}/../engine/speed-dreams-code")
option(SD_ANDROID_BUILD_ENGINE "Build the complete Speed Dreams native engine" OFF)
option(SD_ANDROID_ENHANCED_TRACK_MATERIALS "Enable the verified 200-map CC0 track material selector" ON)

# Pinned GL4ES provides the legacy desktop GL API used by PLIB/SSG while it
# renders through the GLES context supplied by SDL on Android.
set(NOX11 ON CACHE BOOL "Disable X11 in GL4ES" FORCE)
set(NOEGL ON CACHE BOOL "Use the SDL-created EGL context" FORCE)
set(NO_INIT_CONSTRUCTOR ON CACHE BOOL "Export manual GL4ES initialization for SDL" FORCE)
set(DEFAULT_ES 2 CACHE STRING "Default GL4ES backend: GLES 2" FORCE)
set(USE_ANDROID_LOG ON CACHE BOOL "Use Android logcat" FORCE)
set(GL4ES_AS_LIB ON CACHE BOOL "Build GL4ES as a CMake subproject" FORCE)
set(GLX_STUBS ON CACHE BOOL "Build GLX stubs required by PLIB on Android" FORCE)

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
# GL4ES gates its glext.h function prototypes behind this define on Android.
# The shim calls GL4ES-exported ARB program and mipmap functions directly.
target_compile_definitions(speed_dreams_glu_compat PRIVATE GL_GLEXT_PROTOTYPES=1)
target_link_libraries(speed_dreams_glu_compat PUBLIC GL)

if(SD_ANDROID_BUILD_ENGINE)
    if(NOT EXISTS "${SD_ENGINE_SOURCE}/CMakeLists.txt")
        message(FATAL_ERROR "Vendored Speed Dreams engine source is missing: ${SD_ENGINE_SOURCE}")
    endif()
    if(NOT EXISTS "${SD_ENGINE_SOURCE}/freesolid/CMakeLists.txt")
        message(FATAL_ERROR
            "Pinned FreeSOLID source is missing at ${SD_ENGINE_SOURCE}/freesolid. "
            "Fetch commit 2c0071923be6afb487ed4e3b84da501f0a2e7e2d before configuring.")
    endif()

    # First native profile: legacy SSG renderer, complete official engine
    # modules, no desktop OSG renderer or Java TrackEditor.
    set(SD_ASSUME_DATADIR ON CACHE BOOL "Game data is staged by the Android app bootstrapper" FORCE)
    set(OPTION_OSGGRAPH OFF CACHE BOOL "Disable the desktop OSG renderer" FORCE)
    set(OPTION_TRACKEDITOR OFF CACHE BOOL "Disable Java TrackEditor" FORCE)
    set(OPTION_OFFICIAL_ONLY ON CACHE BOOL "Build official engine modules only" FORCE)
    set(OPTION_CHECK_CONTENTS OFF CACHE BOOL "Do not require optional content during compile" FORCE)
    set(OPTION_3RDPARTY_EXPAT ON CACHE BOOL "Use the pinned Android Expat package" FORCE)
    set(OPTION_3RDPARTY_SQLITE3 OFF CACHE BOOL "Disable optional replay database" FORCE)
    set(OPTION_TINYGLTF OFF CACHE BOOL "Disable optional TinyGLTF integration" FORCE)
    set(OPTION_CLIENT_SERVER ON CACHE BOOL "Build the networked game modules" FORCE)
    set(OPTION_XRANDR OFF CACHE BOOL "No XRandR on Android" FORCE)
    set(OPTION_GLEXTPROTOTYPES ON CACHE BOOL "Enable GL4ES extension prototypes" FORCE)
    set(OPTION_USE_MACPORTS OFF CACHE BOOL "Do not use macOS package paths" FORCE)

    # PLIB/SSG and legacy renderer sources include <GL/gl.h> directly.
    include_directories("${GL4ES_INCLUDE_DIR}" "${CMAKE_BINARY_DIR}/speed-dreams-engine")
    if(SD_ANDROID_ENHANCED_TRACK_MATERIALS)
        add_compile_definitions(SD_ENHANCED_TRACK_MATERIALS)
    endif()
    list(PREPEND CMAKE_MODULE_PATH "${CMAKE_CURRENT_LIST_DIR}/cmake")

    add_subdirectory("${SD_ENGINE_SOURCE}" "${CMAKE_BINARY_DIR}/speed-dreams-engine")

    # SSG directly references legacy GLU calls and NV/GLX entry points.
    # These Android compatibility implementations live in this small static
    # library, which also brings in GL4ES as a transitive dependency.
    if(NOT TARGET ssggraph)
        message(FATAL_ERROR "The Android build must include the SSG graphics module.")
    endif()
    target_link_libraries(ssggraph speed_dreams_glu_compat)

    # Enable the 200-entry CC0 diffuse-material catalogue in the live SSG
    # track loader. The APK staging step provides the matching files under
    # the game's data directory before SDL_main starts.
    target_compile_definitions(ssggraph PRIVATE SD_ENHANCED_TRACK_MATERIALS=1)

    # OpenAL Soft's static archive is built with fmt formatting support.
    # The legacy FindOpenAL module returns only libopenal.a and drops fmt's
    # transitive dependency, so link the pinned vcpkg fmt target explicitly.
    if(TARGET snddefault)
        find_package(fmt CONFIG REQUIRED)
        target_link_libraries(snddefault fmt::fmt)
    endif()

    message(STATUS "Configured the complete Speed Dreams native engine for Android ARM64.")
else()
    message(STATUS "Configured GL4ES + GLU Android graphics foundation only.")
endif()
