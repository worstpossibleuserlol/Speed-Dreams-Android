cmake_minimum_required(VERSION 3.22.1)

project(SpeedDreamsAndroidPort LANGUAGES C CXX)

include(GNUInstallDirs)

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
set(SD_BASE_DATA_SOURCE "${SD_ENGINE_SOURCE}/speed-dreams-data")
if(NOT EXISTS "${SD_BASE_DATA_SOURCE}/CMakeLists.txt")
    message(FATAL_ERROR
        "Pinned Speed Dreams base-data submodule is missing: ${SD_BASE_DATA_SOURCE}. "
        "Run git submodule update --init --recursive from the repository root."
    )
endif()

# Build and install the engine's pinned base data. This includes the built-in
# Downloads menu configuration and its official cars/tracks asset database URL.
set(SD_ASSUME_DATADIR OFF CACHE BOOL "Build and install the pinned Speed Dreams base data" FORCE)

# Stage the exact 100-material manifest as 2K diffuse maps. The legacy SSG
# renderer consumes these maps today; PBR companion maps remain in the source
# submodules until a shader path can sample them correctly.
set(SD_MATERIAL_ROOT "${CMAKE_CURRENT_LIST_DIR}/../assets/vendor")
set(SD_TEXTURE_MANIFEST "${CMAKE_CURRENT_LIST_DIR}/texture-materials.txt")
set(SD_ENHANCED_MATERIAL_STAGE "${CMAKE_BINARY_DIR}/data/textures/sd-enhanced")

if(NOT EXISTS "${SD_TEXTURE_MANIFEST}")
    message(FATAL_ERROR "Missing texture manifest: ${SD_TEXTURE_MANIFEST}")
endif()

file(STRINGS "${SD_TEXTURE_MANIFEST}" SD_TEXTURE_MANIFEST_LINES REGEX "^[^#].*")
list(LENGTH SD_TEXTURE_MANIFEST_LINES SD_TEXTURE_MANIFEST_COUNT)
if(NOT SD_TEXTURE_MANIFEST_COUNT EQUAL 100)
    message(FATAL_ERROR "Expected 100 texture manifest entries, found ${SD_TEXTURE_MANIFEST_COUNT}")
endif()

set(SD_STAGED_MATERIAL_COUNT 0)
foreach(material_entry IN LISTS SD_TEXTURE_MANIFEST_LINES)
    string(REPLACE "|" ";" material_fields "${material_entry}")
    list(LENGTH material_fields material_field_count)
    if(NOT material_field_count EQUAL 4)
        message(FATAL_ERROR "Malformed texture manifest entry: ${material_entry}")
    endif()

    list(GET material_fields 0 material_category)
    list(GET material_fields 1 material_vendor)
    list(GET material_fields 2 material_name)
    list(GET material_fields 3 material_map)

    if(NOT material_category MATCHES "^(asphalt|metal|tiles|terrain)$")
        message(FATAL_ERROR "Unknown texture category '${material_category}' in: ${material_entry}")
    endif()

    set(material_source "${SD_MATERIAL_ROOT}/${material_vendor}/${material_name}/${material_map}")
    if(NOT EXISTS "${material_source}")
        message(FATAL_ERROR "Missing 2K diffuse asset: ${material_source}. Run git submodule update --init --recursive.")
    endif()

    file(RELATIVE_PATH material_relative_path "${SD_MATERIAL_ROOT}" "${material_source}")
    set(material_destination "${SD_ENHANCED_MATERIAL_STAGE}/${material_relative_path}")
    get_filename_component(material_destination_dir "${material_destination}" DIRECTORY)
    file(MAKE_DIRECTORY "${material_destination_dir}")
    configure_file("${material_source}" "${material_destination}" COPYONLY)
    math(EXPR SD_STAGED_MATERIAL_COUNT "${SD_STAGED_MATERIAL_COUNT} + 1")
endforeach()

if(NOT SD_STAGED_MATERIAL_COUNT EQUAL 100)
    message(FATAL_ERROR "Expected to stage 100 diffuse maps, staged ${SD_STAGED_MATERIAL_COUNT}")
endif()
message(STATUS "Staged ${SD_STAGED_MATERIAL_COUNT} enhanced 2K track materials.")

install(DIRECTORY "${SD_ENHANCED_MATERIAL_STAGE}/"
        DESTINATION "${CMAKE_INSTALL_DATADIR}/games/speed-dreams-2/textures/sd-enhanced")

add_subdirectory("${SD_ENGINE_SOURCE}" "${CMAKE_BINARY_DIR}/speed-dreams-engine")
