/* SPDX-License-Identifier: GPL-2.0-or-later */
#include <cassert>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/graphic/ssggraph/auto_headlights.h"

int main()
{
    using namespace sdautoheadlights;
    const double nan = std::numeric_limits<double>::quiet_NaN();
    const double inf = std::numeric_limits<double>::infinity();

    assert(!shouldEnableLowBeam(0.0, 0));
    assert(!shouldEnableLowBeam(0.9, 0));
    assert(shouldEnableLowBeam(1.0, 0));
    assert(shouldEnableLowBeam(3.0, 0));
    assert(shouldEnableLowBeam(0.0, 1));
    assert(shouldEnableLowBeam(0.0, 2));
    assert(shouldEnableLowBeam(0.0, 3));
    assert(!shouldEnableLowBeam(0.0, 4));
    assert(!shouldEnableLowBeam(0.0, -1));
    assert(!shouldEnableLowBeam(nan, 0));
    assert(!shouldEnableLowBeam(inf, 0));
    return 0;
}
