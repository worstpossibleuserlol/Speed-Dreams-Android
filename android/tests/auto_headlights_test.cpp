/* SPDX-License-Identifier: GPL-2.0-or-later */
#include <cassert>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/graphic/ssggraph/auto_headlights.h"

int main()
{
    using namespace sdautoheadlights;
    const double nan = std::numeric_limits<double>::quiet_NaN();
    const double inf = std::numeric_limits<double>::infinity();

    // Wet-weather triggers use the actual discrete track levels.
    assert(!shouldEnableLowBeam(0.0, 0, 12.0 * 3600.0));
    assert(!shouldEnableLowBeam(0.9, 0, 12.0 * 3600.0));
    assert(shouldEnableLowBeam(1.0, 0, 12.0 * 3600.0));
    assert(shouldEnableLowBeam(3.0, 0, 12.0 * 3600.0));
    assert(shouldEnableLowBeam(0.0, 1, 12.0 * 3600.0));
    assert(shouldEnableLowBeam(0.0, 2, 12.0 * 3600.0));
    assert(shouldEnableLowBeam(0.0, 3, 12.0 * 3600.0));
    assert(!shouldEnableLowBeam(0.0, 4, 12.0 * 3600.0));
    assert(!shouldEnableLowBeam(0.0, -1, 12.0 * 3600.0));

    // Night sessions turn on dipped beams; daytime sessions do not.
    assert(shouldEnableLowBeam(0.0, 0, 0.0));
    assert(shouldEnableLowBeam(0.0, 0, 5.99 * 3600.0));
    assert(!shouldEnableLowBeam(0.0, 0, 6.0 * 3600.0));
    assert(!shouldEnableLowBeam(0.0, 0, 12.0 * 3600.0));
    assert(!shouldEnableLowBeam(0.0, 0, 17.99 * 3600.0));
    assert(shouldEnableLowBeam(0.0, 0, 18.0 * 3600.0));
    assert(shouldEnableLowBeam(0.0, 0, 23.99 * 3600.0));

    // Invalid clock values never force the night-time trigger.
    assert(!shouldEnableLowBeam(0.0, 0, -1.0));
    assert(!shouldEnableLowBeam(0.0, 0, 86400.0));
    assert(!shouldEnableLowBeam(0.0, 0, nan));
    assert(!shouldEnableLowBeam(0.0, 0, inf));
    return 0;
}
