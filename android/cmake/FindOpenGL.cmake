# Android OpenGL compatibility package backed by the GL4ES shared library.
# This module is intentionally only used by the Android superbuild.
if(NOT ANDROID)
    set(OPENGL_FOUND FALSE)
    set(OpenGL_FOUND FALSE)
    return()
endif()

if(NOT TARGET GL)
    message(FATAL_ERROR "GL4ES target 'GL' must be created before configuring the Speed Dreams engine")
endif()

if(NOT GL4ES_INCLUDE_DIR OR NOT EXISTS "${GL4ES_INCLUDE_DIR}/GL/gl.h")
    message(FATAL_ERROR "GL4ES_INCLUDE_DIR must point at the pinned GL4ES include directory")
endif()

if(NOT TARGET speed_dreams_glu_compat)
    message(FATAL_ERROR "speed_dreams_glu_compat must be created before configuring the Speed Dreams engine")
endif()

set(OPENGL_FOUND TRUE)
set(OpenGL_FOUND TRUE)
set(OPENGL_VERSION "2.1")
set(OpenGL_gl_LIBRARY GL)
set(OPENGL_LIBRARY GL)
set(OPENGL_LIBRARIES GL)
set(OPENGL_INCLUDE_DIR "${GL4ES_INCLUDE_DIR}")
set(OPENGL_INCLUDE_DIRS "${GL4ES_INCLUDE_DIR}")

# Speed Dreams' verified GUI dependency is gluOrtho2D. The Android
# superbuild supplies that symbol in speed_dreams_glu_compat.
set(OPENGL_GLU_FOUND TRUE)
set(OPENGL_glu_LIBRARY speed_dreams_glu_compat)
set(OPENGL_GLU_LIBRARY speed_dreams_glu_compat)
set(OPENGL_GLU_LIBRARIES speed_dreams_glu_compat)

mark_as_advanced(OPENGL_INCLUDE_DIR OPENGL_gl_LIBRARY OPENGL_glu_LIBRARY)
