/* SPDX-License-Identifier: GPL-2.0-or-later */
#ifndef SD_SHADOW_PROJECTION_H
#define SD_SHADOW_PROJECTION_H

#include <algorithm>
#include <cmath>

namespace sdshadow {

inline double finiteOr(double value, double fallback)
{
    return std::isfinite(value) ? value : fallback;
}

inline double projectedCoordinate(double position, double minimum, double maximum)
{
    position = finiteOr(position, 0.0);
    minimum = finiteOr(minimum, 0.0);
    maximum = finiteOr(maximum, minimum);

    const double extent = maximum - minimum;
    if (!std::isfinite(extent) || extent <= 1e-6)
        return 0.5;

    const double coordinate = (position - minimum) / extent;
    if (!std::isfinite(coordinate))
        return 0.5;
    return std::max(0.0, std::min(1.0, coordinate));
}

} // namespace sdshadow

#endif // SD_SHADOW_PROJECTION_H
