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
	windshield_wiper_phase(0.0)
{
	for(int i = 0; i < MAX_RAIN_SLICE ; i++)
		rainpos[i] = (float)ssgaRandom();
}


cGrRain::~cGrRain(void)
{
}


void cGrRain::initialize(int rain, float precipitationDensity)
{
	GfLogInfo("Precipitation : Density = %d %%, initial rain strength = %d\n",
			  (int)precipitationDensity, rain);
	precipitation_density = precipitationDensity;
}


void
cGrRain::drawCone(float baseRadius, float height, int slices, bool down, double rain_norm, double speed)
{
	sgVec3 light;
	sgAddVec3( light, fog_color, min_light );
	float da = SG_PI * 2.0f / (float) slices;
	// low number = faster
	float speedf = (float)(streak_period_max - speed * streak_period_change_per_kms);
	if( speedf < streak_period_min )
		speedf = streak_period_min;
	float lenf = (float)(streak_length_min + speed * streak_length_change_per_kms);
	if( lenf > streak_length_max )
		lenf = streak_length_max;
    float t = fmod((float) elapsed_time, speedf) / speedf;
	//\tab t = 0.1f;
	if( !down )
		t = 1.0f - t;
	float angle = 0.0f;
	glColor4f(1.0f, 0.6f, 0.6f, 0.9f); // XXX unneeded? overriden below
	glBegin(GL_LINES);
	if (slices >  MAX_RAIN_SLICE)
		slices = MAX_RAIN_SLICE; // should never happen
	for( int i = 0 ; i < slices ; i++ )
	{
		float x = cos(angle) * (baseRadius + rand() % 10);
		float y = sin(angle) * (baseRadius + rand() % 10);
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

	glBindTexture(GL_TEXTURE_2D, 0);

	glDisable(GL_DEPTH_TEST);
	glShadeModel(GL_SMOOTH);
	glEnable(GL_BLEND);
	glBlendFunc( GL_ONE, GL_ONE_MINUS_SRC_ALPHA );
	glDisable( GL_FOG );
	glDisable(GL_LIGHTING);

	int slice_count =
		(int)((streak_count_min + rain_norm * (streak_count_max - streak_count_min))
			  * (precipitation_density / 100.0)
			  * rain);

	double raindrop_speed_kts = (5.0 + rain_norm * 15.0) * SG_MPH_TO_MPS * SG_MPS_TO_KT;

	float angle = (float)(atan(hspeed / raindrop_speed_kts) * SG_RADIANS_TO_DEGREES);
	glPushMatrix();

	// the cone rotate with hspeed
	angle = (float)(-pitch - angle);
	glRotatef((float)roll, 0.0, 0.0, 1.0);
	glRotatef((float)heading, 0.0, 1.0, 0.0);
	glRotatef(angle, 1.0, 0.0, 0.0);

	// up cone
	if (angle == 0.0)
		cone_height = 40.0;
	drawCone(cone_base_radius, cone_height, slice_count, true, rain_norm, hspeed);

	// down cone (usually not visible)
	//if(angle > 0.0 || heading != 0.0)
	if(angle > 0.0)
		drawCone(cone_base_radius, -cone_height, slice_count, false, rain_norm, hspeed);

	glPopMatrix();

	glEnable(GL_LIGHTING);
	glBlendFunc ( GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA ) ;
	glEnable( GL_FOG );
	glEnable(GL_DEPTH_TEST);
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
    if (rain <= 0)
        return;

    const float intensity = (float)std::max(0.0, std::min(1.0,
        (double)rain * std::max(0.0, std::min(1.0, rain_norm)) / 3.0));
    if (intensity <= 0.0f)
        return;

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
    glOrthof(-1.0f, 1.0f, -1.0f, 1.0f, -1.0f, 1.0f);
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

    // Small glass beads; a slight speed-dependent horizontal drift makes the
    // pattern feel attached to a moving windshield without expensive particles.
    const float drift = (float)std::max(-0.08, std::min(0.08, hspeed * 0.0008));
    glPointSize(2.0f + intensity * 1.5f);
    glColor4f(0.72f, 0.84f, 0.94f, 0.12f + intensity * 0.24f);
    glBegin(GL_POINTS);
    for (unsigned int i = 0; i < sizeof(droplets) / sizeof(droplets[0]); ++i)
    {
        const float x = std::max(-0.98f, std::min(0.98f, droplets[i][0] - drift));
        glVertex2f(x, droplets[i][1]);
    }
    glEnd();

    // Rain automatically starts the wiper. Its sweep rate follows rain
    // intensity; the reciprocal sweep gives a natural return stroke.
    windshield_wiper_phase += 0.006 + intensity * 0.018;
    if (windshield_wiper_phase >= 1.0)
        windshield_wiper_phase -= 1.0;
    const double sweep = windshield_wiper_phase < 0.5
        ? windshield_wiper_phase * 2.0
        : (1.0 - windshield_wiper_phase) * 2.0;
    const double angle = -0.92 + sweep * 1.84;
    const float pivotX = -0.08f;
    const float pivotY = -0.84f;
    const float tipX = pivotX + (float)(cos(angle) * 0.78);
    const float tipY = pivotY + (float)(sin(angle) * 0.56);

    glLineWidth(3.0f);
    glColor4f(0.025f, 0.035f, 0.045f, 0.72f);
    glBegin(GL_LINES);
    glVertex2f(pivotX, pivotY);
    glVertex2f(tipX, tipY);
    glEnd();
    glLineWidth(1.0f);
    glColor4f(0.60f, 0.70f, 0.76f, 0.42f);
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
