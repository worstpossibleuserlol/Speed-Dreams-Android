/* SPDX-License-Identifier: GPL-2.0-or-later */
#ifndef SD_AUTO_HEADLIGHTS_H
#define SD_AUTO_HEADLIGHTS_H

#include <cmath>

namespace sdautoheadlights {

inline bool shouldEnableLowBeam(double trackWater)
{
    return std::isfinite(trackWater) && trackWater >= 0.15;
}

} // namespace sdautoheadlights

#endif // SD_AUTO_HEADLIGHTS_H
