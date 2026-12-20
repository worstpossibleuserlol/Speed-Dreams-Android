/***************************************************************************

    file                 : grtexture.cpp
    created              : Wed Jun 1 14:56:31 CET 2005
    copyright            : (C) 2005 by Bernhard Wymann

***************************************************************************/

/***************************************************************************
 *                                                                         *
 *   This program is free software; you can redistribute it and/or modify  *
 *   it under the terms of the GNU General Public License as published by  *
 *   the Free Software Foundation; either version 2 of the License, or     *
 *   (at your option) any later version.                                   *
 *                                                                         *
 ***************************************************************************/

/*
    This classes/methods are used to handle texture compression and
    textures which are shared among multiple objects. In the long term
    they should obsolete parts of grutil.cpp.
*/

#include <glfeatures.h> // GfglFeatures

#include "grtexture.h"
#include <algorithm>
#include <limits>
#include <new>
#include "texture_limits.h"

#include "grutil.h"

namespace ssggraph {

// Shared by the SGI, PNG and JPEG texture upload paths.
static void doAnisotropicFiltering();

int doMipMap(const char *tfname, int mipmap)
{
    char *buf = strdup(tfname);

    // find the filename extension.
    char *s = strrchr(buf, '.');
    if (s) {
        *s = 0;
    }

    // search for the texture parameters.
    s = strrchr(buf, '_');

    // 1) no mipmap for "*_n".
    if (s && s[1] == 'n') {
        mipmap = FALSE;
    }

    // 1) no mipmap for "*shadow*".
    if (mipmap) {
        // Check the shadow.
        s = strrchr((char *)tfname, '/');
        if (!s) {
            s = (char*)tfname;
        } else {
            s++;
        }
        if (strstr(s, "shadow")) {
            mipmap = FALSE;
        }
    }
    free(buf);
    return mipmap;
}

// cgrStateFactory class ========================================================
// TODO: really manage shared textures (see obsolete grutil.cpp parts).

cgrStateFactory* grStateFactory = new cgrStateFactory;

cgrSimpleState* cgrStateFactory::getSimpleState()
{
    return new cgrSimpleState();
}

cgrMultiTexState* cgrStateFactory::getMultiTexState(cgrMultiTexState::tfnTexScheme fnTexScheme)
{
    return new cgrMultiTexState(fnTexScheme);
}

// SGI loader==================================================================
/*
    The latter parts are derived from plib (plib.sf.net) and have this license:

    PLIB - A Suite of Portable Game Libraries
    Copyright (C) 1998,2002  Steve Baker

    This library is free software; you can redistribute it and/or
    modify it under the terms of the GNU Library General Public
    License as published by the Free Software Foundation; either
    version 2 of the License, or (at your option) any later version.

    This library is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
    Library General Public License for more details.

    You should have received a copy of the GNU Library General Public
    License along with this library; if not, write to the Free Software
    Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301 USA.

    For further information visit http://plib.sourceforge.net
*/

/*
    Modifications:
        Copyright (c) 2005 Bernhard Wymann
*/




// SGI texture loading function.
bool grLoadSGI(const char *fname, ssgTextureInfo* info)
{
    cgrSGIHeader *sgihdr = new cgrSGIHeader(fname, info);
    bool returnval = sgihdr->loadSGI_bool;
    delete sgihdr;
    return returnval;
}

// Register customized loader in plib.
void grRegisterCustomSGILoader(void)
{
    ssgAddTextureFormat(".rgb", grLoadSGI);
    ssgAddTextureFormat(".rgba", grLoadSGI);
    ssgAddTextureFormat(".int", grLoadSGI);
    ssgAddTextureFormat(".inta", grLoadSGI);
    ssgAddTextureFormat(".bw", grLoadSGI);
    ssgAddTextureFormat(".png", grLoadPngTexture);
    ssgAddTextureFormat(".jpg", grLoadJpegTexture);
}

cgrSGIHeader::cgrSGIHeader(const char *fname, ssgTextureInfo* info)
{
    cgrSGIHeader *sgihdr = this;

    start = NULL;
    leng = NULL;

    bool success = openFile(fname);

    int mipmap = doMipMap(fname, TRUE);

    if (!success) {
        loadSGI_bool = false;
        return;
    }

    if (!sdtexture::isSafeDecodedImage(sgihdr->xsize, sgihdr->ysize, sgihdr->zsize))
    {
        loadSGI_bool = false;
        ulSetError(UL_WARNING, "SSG: SGI image dimensions exceed the decoded texture budget.");
        return;
    }

    const size_t imageBytes = sdtexture::decodedImageBytes(
        sgihdr->xsize, sgihdr->ysize, sgihdr->zsize);
    GLubyte *image = (GLubyte*)malloc(imageBytes);
    if (!image)
    {
        loadSGI_bool = false;
        ulSetError(UL_WARNING, "SSG: Unable to allocate SGI image buffer.");
        return;
    }
    GLubyte *ptr = image;

    unsigned char *rbuf = new (std::nothrow) unsigned char[sgihdr->xsize];
    unsigned char *gbuf = (sgihdr->zsize > 1) ? new (std::nothrow) unsigned char[sgihdr->xsize] : NULL;
    unsigned char *bbuf = (sgihdr->zsize > 2) ? new (std::nothrow) unsigned char[sgihdr->xsize] : NULL;
    unsigned char *abuf = (sgihdr->zsize > 3) ? new (std::nothrow) unsigned char[sgihdr->xsize] : NULL;
    if (!rbuf || (sgihdr->zsize > 1 && !gbuf) ||
        (sgihdr->zsize > 2 && !bbuf) || (sgihdr->zsize > 3 && !abuf))
    {
        delete [] rbuf;
        delete [] gbuf;
        delete [] bbuf;
        delete [] abuf;
        free(image);
        loadSGI_bool = false;
        ulSetError(UL_WARNING, "SSG: Unable to allocate SGI row buffers.");
        return;
    }

    for (int y = 0 ; y < sgihdr->ysize ; y++) {
        int x ;

        switch (sgihdr->zsize) {
            case 1:
                sgihdr->getRow(rbuf, y, 0);
                for (x = 0; x < sgihdr->xsize; x++) {
                    *ptr++ = rbuf[x];
                }
                break;

            case 2:
                sgihdr->getRow (rbuf, y, 0);
                sgihdr->getRow (gbuf, y, 1);

                for (x = 0; x < sgihdr->xsize; x++) {
                    *ptr++ = rbuf[x];
                    *ptr++ = gbuf[x];
                }
                break;

            case 3:
                sgihdr->getRow(rbuf, y, 0);
                sgihdr->getRow(gbuf, y, 1);
                sgihdr->getRow(bbuf, y, 2);

                for (x = 0; x < sgihdr->xsize; x++) {
                    *ptr++ = rbuf[x];
                    *ptr++ = gbuf[x];
                    *ptr++ = bbuf[x];
                }
                break;

            case 4:
                sgihdr->getRow(rbuf, y, 0);
                sgihdr->getRow(gbuf, y, 1);
                sgihdr->getRow(bbuf, y, 2);
                sgihdr->getRow(abuf, y, 3);

                for (x = 0; x < sgihdr->xsize; x++ ) {
                    *ptr++ = rbuf[x];
                    *ptr++ = gbuf[x];
                    *ptr++ = bbuf[x];
                    *ptr++ = abuf[x];
                }
                break;
        }
    }

    fclose(image_fd);
    image_fd = NULL ;
    delete [] rbuf;
    delete [] gbuf;
    delete [] bbuf;
    delete [] abuf;

    if (info) {
        info->width = sgihdr->xsize;
        info->height = sgihdr->ysize;
        info->depth = sgihdr->zsize;
        info->alpha = (sgihdr->zsize == 2 || sgihdr->zsize == 4);
    }

    loadSGI_bool = grMakeMipMaps(image, sgihdr->xsize, sgihdr->ysize, sgihdr->zsize, mipmap);
    if (loadSGI_bool)
        doAnisotropicFiltering();
}

static void grFreeMipLevels(GLubyte *levels[20])
{
    for (int i = 0; i < 20; ++i)
    {
        free(levels[i]);
        levels[i] = NULL;
    }
}

bool grMakeMipMaps (GLubyte *image, int xsize, int ysize, int zsize, int mipmap)
{
    if (!sdtexture::isSafeDecodedImage(xsize, ysize, zsize) || !image)
    {
        if (image)
            free(image);
        ulSetError(UL_WARNING, "SSG: Invalid or over-budget decoded texture image.");
        return false;
    }

    if (!((xsize & (xsize - 1)) == 0) || !((ysize & (ysize - 1)) == 0))
    {
        ulSetError(UL_WARNING, "Map is not a power-of-two in size!");
        free(image);
        return false;
    }

    GLubyte *texels[20];
    for (int l = 0; l < 20; ++l)
        texels[l] = NULL;
    texels[0] = image;

    int lev = 0;
    for (lev = 0; ((xsize >> (lev + 1)) != 0 || (ysize >> (lev + 1)) != 0); ++lev)
    {
        const int l1 = lev;
        const int l2 = lev + 1;
        if (l2 >= 20)
        {
            grFreeMipLevels(texels);
            ulSetError(UL_WARNING, "SSG: Texture exceeds supported mip level count.");
            return false;
        }

        int w1 = std::max(1, xsize >> l1);
        int h1 = std::max(1, ysize >> l1);
        int w2 = std::max(1, xsize >> l2);
        int h2 = std::max(1, ysize >> l2);

        const size_t maxSize = std::numeric_limits<size_t>::max();
        if ((size_t)w2 > maxSize / (size_t)h2 ||
            (size_t)w2 * (size_t)h2 > maxSize / (size_t)zsize)
        {
            grFreeMipLevels(texels);
            ulSetError(UL_WARNING, "SSG: Mipmap allocation size overflow.");
            return false;
        }

        const size_t levelBytes = (size_t)w2 * (size_t)h2 * (size_t)zsize;
        texels[l2] = (GLubyte*)malloc(levelBytes);
        if (!texels[l2])
        {
            grFreeMipLevels(texels);
            ulSetError(UL_WARNING, "SSG: Unable to allocate mipmap level.");
            return false;
        }

        for (int x2 = 0; x2 < w2; ++x2)
        {
            for (int y2 = 0; y2 < h2; ++y2)
            {
                for (int c = 0; c < zsize; ++c)
                {
                    const int x1 = x2 + x2;
                    const int x1_1 = (x1 + 1) % w1;
                    const int y1 = y2 + y2;
                    const int y1_1 = (y1 + 1) % h1;
                    const int t1 = texels[l1][(y1 * w1 + x1) * zsize + c];
                    const int t2 = texels[l1][(y1_1 * w1 + x1) * zsize + c];
                    const int t3 = texels[l1][(y1 * w1 + x1_1) * zsize + c];
                    const int t4 = texels[l1][(y1_1 * w1 + x1_1) * zsize + c];

                    if (c == 3)
                    {
                        const int alpha = std::max(std::max(t1, t2), std::max(t3, t4));
                        texels[l2][(y2 * w2 + x2) * zsize + c] = (GLubyte)alpha;
                    }
                    else
                    {
                        texels[l2][(y2 * w2 + x2) * zsize + c] =
                            (GLubyte)((t1 + t2 + t3 + t4) / 4);
                    }
                }
            }
        }
    }

    if (lev + 1 < 20)
        texels[lev + 1] = NULL;

    GLint oldUnpackAlignment = 4;
    glGetIntegerv(GL_UNPACK_ALIGNMENT, &oldUnpackAlignment);
    glPixelStorei(GL_UNPACK_ALIGNMENT, 1);
    glHint(GL_TEXTURE_COMPRESSION_HINT_ARB, GL_NICEST);
    int map_level = 0;

    GLint textureTargetFormat;
    if (GfglFeatures::self().isSelected(GfglFeatures::TextureCompression))
    {
        switch (zsize)
        {
            case 1: textureTargetFormat = GL_COMPRESSED_LUMINANCE_ARB; break;
            case 2: textureTargetFormat = GL_COMPRESSED_LUMINANCE_ALPHA_ARB; break;
            case 3: textureTargetFormat = GL_COMPRESSED_RGB_ARB; break;
            default: textureTargetFormat = GL_COMPRESSED_RGBA_ARB; break;
        }
    }
    else
    {
        textureTargetFormat = zsize;
    }

    int textureLimit = GfglFeatures::self().getSelected(GfglFeatures::TextureMaxSize);
    if (textureLimit <= 0)
        textureLimit = 4096;

    GLint proxyWidth = 0;
    int proxyAttempts = 0;
    while (proxyWidth == 0)
    {
        if (xsize <= textureLimit && ysize <= textureLimit)
        {
            glTexImage2D(GL_PROXY_TEXTURE_2D, map_level, textureTargetFormat,
                         xsize, ysize, FALSE,
                         (zsize == 1) ? GL_LUMINANCE :
                         (zsize == 2) ? GL_LUMINANCE_ALPHA :
                         (zsize == 3) ? GL_RGB : GL_RGBA,
                         GL_UNSIGNED_BYTE, NULL);
            glGetTexLevelParameteriv(GL_PROXY_TEXTURE_2D, 0, GL_TEXTURE_WIDTH, &proxyWidth);
        }

        if (proxyWidth != 0)
            break;

        // A rejected 1x1 proxy (or exhausted fallback budget) must terminate
        // cleanly; never shift dimensions to zero or loop forever.
        if ((xsize <= 1 && ysize <= 1) || ++proxyAttempts >= 20)
        {
            grFreeMipLevels(texels);
            ulSetError(UL_WARNING, "SSG: GPU rejected texture at minimum supported size.");
            glPixelStorei(GL_UNPACK_ALIGNMENT, oldUnpackAlignment);
            return false;
        }

        free(texels[0]);
        for (int l = 0; l < 19; ++l)
            texels[l] = texels[l + 1];
        texels[19] = NULL;
        xsize = std::max(1, xsize >> 1);
        ysize = std::max(1, ysize >> 1);
    }

    for (int i = 0; i < 20 && texels[i] != NULL; ++i)
    {
        const int w = std::max(1, xsize >> i);
        const int h = std::max(1, ysize >> i);
        if (mipmap == TRUE || i == 0)
        {
            glTexImage2D(GL_TEXTURE_2D, map_level, textureTargetFormat,
                         w, h, FALSE,
                         (zsize == 1) ? GL_LUMINANCE :
                         (zsize == 2) ? GL_LUMINANCE_ALPHA :
                         (zsize == 3) ? GL_RGB : GL_RGBA,
                         GL_UNSIGNED_BYTE, (GLvoid*)texels[i]);
        }
        ++map_level;
        free(texels[i]);
        texels[i] = NULL;
    }

    glPixelStorei(GL_UNPACK_ALIGNMENT, oldUnpackAlignment);
    return true;
}

void doAnisotropicFiltering(){
    int aniS;
    float aniD;

    if(GfglFeatures::self().getSupported(GfglFeatures::AnisotropicFiltering)!=GfglFeatures::InvalidInt)
    {
        aniS = GfglFeatures::self().getSelected(GfglFeatures::AnisotropicFiltering);

        GLfloat fLargest;
        glGetFloatv(GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT, &fLargest);

        switch(aniS)
        {
            case 1:
                aniD = fLargest/2;
                break;
            case 2:
                aniD = fLargest;
                break;
            default:
                aniD = 1;
        }

        glTexParameterf(GL_TEXTURE_2D, GL_TEXTURE_MAX_ANISOTROPY_EXT, aniD);/**/
    }
}

bool grLoadPngTexture (const char *fname, ssgTextureInfo* info)
{
    GLubyte *tex;
    int w, h;
    int mipmap = 1;

    TRACE_GL("Load: loadPngTexture start");

    tex = (GLubyte*)GfTexReadImageFromPNG(fname, 2.0, &w, &h, 0, 0);
    if (!tex) {
        return false;
    }
    if (!sdtexture::isSafeDecodedImage(w, h, 4)) {
        free(tex);
        return false;
    }

    if (info) {
        info -> width  = w;
        info -> height = h;
        info -> depth  = 4;
        info -> alpha  = true;
    }

    TRACE_GL("Load: loadPngTexture stop");

    // TODO: Check if tex is freed => yes, it is in grMakeMipMaps through "free(texel[i])".
    //       Check/fix potential problems related to malloc/delete mixture
    //       (instead of malloc/free or new/delete). => done below

    mipmap = doMipMap(fname, mipmap);

// Don't know why this code, but it allocates with new something that is later freed
// with free in grMakeMipMaps ... so I comment it out.
// #ifdef _WIN32
// 	GLubyte* tex2 = new GLubyte[w*h*4];
// 	memcpy(tex2, tex, w*h*4);
// 	free(tex);
// 	tex = tex2;
// #endif // _WIN32

    bool res = grMakeMipMaps(tex, w, h, 4, mipmap) == TRUE ? true : false;
    if (res)
        doAnisotropicFiltering();

    return res;
}

bool grLoadJpegTexture (const char *fname, ssgTextureInfo* info)
{
    GLubyte *tex;
    int w, h;
    int mipmap = 1;

    TRACE_GL("Load: loadJpegTexture start");

    tex = (GLubyte*)GfTexReadImageFromJPEG(fname, 2.0, &w, &h, 0, 0);
    if (!tex) {
        return false;
    }
    if (!sdtexture::isSafeDecodedImage(w, h, 4)) {
        free(tex);
        return false;
    }

    if (info) {
        info -> width  = w;
        info -> height = h;
        info -> depth  = 4;
        info -> alpha  = true;
    }

    TRACE_GL("Load: loadJpegTexture stop");

    mipmap = doMipMap(fname, mipmap);


    bool res = grMakeMipMaps(tex, w, h, 4, mipmap) == TRUE ? true : false;
    if (res)
        doAnisotropicFiltering();

    return res;
}

} // namespace ssggraph
