/* SPDX-License-Identifier: GPL-2.0-or-later */
#include <cassert>
#include <cmath>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/graphic/ssggraph/tire_spray.h"

int main()
{
    using namespace sdtire_spray;
    const double nan = std::numeric_limits<double>::quiet_NaN();
    const double inf = std::numeric_limits<double>::infinity();

    assert(!shouldEmitWaterSpray(0.0, 35.0));
    assert(!shouldEmitWaterSpray(0.8, 1.0));
    assert(!shouldEmitWaterSpray(nan, 35.0));
    assert(!shouldEmitWaterSpray(0.8, inf));

    const double light = sprayStrength(0.25, 12.0);
    const double heavy = sprayStrength(0.8, 30.0);
    assert(light > 0.0 && light < heavy);
    assert(shouldEmitWaterSpray(0.8, 30.0));
    assert(sprayStrength(1.0, 999.0) <= 1.0);
    assert(sprayStrength(-1.0, 30.0) == 0.0);

    assert(trailingVelocityFactor(heavy) >= trailingVelocityFactor(light));
    assert(liftVelocity(heavy) >= liftVelocity(light));
    assert(particleLifetimeFactor(heavy) >= particleLifetimeFactor(light));
    assert(std::isfinite(trailingVelocityFactor(nan)));
    assert(std::isfinite(liftVelocity(inf)));
    assert(std::isfinite(particleLifetimeFactor(nan)));
    return 0;
}
