/* SPDX-License-Identifier: GPL-2.0-or-later */
#include <cassert>
#include <cmath>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/graphic/ssggraph/tire_mark.h"

int main()
{
    using namespace sdtire_mark;
    const double nan = std::numeric_limits<double>::quiet_NaN();
    const double inf = std::numeric_limits<double>::infinity();

    assert(colorMultiplier(0.0) == 1.0);
    assert(colorMultiplier(1.0) < colorMultiplier(0.5));
    assert(colorMultiplier(1.0) >= 0.0);
    assert(colorMultiplier(-1.0) == 1.0);
    assert(colorMultiplier(inf) == 1.0);
    assert(colorMultiplier(nan) == 1.0);

    assert(skidOpacity(0.5, 0.0) == 0.5);
    assert(skidOpacity(0.5, 1.0) > skidOpacity(0.5, 0.0));
    assert(skidOpacity(1.0, 1.0) == 1.0);
    assert(skidOpacity(2.0, 1.0) == 1.0);
    assert(skidOpacity(-1.0, 1.0) == 0.0);
    assert(skidOpacity(nan, inf) == 0.0);
    return 0;
}
