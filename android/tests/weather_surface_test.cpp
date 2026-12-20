/* SPDX-License-Identifier: GPL-2.0-or-later */

#include <cassert>
#include <cmath>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/simu/simuv5/weather_surface.h"

int main()
{
    using namespace sdweather;
    const double nan = std::numeric_limits<double>::quiet_NaN();
    const double inf = std::numeric_limits<double>::infinity();

    const double dry = updateWaterFilm(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    assert(dry == 0.0);

    const double lightRain = updateWaterFilm(0.0, 0.25, 15.0, 1.0, 1.0, 1.0);
    const double heavyRain = updateWaterFilm(0.0, 1.0, 15.0, 1.0, 1.0, 1.0);
    assert(heavyRain > lightRain);
    assert(lightRain > 0.0 && heavyRain <= 1.0);

    const double drying = updateWaterFilm(0.8, 0.0, 25.0, 1.0, 1.0, 1.0);
    assert(drying < 0.8 && drying >= 0.0);

    const double wornFast = aquaplaningGripFactor(1.0, 0.0, 65.0);
    const double newFast = aquaplaningGripFactor(1.0, 1.0, 65.0);
    const double wornSlow = aquaplaningGripFactor(1.0, 0.0, 10.0);
    assert(wornFast < newFast);
    assert(wornFast < wornSlow);
    assert(wornFast >= 0.65 && newFast <= 1.0);

    // Tread depth must track wear, including a fully worn tyre.
    assert(treadDepthFromWear(0.0) == 1.0);
    assert(treadDepthFromWear(0.5) == 0.5);
    assert(treadDepthFromWear(1.0) == 0.0);
    assert(treadDepthFromWear(nan) == 0.0);

    // Invalid values must not leak NaN or infinity into the tyre model.
    assert(clampUnit(nan) == 0.0);
    assert(clampUnit(inf) == 0.0);
    assert(clampUnit(-inf) == 0.0);
    assert(std::isfinite(updateWaterFilm(nan, inf, nan, nan, inf, nan)));
    assert(std::isfinite(aquaplaningGripFactor(nan, inf, nan)));

    // Negative time and speed are clamped; large time steps are bounded.
    const double negativeTime = updateWaterFilm(0.5, 1.0, 15.0, 1.0, 1.0, -1.0);
    assert(negativeTime == 0.5);
    const double cappedTime = updateWaterFilm(0.5, 1.0, 15.0, 1.0, 1.0, 5.0);
    const double maxStep = updateWaterFilm(0.5, 1.0, 15.0, 1.0, 1.0, 0.25);
    assert(std::fabs(cappedTime - maxStep) < 1e-12);

    assert(updateWaterFilm(0.5, 1.0, 200.0, 0.0, 0.0, 10.0) <= 1.0);
    assert(updateWaterFilm(0.5, 0.0, 200.0, 1.0, 1.0, 10.0) >= 0.0);
    assert(std::isfinite(updateWaterFilm(0.5, 1.0, -100.0, 1.0, -1.0, 0.1)));
    return 0;
}
