#ifndef SPEED_DREAMS_ANDROID_PLIB_GLX_COMPAT_H
#define SPEED_DREAMS_ANDROID_PLIB_GLX_COMPAT_H

/* PLIB 1.8.5 fntTXF.cxx uses only glXGetCurrentContext().
 * SDL creates the EGL context on Android; GL4ES exports this query through
 * its GLX_STUBS build. Avoid importing unavailable desktop Xlib headers. */
#include <GL/gl.h>

#ifdef __cplusplus
extern "C" {
#endif

typedef struct __GLXcontextRec *GLXContext;
GLXContext glXGetCurrentContext(void);

#ifdef __cplusplus
}
#endif

#endif
