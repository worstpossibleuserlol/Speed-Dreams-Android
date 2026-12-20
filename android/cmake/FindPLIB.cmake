# Android PLIB discovery for the pinned vcpkg PLIB 1.8.5 port.
# The upstream engine finder expects legacy library names (plibul, plibsg,
# plibssg, ...); vcpkg's port installs libplib_*.a archives instead.
if(NOT ANDROID)
    include("${CMAKE_CURRENT_LIST_DIR}/../../engine/speed-dreams-code/cmake/FindPLIB.cmake")
    return()
endif()

set(_sd_plib_prefix "")
if(VCPKG_INSTALLED_DIR AND VCPKG_TARGET_TRIPLET)
    set(_sd_plib_prefix "${VCPKG_INSTALLED_DIR}/${VCPKG_TARGET_TRIPLET}")
elseif(CMAKE_PREFIX_PATH)
    foreach(_prefix IN LISTS CMAKE_PREFIX_PATH)
        if(EXISTS "${_prefix}/include/plib/ssg.h")
            set(_sd_plib_prefix "${_prefix}")
            break()
        endif()
    endforeach()
endif()

if(NOT _sd_plib_prefix OR NOT EXISTS "${_sd_plib_prefix}/include/plib/ssg.h")
    message(FATAL_ERROR
        "Android PLIB headers were not found. Expected vcpkg's pinned PLIB port at "
        "${VCPKG_INSTALLED_DIR}/${VCPKG_TARGET_TRIPLET}/include/plib/ssg.h.")
endif()

set(PLIB_INCLUDE_DIR "${_sd_plib_prefix}/include" CACHE PATH "Android PLIB include directory" FORCE)

find_library(PLIB_UL_LIBRARY NAMES plib_ul PATHS "${_sd_plib_prefix}/lib" NO_DEFAULT_PATH)
find_library(PLIB_JS_LIBRARY NAMES plib_js PATHS "${_sd_plib_prefix}/lib" NO_DEFAULT_PATH)
find_library(PLIB_SG_LIBRARY NAMES plib_sg PATHS "${_sd_plib_prefix}/lib" NO_DEFAULT_PATH)
find_library(PLIB_SL_LIBRARY NAMES plib_sl PATHS "${_sd_plib_prefix}/lib" NO_DEFAULT_PATH)
find_library(PLIB_SSG_LIBRARY NAMES plib_ssg PATHS "${_sd_plib_prefix}/lib" NO_DEFAULT_PATH)
find_library(PLIB_SSGAUX_LIBRARY NAMES plib_ssgAux plib_ssgaux PATHS "${_sd_plib_prefix}/lib" NO_DEFAULT_PATH)

include(FindPackageHandleStandardArgs)
find_package_handle_standard_args(PLIB
    REQUIRED_VARS
        PLIB_INCLUDE_DIR
        PLIB_UL_LIBRARY
        PLIB_JS_LIBRARY
        PLIB_SG_LIBRARY
        PLIB_SL_LIBRARY
        PLIB_SSG_LIBRARY
        PLIB_SSGAUX_LIBRARY
)

if(PLIB_FOUND)
    set(PLIB_INCLUDE_DIRS "${PLIB_INCLUDE_DIR}")
    set(PLIB_LIBRARY
        "${PLIB_UL_LIBRARY}"
        "${PLIB_JS_LIBRARY}"
        "${PLIB_SG_LIBRARY}"
        "${PLIB_SL_LIBRARY}"
        "${PLIB_SSG_LIBRARY}"
        "${PLIB_SSGAUX_LIBRARY}"
    )
    set(PLIB_VERSION "185")
    message(STATUS "Found Android PLIB 1.8.5 from vcpkg: ${_sd_plib_prefix}")
endif()

mark_as_advanced(
    PLIB_INCLUDE_DIR
    PLIB_UL_LIBRARY
    PLIB_JS_LIBRARY
    PLIB_SG_LIBRARY
    PLIB_SL_LIBRARY
    PLIB_SSG_LIBRARY
    PLIB_SSGAUX_LIBRARY
)
