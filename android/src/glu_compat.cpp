#include <EGL/egl.h>
#include <GL/gl.h>
#include <GL/glu.h>
#include <GL/glext.h>

#include <cstring>
#include <string>

// GL4ES owns the GLES context through SDL/EGL. PLIB's Linux SSG code only
// checks whether a GLX context is current, so expose the actual EGL context
// through the GLX query it expects.
extern "C" void* GLAPIENTRY glXGetCurrentContext(void)
{
    const EGLContext context = eglGetCurrentContext();
    return context == EGL_NO_CONTEXT ? nullptr : context;
}

// The legacy SSG path calls these two GLU functions. Keep the implementation
// scoped to the operations used by this engine rather than importing desktop
// GLU or an X11-dependent implementation.
extern "C" const GLubyte* GLAPIENTRY gluErrorString(GLenum error)
{
    switch (error) {
    case GL_NO_ERROR: return reinterpret_cast<const GLubyte*>("no error");
    case GL_INVALID_ENUM: return reinterpret_cast<const GLubyte*>("invalid enum");
    case GL_INVALID_VALUE: return reinterpret_cast<const GLubyte*>("invalid value");
    case GL_INVALID_OPERATION: return reinterpret_cast<const GLubyte*>("invalid operation");
    case GL_OUT_OF_MEMORY: return reinterpret_cast<const GLubyte*>("out of memory");
#ifdef GL_STACK_OVERFLOW
    case GL_STACK_OVERFLOW: return reinterpret_cast<const GLubyte*>("stack overflow");
#endif
#ifdef GL_STACK_UNDERFLOW
    case GL_STACK_UNDERFLOW: return reinterpret_cast<const GLubyte*>("stack underflow");
#endif
    case GLU_INVALID_ENUM: return reinterpret_cast<const GLubyte*>("GLU invalid enum");
    case GLU_INVALID_VALUE: return reinterpret_cast<const GLubyte*>("GLU invalid value");
    case GLU_OUT_OF_MEMORY: return reinterpret_cast<const GLubyte*>("GLU out of memory");
    case GLU_INCOMPATIBLE_GL_VERSION: return reinterpret_cast<const GLubyte*>("incompatible GL version");
    case GLU_INVALID_OPERATION: return reinterpret_cast<const GLubyte*>("GLU invalid operation");
    default: return reinterpret_cast<const GLubyte*>("unknown GL/GLU error");
    }
}

extern "C" GLint GLAPIENTRY gluBuild2DMipmaps(
    GLenum target,
    GLint internalFormat,
    GLsizei width,
    GLsizei height,
    GLenum format,
    GLenum type,
    const void* data)
{
    if (width <= 0 || height <= 0 || data == nullptr) {
        return GLU_INVALID_VALUE;
    }

    glTexImage2D(target, 0, internalFormat, width, height, 0, format, type, data);
    const GLenum uploadError = glGetError();
    if (uploadError != GL_NO_ERROR) {
        return uploadError == GL_OUT_OF_MEMORY ? GLU_OUT_OF_MEMORY :
               uploadError == GL_INVALID_ENUM ? GLU_INVALID_ENUM :
               uploadError == GL_INVALID_VALUE ? GLU_INVALID_VALUE : GLU_INVALID_OPERATION;
    }

    glGenerateMipmap(target);
    const GLenum mipmapError = glGetError();
    if (mipmapError != GL_NO_ERROR) {
        return mipmapError == GL_OUT_OF_MEMORY ? GLU_OUT_OF_MEMORY :
               mipmapError == GL_INVALID_ENUM ? GLU_INVALID_ENUM :
               mipmapError == GL_INVALID_VALUE ? GLU_INVALID_VALUE : GLU_INVALID_OPERATION;
    }
    return 0;
}

// The game's older NV fragment-program path is API-compatible with the ARB
// program entry points exposed by GL4ES. Adapt the target and translate the
// NV header before handing the assembly text to GL4ES' ARB parser.
static GLenum androidProgramTargetToArb(GLenum target)
{
#ifdef GL_FRAGMENT_PROGRAM_NV
    if (target == GL_FRAGMENT_PROGRAM_NV) return GL_FRAGMENT_PROGRAM_ARB;
#endif
#ifdef GL_VERTEX_PROGRAM_NV
    if (target == GL_VERTEX_PROGRAM_NV) return GL_VERTEX_PROGRAM_ARB;
#endif
    return target;
}

extern "C" void GLAPIENTRY glGenProgramsNV(GLsizei count, GLuint* programs)
{
    glGenProgramsARB(count, programs);
}

extern "C" void GLAPIENTRY glBindProgramNV(GLenum target, GLuint program)
{
    glBindProgramARB(androidProgramTargetToArb(target), program);
}

extern "C" void GLAPIENTRY glDeleteProgramsNV(GLsizei count, const GLuint* programs)
{
    glDeleteProgramsARB(count, programs);
}

extern "C" void GLAPIENTRY glLoadProgramNV(
    GLenum target,
    GLuint program,
    GLsizei length,
    const GLubyte* source)
{
    if (length < 0 || source == nullptr) return;

    std::string translated;
    const char* sourceText = reinterpret_cast<const char*>(source);
    if (length >= 7 && std::strncmp(sourceText, "!!FP1.0", 7) == 0) {
        translated.assign("!!ARBfp1.0");
        translated.append(sourceText + 7, static_cast<size_t>(length - 7));
    } else {
        translated.assign(sourceText, static_cast<size_t>(length));
    }

    const GLenum arbTarget = androidProgramTargetToArb(target);
    glBindProgramARB(arbTarget, program);
    glProgramStringARB(
        arbTarget,
        GL_PROGRAM_FORMAT_ASCII_ARB,
        static_cast<GLsizei>(translated.size()),
        translated.c_str());
}

extern "C" void GLAPIENTRY glProgramParameter4fvNV(
    GLenum target,
    GLuint index,
    const GLfloat* params)
{
    glProgramEnvParameter4fvARB(androidProgramTargetToArb(target), index, params);
}

// The original Speed Dreams GUI uses gluOrtho2D for its 2D overlay projection.
extern "C" void GLAPIENTRY gluOrtho2D(
    GLdouble left,
    GLdouble right,
    GLdouble bottom,
    GLdouble top)
{
    glOrtho(left, right, bottom, top, -1.0, 1.0);
}
