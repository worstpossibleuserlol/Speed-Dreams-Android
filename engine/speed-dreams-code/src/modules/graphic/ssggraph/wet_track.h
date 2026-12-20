/* SPDX-License-Identifier: GPL-2.0-or-later */
#ifndef SD_WET_TRACK_H
#define SD_WET_TRACK_H

#include <algorithm>
#include <cmath>

namespace sdwettrack {

inline double clampUnit(double value)
{
    if (!std::isfinite(value))
        return 0.0;
    return std::max(0.0, std::min(1.0, value));
}

// Track water is a discrete 0..3 weather level. Normalize it so graphics
// and physics use one bounded scale without treating setup sentinel values
// as live rainfall.
inline double waterFraction(int waterLevel)
{
    const int safeLevel = std::max(0, std::min(3, waterLevel));
    return (double)safeLevel / 3.0;
}

inline double diffuseMultiplier(double waterFractionValue, double normalZ)
{
    const double wetness = clampUnit(waterFractionValue);
    const double upwardFacing = clampUnit(normalZ);
    return 1.0 - 0.16 * wetness * upwardFacing;
}

} // namespace sdwettrack

#endif // SD_WET_TRACK_H
