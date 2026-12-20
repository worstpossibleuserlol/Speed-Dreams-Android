/* SPDX-License-Identifier: GPL-2.0-or-later */
#include <cassert>
#include <cmath>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/graphic/ssggraph/wet_track.h"

int main()
{
    using namespace sdwettrack;
    const double nan = std::numeric_limits<double>::quiet_NaN();
    const double inf = std::numeric_limits<double>::infinity();

    assert(waterFraction(0) == 0.0);
    assert(waterFraction(1) > 0.0 && waterFraction(1) < waterFraction(3));
    assert(waterFraction(3) == 1.0);
    assert(waterFraction(-1) == 0.0);
    assert(waterFraction(99) == 1.0);

    assert(diffuseMultiplier(0.0, 1.0) == 1.0);
    assert(diffuseMultiplier(1.0, 1.0) == 0.84);
    assert(diffuseMultiplier(1.0, 0.0) == 1.0);
    assert(diffuseMultiplier(1.0, -1.0) == 1.0);
    assert(diffuseMultiplier(0.5, 0.5) < 1.0);
    assert(diffuseMultiplier(nan, inf) == 1.0);
    assert(std::isfinite(diffuseMultiplier(inf, nan)));
    return 0;
}
