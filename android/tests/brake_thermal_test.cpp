/* SPDX-License-Identifier: GPL-2.0-or-later */

#include <cassert>
#include <cmath>
#include "../../engine/speed-dreams-code/src/modules/simu/simuv5/brake_thermal.h"

int main()
{
    using namespace sdbrake;

    assert(updateTemperature(0.0, 0.0, 0.0, 0.0, 0.02) == 0.0);
    assert(updateTemperature(0.4, 900.0, 80.0, 20.0, 0.0) == 0.4);
    assert(updateTemperature(0.4, 900.0, 80.0, 20.0, -0.1) == 0.4);

    const double oneBrakePulse =
        updateTemperature(0.0, 1200.0, 100.0, 10.0, 0.1);
    assert(oneBrakePulse > 0.0 && oneBrakePulse < 1.0);

    double hot = 0.0;
    for (int i = 0; i < 180; ++i)
        hot = updateTemperature(hot, 1200.0, 100.0, 20.0, 0.1);
    assert(hot > 0.72 && hot <= 1.0);

    const double coolAtSpeed = updateTemperature(hot, 0.0, 0.0, 60.0, 1.0);
    const double coolAtStandstill = updateTemperature(hot, 0.0, 0.0, 0.0, 1.0);
    assert(coolAtSpeed < coolAtStandstill);
    assert(coolAtStandstill < hot);

    assert(fadeFactor(0.0) == 1.0);
    assert(fadeFactor(0.72) == 1.0);
    assert(fadeFactor(0.86) < 1.0);
    assert(fadeFactor(1.0) >= 0.75);
    assert(fadeFactor(1.0) < fadeFactor(0.86));

    assert(updateTemperature(1.0, 1000000.0, 1000.0, 0.0, 5.0) == 1.0);
    assert(updateTemperature(0.0, 0.0, 0.0, 0.0, 5.0) >= 0.0);
    return 0;
}
