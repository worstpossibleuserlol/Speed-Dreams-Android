/* SPDX-License-Identifier: GPL-2.0-or-later */
#include <cassert>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/graphic/ssggraph/brake_glow.h"

int main()
{
    using namespace ssdbrakeglow;
    const double nan = std::numeric_limits<double>::quiet_NaN();
    const double inf = std::numeric_limits<double>::infinity();

    assert(layerCount(0.0, 0.0) == 0);
    assert(layerCount(0.01, 0.0) == 1);
    assert(layerCount(0.34, 0.0) == 2);
    assert(layerCount(0.67, 0.0) == 3);
    assert(layerCount(1.0, 0.0) == 4);
    assert(layerCount(0.0, 0.75) == 3);
    assert(layerCount(0.25, 0.90) == 3);
    assert(layerCount(2.0, 0.0) == 4);
    assert(layerCount(-1.0, 0.0) == 0);
    assert(layerCount(nan, inf) == 0);
    return 0;
}
