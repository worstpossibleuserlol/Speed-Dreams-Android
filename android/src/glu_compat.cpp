#include <GL/gl.h>
#include <GL/glu.h>

// The Speed Dreams GUI uses gluOrtho2D for its 2D overlay projection.
// GL4ES supplies the legacy GL API but not a separate GLU shared library.
extern "C" void GLAPIENTRY gluOrtho2D(
    GLdouble left,
    GLdouble right,
    GLdouble bottom,
    GLdouble top)
{
    glOrtho(left, right, bottom, top, -1.0, 1.0);
}
