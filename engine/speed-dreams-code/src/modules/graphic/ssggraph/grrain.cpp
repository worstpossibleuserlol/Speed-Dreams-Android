/***************************************************************************

    file                 : grrain.cpp
    created              : March 2009
    copyright            : (C) 2009 Xavier Bertaux

***************************************************************************/

/***************************************************************************
 *                                                                         *
 *   This program is free software; you can redistribute it and/or modify  *
 *   it under the terms of the GNU General Public License as published by  *
 *   the Free Software Foundation; either version 2 of the License, or     *
 *   (at your option) any later version.                                   *
 *                                                                         *
 ***************************************************************************/

// Based on precipitation rendering code by Simgear Team - www.simgear.org

#include <glfeatures.h>

#include <plib/ssg.h>
#include <plib/ssgAux.h>
#include <plib/ssgaSky.h>

#include <graphic.h>

#include "grmain.h"
#include "grrain.h"

#include <vector>
#include <algorithm>
#include <cmath>
#include <tgf.h>

#include "windshield_effects.h"

namespace ssggraph {

#define MAX_RAIN_SLICE	1000
static float rainpos[MAX_RAIN_SLICE];
#define MAX_LT_TREE_SEG	400

#define DFL_CONE_BASE_RADIUS 10.0
#define DFL_CONE_HEIGHT 35.0
#define DFL_STREAK_BRIGHT_NEARMOST_LAYER 0.9
#define DFL_STREAK_BRIGHT_FARMOST_LAYER 0.4
#define DFL_STREAK_PERIOD_MAX 2.5
#define DFL_STREAK_PERIOD_CHANGE_KMS 0.005
#define DFL_STREAK_PERIOD_MIN 1.0
#define DFL_STREAK_LENGTH_MIN 0.03
#define DFL_STREAK_LENGTH_CHANGE_KMS 0.0005
#define DFL_STREAK_LENGTH_MAX 0.1
#define DFL_STREAK_COUNT_MIN 40
#define DFL_STREAK_COUNT_MAX 190
#define SG_MPH_TO_MPS       0.44704
#define SG_MPS_TO_KT        1.9438444924406046432

#define DFL_MIN_LIGHT 0.35

sgVec3 cGrRain::min_light = {(float)DFL_MIN_LIGHT, (float)DFL_MIN_LIGHT, (float)DFL_MIN_LIGHT};

float cGrRain::streak_period_max = DFL_STREAK_PERIOD_MAX;
float cGrRain::streak_period_change_per_kms = (float)DFL_STREAK_PERIOD_CHANGE_KMS;
float cGrRain::streak_period_min = DFL_STREAK_PERIOD_MIN;
float cGrRain::streak_length_min = (float)DFL_STREAK_LENGTH_MIN;
float cGrRain::streak_length_change_per_kms = (float)DFL_STREAK_LENGTH_CHANGE_KMS;
float cGrRain::streak_bright_nearmost_layer = (float)DFL_STREAK_BRIGHT_NEARMOST_LAYER;
float cGrRain::streak_bright_farmost_layer = (float)DFL_STREAK_BRIGHT_FARMOST_LAYER;
float cGrRain::streak_length_max = (float)DFL_STREAK_LENGTH_MAX;
float cGrRain::cone_base_radius = DFL_CONE_BASE_RADIUS;
float cGrRain::cone_height = DFL_CONE_HEIGHT;
int cGrRain::streak_count_max = DFL_STREAK_COUNT_MAX;
int cGrRain::streak_count_min = DFL_STREAK_COUNT_MIN;

cGrRain grRain;

cGrRain::cGrRain() :
	precipitation_enable_state(true),
	precipitation_density(100.0),
	elapsed_time(5.0),
	dt(1.0),
	min_time_before_lt(0.0),
	fov_width(55.0),
	fov_height(55.0),
	windshield_wiper_phase(0.0),
	windshield_effect_last_time(0.0)
{
	for(int i = 0; i < MAX_RAIN_SLICE; i++)
		rainpos[i] = (float)ssgaRandom();

	for(int i = 0; i < 24; i++)
		windshield_droplet_wetness[i] = 0.0;
}


cGrRain::~cGrRain(void)
{
}


void cGrRain::initialize(int rain, float precipitationDensity)
{
	GfLogInfo("Precipitation : Density = %d %%, initial rain strength = %d\n",
			  (int)precipitationDensity, rain);
	precipitation_density = (float)(sdwindshield::clampUnit(precipitationDensity / 100.0) * 100.0);
}


void
cGrRain::drawCone(float baseRadius, float height, int slices, bool down, double rain_norm, double speed)
{
	if (slices <= 0)
		return;
	if (slices > MAX_RAIN_SLICE)
		slices = MAX_RAIN_SLICE;

	sgVec3 light;
	sgAddVec3(light, fog_color, min_light);
	const double safeSpeed = sdwindshield::safeHorizontalSpeed(speed);
	const float da = SG_PI * 2.0f / (float)slices;

	// Keep the modulo period positive and finite before evaluating the streak
	// phase. Invalid elapsed time falls back to a stable starting phase.
	const double requestedPeriod = streak_period_max
		- safeSpeed * sdwindshield::finiteOr(streak_period_change_per_kms, 0.0);
	const float speedf = (float)sdwindshield::safeStreakPeriod(
		requestedPeriod, streak_period_min);
	const double requestedLength = streak_length_min
		+ safeSpeed * sdwindshield::finiteOr(streak_length_change_per_kms, 0.0);
	const float lenf = (float)sdwindshield::safeStreakLength(
		requestedLength, streak_length_min, streak_length_max);
    float t = (float)sdwindshield::safeStreakPhase(elapsed_time, speedf);
	//\tab t = 0.1f;
	if( !down )
		t = 1.0f - t;
	float angle = 0.0f;
	glColor4f(1.0f, 0.6f, 0.6f, 0.9f); // XXX unneeded? overriden below
	glBegin(GL_LINES);
	for( int i = 0 ; i < slices ; i++ )
	{
		const float radialOffset = 10.0f * rainpos[(i * 37) % MAX_RAIN_SLICE];
		float x = cos(angle) * (baseRadius + radialOffset);
		float y = sin(angle) * (baseRadius + radialOffset);
		angle += da;
		sgVec3 dir = {x, -height, y};

		// rain drops at 2 different speeds to simulate depth\par
		float t1 = (i & 1 ? t : t + t) + rainpos[i];
		if(t1 > 1.0f)
			t1 -= 1.0f;
		if(t1 > 1.0f)
			t1 -= 1.0f;

		// distant raindrops are more transparent
		float c = t1 * (i & 1 ? streak_bright_farmost_layer : streak_bright_nearmost_layer);
		glColor4f(c * light[0], c * light[1], (c * light[2])+ 0.05f, c);
		sgVec3 p1, p2;
		sgScaleVec3(p1, dir, t1);
		// distant raindrops are shorter\par
		float t2 = t1 + (i & 1 ? lenf : lenf+lenf);
		sgScaleVec3(p2, dir, t2);

		glVertex3f(p1[0], p1[1] + height, p1[2]);
		glVertex3f(p2[0], p2[1] + height, p2[2]);
	}
	glEnd();
}

void
cGrRain::drawRain(double pitch, double roll, double heading, double hspeed, double rain_norm, int rain)
{

#if 0
	static int debug_period = 0;
	if (debug_period++ == 50)
	{
		debug_period = 0;
		GfLogDebug("drawRain(p=%f, r=%f, h=%f, s=%s, n=%f, rain=%d)\n",
				   pitch, roll, heading, hspeed, rain_norm, rain);
	}
#endif

	const double safeRainNorm = sdwindshield::clampUnit(rain_norm);
	const double safeDensity = sdwindshield::clampUnit(precipitation_density / 100.0);
	const int safeRain = std::max(0, std::min(3, rain));
	const double requestedSlices =
		(streak_count_min + safeRainNorm * (streak_count_max - streak_count_min))
		* safeDensity * safeRain;
	const int slice_count = static_cast<int>(
		std::max(0.0, std::min((double)MAX_RAIN_SLICE, requestedSlices)));
	if (slice_count <= 0)
		return; // drawCone divides by slice_count; zero-density rain is a no-op.

	const double safeSpeed = sdwindshield::safeHorizontalSpeed(hspeed);
	const double raindrop_speed_kts =
		(5.0 + safeRainNorm * 15.0) * SG_MPH_TO_MPS * SG_MPS_TO_KT;

	// Keep the precipitation pass from leaking fixed-function state into the
	// track, car, cockpit or menu passes that follow it.
	const GLboolean depthEnabled = glIsEnabled(GL_DEPTH_TEST);
	const GLboolean lightingEnabled = glIsEnabled(GL_LIGHTING);
	const GLboolean blendEnabled = glIsEnabled(GL_BLEND);
	const GLboolean fogEnabled = glIsEnabled(GL_FOG);
	GLint oldMatrixMode = GL_MODELVIEW;
	GLint oldShadeModel = GL_SMOOTH;
	GLint oldBlendSrc = GL_SRC_ALPHA;
	GLint oldBlendDst = GL_ONE_MINUS_SRC_ALPHA;
	GLint oldTextureBinding = 0;
	GLfloat oldColor[4] = {1.0f, 1.0f, 1.0f, 1.0f};
	glGetIntegerv(GL_MATRIX_MODE, &oldMatrixMode);
	glGetIntegerv(GL_SHADE_MODEL, &oldShadeModel);
	glGetIntegerv(GL_BLEND_SRC, &oldBlendSrc);
	glGetIntegerv(GL_BLEND_DST, &oldBlendDst);
	glGetIntegerv(GL_TEXTURE_BINDING_2D, &oldTextureBinding);
	glGetFloatv(GL_CURRENT_COLOR, oldColor);

	glBindTexture(GL_TEXTURE_2D, 0);
	glDisable(GL_DEPTH_TEST);
	glShadeModel(GL_SMOOTH);
	glEnable(GL_BLEND);
	glBlendFunc(GL_ONE, GL_ONE_MINUS_SRC_ALPHA);
	glDisable(GL_FOG);
	glDisable(GL_LIGHTING);

	float angle = (float)(atan(safeSpeed / raindrop_speed_kts) * SG_RADIANS_TO_DEGREES);
	glMatrixMode(GL_MODELVIEW);
	glPushMatrix();

	// The precipitation cone leans with the viewer's horizontal velocity.
	angle = (float)(-sdwindshield::finiteOr(pitch, 0.0) - angle);
	glRotatef((float)sdwindshield::finiteOr(roll, 0.0), 0.0, 0.0, 1.0);
	glRotatef((float)sdwindshield::finiteOr(heading, 0.0), 0.0, 1.0, 0.0);
	glRotatef(angle, 1.0, 0.0, 0.0);

	if (angle == 0.0f)
		cone_height = 40.0;
	drawCone(cone_base_radius, cone_height, slice_count, true, safeRainNorm, safeSpeed);

	if (angle > 0.0f)
		drawCone(cone_base_radius, -cone_height, slice_count, false, safeRainNorm, safeSpeed);

	glPopMatrix();
	glMatrixMode(oldMatrixMode);
	glBindTexture(GL_TEXTURE_2D, (GLuint)oldTextureBinding);
	glBlendFunc((GLenum)oldBlendSrc, (GLenum)oldBlendDst);
	glColor4fv(oldColor);
	glShadeModel((GLenum)oldShadeModel);
	if (depthEnabled) glEnable(GL_DEPTH_TEST); else glDisable(GL_DEPTH_TEST);
	if (lightingEnabled) glEnable(GL_LIGHTING); else glDisable(GL_LIGHTING);
	if (blendEnabled) glEnable(GL_BLEND); else glDisable(GL_BLEND);
	if (fogEnabled) glEnable(GL_FOG); else glDisable(GL_FOG);
}


void cGrRain::drawPrecipitation(int rain, double rain_norm, double pitch, double roll, double heading, double hspeed)
{
	if (rain > 0)
		drawRain(pitch, roll, heading, hspeed, rain_norm, rain);
}


// Draw restrained screen-space water beads and an automatic cockpit wiper.
// This is deliberately limited to the first-person camera path: chase and
// mirror cameras must not receive a fake windshield overlay.
void cGrRain::drawWindshieldEffects(int rain, double rain_norm, double hspeed)
{
    const double clockNow = GfTimeClock();
    double frameDelta = 0.0;
    if (std::isfinite(clockNow) && clockNow >= 0.0)
    {
        frameDelta = windshield_effect_last_time > 0.0
            ? sdwindshield::clampFrameDelta(clockNow - windshield_effect_last_time)
            : 1.0 / 60.0;
        windshield_effect_last_time = clockNow;
    }
    const double safeNow = sdwindshield::finiteOr(clockNow, 0.0);
    const float intensity = (float)sdwindshield::clampUnit(
        (double)std::max(0, std::min(3, rain)) *
        sdwindshield::clampUnit(rain_norm) / 3.0);

    static const GLfloat droplets[][2] = {
        {-0.82f, 0.66f}, {-0.61f, 0.34f}, {-0.39f, 0.77f},
        {-0.18f, 0.49f}, { 0.06f, 0.72f}, { 0.27f, 0.40f},
        { 0.49f, 0.79f}, { 0.72f, 0.52f}, { 0.88f, 0.21f},
        {-0.91f, 0.02f}, {-0.68f,-0.14f}, {-0.43f, 0.12f},
        {-0.21f,-0.02f}, { 0.11f, 0.16f}, { 0.35f,-0.12f},
        { 0.58f, 0.06f}, { 0.81f,-0.22f}, {-0.03f, 0.91f},
        { 0.43f, 0.93f}, {-0.77f, 0.91f}, { 0.94f, 0.66f},
        {-0.54f,-0.34f}, { 0.18f,-0.31f}, { 0.68f,-0.39f}
    };
    static const double dropletSpeeds[] = {
        0.05, 0.08, 0.04, 0.07, 0.06, 0.10, 0.045, 0.075,
        0.055, 0.09, 0.04, 0.065, 0.085, 0.05, 0.095, 0.06,
        0.07, 0.035, 0.055, 0.045, 0.08, 0.065, 0.09, 0.05
    };
    static const double dropletPhases[] = {
        0.02, 0.41, 0.18, 0.72, 0.55, 0.30, 0.87, 0.12,
        0.64, 0.22, 0.48, 0.91, 0.34, 0.77, 0.06, 0.59,
        0.26, 0.82, 0.15, 0.68, 0.39, 0.95, 0.51, 0.09
    };

    const float drift = (float)sdwindshield::safeHorizontalDrift(hspeed);
    const double animationTime = std::max(0.0, safeNow);
    const float pivotX = -0.08f;
    const float pivotY = -0.84f;
    const double activity = intensity > 0.0f ? intensity : 0.15;
    windshield_wiper_phase = sdwindshield::advanceWiperPhase(
        windshield_wiper_phase, frameDelta, activity);
    const double sweep = 0.5 - 0.5 * cos(windshield_wiper_phase * 2.0 * SG_PI);
    const double angle = -0.92 + sweep * 1.84;
    const float tipX = pivotX + (float)(cos(angle) * 0.78);
    const float tipY = pivotY + (float)(sin(angle) * 0.56);

    float dropletX[24];
    float dropletY[24];
    double dropletWetness[24];
    bool hasWater = false;
    double maxWetness = 0.0;
    for (unsigned int i = 0; i < sizeof(droplets) / sizeof(droplets[0]); ++i)
    {
        const double travel = sdwindshield::dropletTravel(
            animationTime, dropletSpeeds[i], dropletPhases[i]);
        const float y = (float)sdwindshield::wrappedDropletY(
            droplets[i][1], travel);
        const float sway = (float)(sin(animationTime * 0.45 + i * 1.7) * 0.006);
        const float x = std::max(-0.98f, std::min(0.98f,
            droplets[i][0] - drift + sway));
        const double bladeCoverage = sdwindshield::wiperBladeCoverage(
            x, y, pivotX, pivotY, tipX, tipY, 0.045);
        const double wetness = sdwindshield::updateDropletWetness(
            windshield_droplet_wetness[i], intensity, frameDelta, bladeCoverage);
        windshield_droplet_wetness[i] = wetness;
        dropletX[i] = x;
        dropletY[i] = y;
        dropletWetness[i] = wetness;
        if (wetness > 0.005)
        {
            hasWater = true;
            maxWetness = std::max(maxWetness, wetness);
        }
    }

    // Once rain stops, existing beads remain on the glass. The wiper keeps
    // cycling while water remains and progressively clears each bead.
    if (!hasWater)
        return;

    // Preserve the legacy renderer state because this overlay runs inside the
    // normal scene pass and must not affect the next camera or UI draw.
    const GLboolean depthEnabled = glIsEnabled(GL_DEPTH_TEST);
    const GLboolean textureEnabled = glIsEnabled(GL_TEXTURE_2D);
    const GLboolean lightingEnabled = glIsEnabled(GL_LIGHTING);
    const GLboolean blendEnabled = glIsEnabled(GL_BLEND);
    const GLboolean fogEnabled = glIsEnabled(GL_FOG);
    GLboolean oldDepthMask = GL_TRUE;
    GLint oldMatrixMode = GL_MODELVIEW;
    GLint oldBlendSrc = GL_SRC_ALPHA;
    GLint oldBlendDst = GL_ONE_MINUS_SRC_ALPHA;
    GLfloat oldColor[4] = {1.0f, 1.0f, 1.0f, 1.0f};
    GLfloat oldLineWidth = 1.0f;
    GLfloat oldPointSize = 1.0f;
    glGetBooleanv(GL_DEPTH_WRITEMASK, &oldDepthMask);
    glGetIntegerv(GL_MATRIX_MODE, &oldMatrixMode);
    glGetIntegerv(GL_BLEND_SRC, &oldBlendSrc);
    glGetIntegerv(GL_BLEND_DST, &oldBlendDst);
    glGetFloatv(GL_CURRENT_COLOR, oldColor);
    glGetFloatv(GL_LINE_WIDTH, &oldLineWidth);
    glGetFloatv(GL_POINT_SIZE, &oldPointSize);

    glMatrixMode(GL_PROJECTION);
    glPushMatrix();
    glLoadIdentity();
    glOrtho(-1.0f, 1.0f, -1.0f, 1.0f, -1.0f, 1.0f);
    glMatrixMode(GL_MODELVIEW);
    glPushMatrix();
    glLoadIdentity();

    glDisable(GL_DEPTH_TEST);
    glDisable(GL_TEXTURE_2D);
    glDisable(GL_LIGHTING);
    glDisable(GL_FOG);
    glEnable(GL_BLEND);
    glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
    glDepthMask(GL_FALSE);

    // Render water beads with per-droplet wetness. The wiper clears the
    // droplets it crosses instead of drawing a blade over unchanged water.
    const float tailLength = 0.006f + (float)maxWetness * 0.025f;
    glLineWidth(1.0f);
    glBegin(GL_LINES);
    for (unsigned int i = 0; i < sizeof(droplets) / sizeof(droplets[0]); ++i)
    {
        if (dropletWetness[i] <= 0.005)
            continue;
        const float alpha = (float)((0.06 + maxWetness * 0.13) * dropletWetness[i]);
        glColor4f(0.68f, 0.82f, 0.94f, alpha);
        glVertex2f(dropletX[i], dropletY[i] + tailLength * 0.6f);
        glVertex2f(dropletX[i] + drift * 0.12f, dropletY[i] - tailLength);
    }
    glEnd();

    glPointSize(2.0f + (float)maxWetness * 1.5f);
    glBegin(GL_POINTS);
    for (unsigned int i = 0; i < sizeof(droplets) / sizeof(droplets[0]); ++i)
    {
        if (dropletWetness[i] <= 0.005)
            continue;
        const float alpha = (float)((0.12 + maxWetness * 0.24) * dropletWetness[i]);
        glColor4f(0.82f, 0.91f, 0.98f, alpha);
        glVertex2f(dropletX[i], dropletY[i]);
    }
    glEnd();

    // The blade remains visible while the glass is wet, including briefly
    // after precipitation ends, so the final beads are visibly swept away.
    glLineWidth(3.0f);
    glColor4f(0.025f, 0.035f, 0.045f, (float)(0.35 + maxWetness * 0.37));
    glBegin(GL_LINES);
    glVertex2f(pivotX, pivotY);
    glVertex2f(tipX, tipY);
    glEnd();
    glLineWidth(1.0f);
    glColor4f(0.60f, 0.70f, 0.76f, (float)(0.20 + maxWetness * 0.22));
    glBegin(GL_LINES);
    glVertex2f(pivotX, pivotY + 0.012f);
    glVertex2f(tipX, tipY + 0.012f);
    glEnd();

    glMatrixMode(GL_MODELVIEW);
    glPopMatrix();
    glMatrixMode(GL_PROJECTION);
    glPopMatrix();
    glMatrixMode(oldMatrixMode);

    glDepthMask(oldDepthMask);
    glBlendFunc(oldBlendSrc, oldBlendDst);
    glColor4fv(oldColor);
    glLineWidth(oldLineWidth);
    glPointSize(oldPointSize);
    if (depthEnabled) glEnable(GL_DEPTH_TEST); else glDisable(GL_DEPTH_TEST);
    if (textureEnabled) glEnable(GL_TEXTURE_2D); else glDisable(GL_TEXTURE_2D);
    if (lightingEnabled) glEnable(GL_LIGHTING); else glDisable(GL_LIGHTING);
    if (blendEnabled) glEnable(GL_BLEND); else glDisable(GL_BLEND);
    if (fogEnabled) glEnable(GL_FOG); else glDisable(GL_FOG);
}


} // namespace ssggraph
