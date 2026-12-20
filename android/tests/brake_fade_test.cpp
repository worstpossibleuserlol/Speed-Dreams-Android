/* SPDX-License-Identifier: GPL-2.0-or-later */
#include <cassert>
#include <cmath>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/simu/simuv5/brake_fade.h"

int main()
{
    using namespace sdbrake;
    const double nan = std::numeric_limits<double>::quiet_NaN();
    const double inf = std::numeric_limits<double>::infinity();

    assert(fadeFactor(0.0) == 1.0);
    assert(fadeFactor(0.65) == 1.0);
    assert(fadeFactor(0.825) < 1.0);
    assert(std::fabs(fadeFactor(1.0) - 0.72) < 1e-12);
    assert(fadeFactor(-1.0) == 1.0);
    assert(fadeFactor(inf) == 1.0);
    assert(std::isfinite(fadeFactor(nan)));

    const double cool = updateTemperature(0.3, 0.0, 0.3, 0.0, 20.0);
    const double hot = updateTemperature(0.3, 1000000.0, 0.3, 100.0, 0.0);
    assert(cool < 0.3);
    assert(hot > 0.3 && hot <= 1.0);
    assert(updateTemperature(1.0, 0.0, 0.3, 0.0, 200.0) < 1.0);
    assert(updateTemperature(nan, inf, inf, nan, nan) == 0.0);
    assert(updateTemperature(0.5, -1.0, -1.0, -1.0, -1.0) < 0.5);
    assert(std::isfinite(updateTemperature(inf, nan, inf, nan, inf)));
    return 0;
}
