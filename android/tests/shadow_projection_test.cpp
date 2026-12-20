/* SPDX-License-Identifier: GPL-2.0-or-later */
#include <cassert>
#include <cmath>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/graphic/ssggraph/shadow_projection.h"

int main()
{
    using namespace sdshadow;
    const double nan = std::numeric_limits<double>::quiet_NaN();
    const double inf = std::numeric_limits<double>::infinity();

    assert(projectedCoordinate(5.0, 0.0, 10.0) == 0.5);
    assert(projectedCoordinate(-5.0, 0.0, 10.0) == 0.0);
    assert(projectedCoordinate(15.0, 0.0, 10.0) == 1.0);
    assert(projectedCoordinate(5.0, 2.0, 2.0) == 0.5);
    assert(projectedCoordinate(5.0, 10.0, 0.0) == 0.5);
    assert(projectedCoordinate(nan, 0.0, 10.0) == 0.0);
    assert(projectedCoordinate(5.0, nan, 10.0) == 1.0);
    assert(projectedCoordinate(5.0, 0.0, nan) == 1.0);
    assert(projectedCoordinate(inf, 0.0, 10.0) == 0.0);
    assert(std::isfinite(projectedCoordinate(nan, inf, -inf)));
    assert(finiteOr(nan, 0.0) == 0.0);
    return 0;
}
