/* SPDX-License-Identifier: GPL-2.0-or-later */
#include <cassert>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/graphic/ssggraph/auto_headlights.h"

int main()
{
    using namespace sdautoheadlights;
    const double nan = std::numeric_limits<double>::quiet_NaN();
    const double inf = std::numeric_limits<double>::infinity();

    assert(!shouldEnableLowBeam(0.0));
    assert(!shouldEnableLowBeam(0.149));
    assert(shouldEnableLowBeam(0.15));
    assert(shouldEnableLowBeam(0.5));
    assert(shouldEnableLowBeam(2.0));
    assert(!shouldEnableLowBeam(-1.0));
    assert(!shouldEnableLowBeam(nan));
    assert(!shouldEnableLowBeam(inf));
    return 0;
}
