/* SPDX-License-Identifier: GPL-2.0-or-later */
#ifndef SD_TIRE_MARK_H
#define SD_TIRE_MARK_H

#include <algorithm>
#include <cmath>

namespace sdtire_mark {

inline double clampUnit(double value)
{
    if (!std::isfinite(value))
        return 0.0;
    return std::max(0.0, std::min(1.0, value));
}

inline double colorMultiplier(double waterFilm)
{
    return 1.0 - 0.32 * clampUnit(waterFilm);
}

inline double skidOpacity(double dryOpacity, double waterFilm)
{
    return clampUnit(clampUnit(dryOpacity) *
                     (1.0 + 0.15 * clampUnit(waterFilm)));
}

} // namespace sdtire_mark

#endif // SD_TIRE_MARK_H
