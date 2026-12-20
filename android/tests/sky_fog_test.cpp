/* SPDX-License-Identifier: GPL-2.0-or-later */
#include <cassert>
#include <cmath>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/graphic/ssggraph/sky_fog.h"

int main()
{
    using namespace sdskyfog;
    const double nan = std::numeric_limits<double>::quiet_NaN();
    const double inf = std::numeric_limits<double>::infinity();

    assert(std::fabs(fogDensity(10000.0, 2.0) - 0.0002) < 1e-12);
    assert(std::fabs(fogDensity(20000.0, 2.0) - 0.0001) < 1e-12);
    assert(fogDensity(0.0, 2.0) > fogDensity(10000.0, 2.0));
    assert(fogDensity(-1.0, 2.0) == fogDensity(0.0, 2.0));
    assert(std::isfinite(fogDensity(nan, 2.0)));
    assert(std::isfinite(fogDensity(inf, 2.0)));
    assert(std::isfinite(fogDensity(-inf, 2.0)));
    assert(std::isfinite(fogDensity(10000.0, nan)));
    assert(std::isfinite(fogDensity(10000.0, inf)));
    assert(fogDensity(1.0e30, 2.0) >= 0.000001);
    assert(fogDensity(0.0, 1.0e30) <= 0.1);
    assert(fogDensity(10000.0, -1.0) == 0.000001);
    return 0;
}
