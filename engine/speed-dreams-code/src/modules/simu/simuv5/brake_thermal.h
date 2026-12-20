/* SPDX-License-Identifier: GPL-2.0-or-later */
#ifndef SD_BRAKE_THERMAL_H
#define SD_BRAKE_THERMAL_H

#include <algorithm>
#include <cmath>

namespace sdbrake {

inline double clampUnit(double value)
{
    return std::max(0.0, std::min(1.0, value));
}

/*
 * Normalized brake-disc temperature model.
 *
 * Heat comes from mechanical braking power (torque * angular velocity).
 * Cooling follows a bounded first-order convection model with vehicle speed.
 * The normalized result is retained for existing telemetry and rotor tinting.
 */
inline double updateTemperature(
    double current,
    double brakeTorqueNm,
    double wheelAngularVelocity,
    double vehicleSpeedMps,
    double deltaTime,
    double effectiveHeatCapacityJ = 1100000.0)
{
    current = clampUnit(current);
    if (!std::isfinite(deltaTime) || deltaTime <= 0.0)
        return current;

    const double dt = std::min(deltaTime, 0.25);
    const double capacity = std::max(effectiveHeatCapacityJ, 1000.0);
    const double brakingPower = std::fabs(brakeTorqueNm * wheelAngularVelocity);
    const double heatGain = brakingPower * dt / capacity;

    const double speed = std::max(0.0, std::fabs(vehicleSpeedMps));
    const double coolingRate = 0.025 + speed * 0.0012;
    const double cooled = current * std::exp(-coolingRate * dt);

    return clampUnit(cooled + heatGain);
}

/* Progressive fade begins only in the high-temperature range. */
inline double fadeFactor(double normalizedTemperature)
{
    const double hot = clampUnit((clampUnit(normalizedTemperature) - 0.72) / 0.28);
    return 1.0 - 0.25 * hot;
}

} // namespace sdbrake

#endif // SD_BRAKE_THERMAL_H
