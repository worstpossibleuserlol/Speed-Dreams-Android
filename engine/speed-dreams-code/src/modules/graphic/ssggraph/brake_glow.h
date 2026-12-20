/* SPDX-License-Identifier: GPL-2.0-or-later */
#ifndef SD_BRAKE_GLOW_H
#define SD_BRAKE_GLOW_H

#include <algorithm>
#include <cmath>

namespace ssdbrakeglow {

inline double clampDemand(double value)
{
    if (!std::isfinite(value))
        return 0.0;
    return std::max(0.0, std::min(1.0, value));
}

inline int layerCount(double serviceBrake, double handbrake)
{
    const double demand = std::max(clampDemand(serviceBrake),
                                   clampDemand(handbrake));
    if (demand <= 0.0)
        return 0;
    return 1 + (int)(demand * 3.0);
}

} // namespace ssdbrakeglow

#endif // SD_BRAKE_GLOW_H
