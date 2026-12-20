/* SPDX-License-Identifier: GPL-2.0-or-later */
#include <cassert>
#include <cmath>
#include <limits>
#include "../../engine/speed-dreams-code/src/modules/graphic/ssggraph/windshield_effects.h"

int main()
{
    using namespace sdwindshield;
    const double nan = std::numeric_limits<double>::quiet_NaN();
    const double inf = std::numeric_limits<double>::infinity();

    // The wiper advances by the same amount over one second at different FPS.
    double phase60 = 0.0;
    double phase30 = 0.0;
    for (int i = 0; i < 60; ++i)
        phase60 = advanceWiperPhase(phase60, 1.0 / 60.0, 0.8);
    for (int i = 0; i < 30; ++i)
        phase30 = advanceWiperPhase(phase30, 1.0 / 30.0, 0.8);
    assert(std::fabs(phase60 - phase30) < 1e-9);

    // Bad frame times do not move or poison the phase; long stalls are capped.
    assert(clampFrameDelta(-1.0) == 0.0);
    assert(clampFrameDelta(nan) == 0.0);
    assert(clampFrameDelta(inf) == 0.0);
    assert(std::fabs(advanceWiperPhase(0.25, 1.0, 1.0)
                   - advanceWiperPhase(0.25, 0.1, 1.0)) < 1e-12);
    assert(std::isfinite(advanceWiperPhase(nan, inf, nan)));

    // Droplets stay in the visible NDC range and drift is bounded.
    for (int i = 0; i <= 100; ++i) {
        const double t = dropletTravel(i * 0.1, 0.07, 0.31);
        const double y = wrappedDropletY(0.7, t);
        assert(std::isfinite(t) && t >= 0.0 && t < 1.0);
        assert(std::isfinite(y) && y >= -1.05 && y <= 1.05);
    }
    assert(dropletTravel(nan, inf, nan) == 0.0);
    assert(safeHorizontalSpeed(-80.0) == 80.0);
    assert(safeHorizontalSpeed(999.0) == 400.0);
    assert(safeHorizontalSpeed(nan) == 0.0);
    assert(safeHorizontalDrift(1000.0) == 0.08);
    assert(safeHorizontalDrift(-1000.0) == -0.08);
    assert(safeHorizontalDrift(nan) == 0.0);
    return 0;
}
