vcpkg_check_linkage(ONLY_STATIC_LIBRARY)

vcpkg_download_distfile(ARCHIVE
    URLS "http://plib.sourceforge.net/dist/plib-1.8.5.tar.gz"
    FILENAME "plib-1.8.5.tar.gz"
    SHA512 17154cc77243fe576c2bcbcb0285b98aef1a0634658f5473e95fe0ac8fa3ed477dbe5620e44ccf0b7cc616f812af0cd44d6fcbba0c563180d3b61c9d6f158e1d
)

vcpkg_extract_source_archive(
    SOURCE_PATH
    ARCHIVE "${ARCHIVE}"
)

file(COPY "${CMAKE_CURRENT_LIST_DIR}/CMakeLists.txt" DESTINATION "${SOURCE_PATH}")

# PLIB 1.8.5 only declares these legacy aliases for Win32, but its OpenFlight
# reader uses them on every platform. Declare the same fixed-width aliases on
# Android rather than relying on libc to expose non-standard ushort/uint names.
vcpkg_replace_string(
    "${SOURCE_PATH}/src/ssg/ssgLoadFLT.cxx"
    "#ifdef UL_WIN32\ntypedef unsigned short ushort;\ntypedef unsigned int uint;\n#endif"
    "#if defined(UL_WIN32)\ntypedef unsigned short ushort;\ntypedef unsigned int uint;\n#elif defined(__ANDROID__)\ntypedef unsigned short ushort;\ntypedef unsigned int uint;\n#endif"
)

vcpkg_cmake_configure(
    SOURCE_PATH "${SOURCE_PATH}"
    OPTIONS
        "-DSD_ANDROID_GLX_COMPAT_INCLUDE=${CMAKE_CURRENT_LIST_DIR}/compat/include"
)

vcpkg_cmake_install()

file(REMOVE_RECURSE "${CURRENT_PACKAGES_DIR}/debug/include")

file(INSTALL "${SOURCE_PATH}/COPYING" DESTINATION "${CURRENT_PACKAGES_DIR}/share/${PORT}" RENAME copyright)
