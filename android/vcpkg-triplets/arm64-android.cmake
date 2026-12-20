# Android arm64-v8a triplet with GL4ES headers visible while building
# legacy PLIB. The NDK itself remains the chainloaded Android toolchain.
if(NOT DEFINED ENV{VCPKG_ROOT})
    message(FATAL_ERROR "VCPKG_ROOT must point at the pinned vcpkg checkout.")
endif()
include("$ENV{VCPKG_ROOT}/triplets/arm64-android.cmake")

if(NOT DEFINED ENV{SPEED_DREAMS_GL4ES_INCLUDE})
    message(FATAL_ERROR "SPEED_DREAMS_GL4ES_INCLUDE must point at the pinned GL4ES include directory.")
endif()
set(_sd_gl4es_include "$ENV{SPEED_DREAMS_GL4ES_INCLUDE}")
if(NOT EXISTS "${_sd_gl4es_include}/GL/gl.h")
    message(FATAL_ERROR "GL4ES public headers were not found at ${_sd_gl4es_include}.")
endif()

string(APPEND VCPKG_C_FLAGS " -I${_sd_gl4es_include}")
string(APPEND VCPKG_CXX_FLAGS " -I${_sd_gl4es_include}")
