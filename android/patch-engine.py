#!/usr/bin/env python3
"""Apply the Android/GL4ES portability edits to the one pinned engine revision."""

from __future__ import annotations

import argparse
import subprocess
from pathlib import Path


EXPECTED_REVISION = "9a702d031fb09f946865fdcf077e9c2c4886647e"


def replace_exact(path: Path, text: str, old: str, new: str, expected: int = 1) -> str:
    # Check the full replacement first: some replacements intentionally retain
    # the original block inside the new block (for example the desktop #else
    # branch). Checking old first would apply the edit again on every run.
    if text.count(new) >= expected:
        return text
    if old not in text:
        raise RuntimeError(f"Expected source block not found in {path}")
    count = text.count(old)
    if count != expected:
        raise RuntimeError(
            f"Expected {expected} matching block(s) in {path}, found {count}; refusing partial patch"
        )
    return text.replace(old, new)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("engine_dir", type=Path)
    args = parser.parse_args()
    engine = args.engine_dir.resolve()

    if not (engine / ".git").exists() and not (engine / ".git").is_file():
        raise SystemExit(f"Not a Git checkout: {engine}")
    revision = subprocess.check_output(
        ["git", "-C", str(engine), "rev-parse", "HEAD"], text=True
    ).strip()
    if revision != EXPECTED_REVISION:
        raise SystemExit(
            f"Wrong engine revision: {revision}\nExpected: {EXPECTED_REVISION}. "
            "No files were changed."
        )

    staged: dict[Path, str] = {}

    # Skip X11 discovery on Android, but retain the Unix libdl check.
    path = engine / "cmake/checks.cmake"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        "\t\t# X11.\n\t\tCHECK_X11_LIBRARIES()\n",
        "\t\t# Android uses SDL's native surface; it has no X11 dependency.\n"
        "\t\tIF(NOT ANDROID)\n"
        "\t\t\tCHECK_X11_LIBRARIES()\n"
        "\t\tENDIF()\n",
    )
    staged[path] = text

    # Do not enable XRandR or desktop GL extension prototypes for Android.
    path = engine / "cmake/options.cmake"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        '    IF(UNIX)\n      SET(OPTION_XRANDR true CACHE BOOL "XrandR")\n'
        '      SET(OPTION_GLEXTPROTOTYPES true CACHE BOOL "Enable prototypes in glext.h")\n',
        '    IF(UNIX AND NOT ANDROID)\n      SET(OPTION_XRANDR true CACHE BOOL "XrandR")\n'
        '      SET(OPTION_GLEXTPROTOTYPES true CACHE BOOL "Enable prototypes in glext.h")\n',
    )
    text = replace_exact(
        path,
        text,
        "    ENDIF(UNIX)\n",
        "    ENDIF(UNIX AND NOT ANDROID)\n",
        expected=1,
    )
    staged[path] = text

    # Use the GL4ES finder and avoid X11 linkage in tgfclient.
    path = engine / "src/libs/tgfclient/CMakeLists.txt"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        "IF(UNIX AND NOT HAIKU)\n    ADD_X11_LIBRARY(tgfclient)\n"
        "    IF(OPTION_XRANDR)\n        ADD_XRANDR_LIBRARY(tgfclient)\n"
        "    ENDIF(OPTION_XRANDR)\nENDIF(UNIX AND NOT HAIKU)",
        "IF(UNIX AND NOT HAIKU AND NOT ANDROID)\n    ADD_X11_LIBRARY(tgfclient)\n"
        "    IF(OPTION_XRANDR)\n        ADD_XRANDR_LIBRARY(tgfclient)\n"
        "    ENDIF(OPTION_XRANDR)\nENDIF(UNIX AND NOT HAIKU AND NOT ANDROID)",
    )
    text = replace_exact(
        path,
        text,
        "IF(OPENGL_FOUND)\n    TARGET_LINK_LIBRARIES(tgfclient ${OPENGL_LIBRARY})\nENDIF(OPENGL_FOUND)",
        "IF(OPENGL_FOUND)\n    TARGET_LINK_LIBRARIES(tgfclient ${OPENGL_LIBRARY})\nENDIF(OPENGL_FOUND)\n\n"
        "IF(ANDROID)\n    target_link_libraries(tgfclient PRIVATE speed_dreams_glu_compat)\nENDIF()",
    )
    staged[path] = text

    # Add GL4ES setup and request a GLES 2.0 context from SDL.
    path = engine / "src/libs/tgfclient/guiscreen.cpp"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        '#include "glfeatures.h"\n',
        '#include "glfeatures.h"\n\n'
        '#if defined(__ANDROID__)\n'
        '#include <gl4esinit.h>\n'
        'static bool GfScrGL4ESInitialized = false;\n'
        'static void* GfScrGL4ESGetProcAddress(const char* name)\n'
        '{\n    return SDL_GL_GetProcAddress(name);\n}\n'
        'static void GfScrGL4ESGetMainFBSize(int* width, int* height)\n'
        '{\n'
        '    int w = 0, h = 0;\n'
        '    SDL_Window* window = GfScrGetMainWindow();\n'
        '    if (window) SDL_GL_GetDrawableSize(window, &w, &h);\n'
        '    if (width) *width = w;\n'
        '    if (height) *height = h;\n'
        '}\n'
        'static void GfScrInitGL4ES()\n'
        '{\n'
        '    if (GfScrGL4ESInitialized) return;\n'
        '    set_getprocaddress(GfScrGL4ESGetProcAddress);\n'
        '    set_getmainfbsize(GfScrGL4ESGetMainFBSize);\n'
        '    initialize_gl4es();\n'
        '    GfScrGL4ESInitialized = true;\n'
        '}\n'
        '#endif\n',
    )

    desktop_context = (
        "#else\n"
        "    // Version d'OpenGL\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_MAJOR_VERSION, 2);\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_MINOR_VERSION, 1);\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_PROFILE_MASK, SDL_GL_CONTEXT_PROFILE_COMPATIBILITY);\n"
    )
    android_context = (
        "#elif defined(__ANDROID__)\n"
        "    // GL4ES exposes the legacy GL API over an SDL-created GLES 2.0 context.\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_MAJOR_VERSION, 2);\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_MINOR_VERSION, 0);\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_PROFILE_MASK, SDL_GL_CONTEXT_PROFILE_ES);\n"
        "#else\n"
        "    // Version d'OpenGL\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_MAJOR_VERSION, 2);\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_MINOR_VERSION, 1);\n"
        "    SDL_GL_SetAttribute(SDL_GL_CONTEXT_PROFILE_MASK, SDL_GL_CONTEXT_PROFILE_COMPATIBILITY);\n"
    )
    text = replace_exact(path, text, desktop_context, android_context, expected=2)

    text = replace_exact(
        path,
        text,
        "    if (!(GLContext = SDL_GL_CreateContext(GfuiWindow)))\n"
        "    {\n"
        '        GfLogError("SDL_GL_CreateContext failed: %s\\n", SDL_GetError());\n'
        "        return nullptr;\n"
        "    }\n",
        "    if (!(GLContext = SDL_GL_CreateContext(GfuiWindow)))\n"
        "    {\n"
        '        GfLogError("SDL_GL_CreateContext failed: %s\\n", SDL_GetError());\n'
        "        return nullptr;\n"
        "    }\n"
        "#if defined(__ANDROID__)\n"
        "    gfScrInitGL4ES();\n"
        "#endif\n",
    )
    text = replace_exact(
        path,
        text,
        "bool gfScrAAOpenGLSetup()\n{\n    bool bSupported = false;",
        "bool gfScrAAOpenGLSetup()\n{\n"
        "#if defined(__ANDROID__)\n"
        "    // The Android EGL config chooses sample buffers; skip the desktop probe window.\n"
        "    return false;\n"
        "#else\n"
        "    bool bSupported = false;",
    )
    text = replace_exact(
        path,
        text,
        "    return bSupported;\n}\n\nvoid gfScrBaseOpenGLSetup()",
        "    return bSupported;\n#endif\n}\n\nvoid gfScrBaseOpenGLSetup()",
    )
    text = replace_exact(
        path,
        text,
        "    else\n    {\n        SDL_GL_MakeCurrent(GfuiWindow,GLContext);\n    }\n    return true;\n}",
        "    else\n    {\n        SDL_GL_MakeCurrent(GfuiWindow,GLContext);\n#if defined(__ANDROID__)\n"
        "        gfScrInitGL4ES();\n#endif\n"
        "    }\n    return true;\n}",
    )
    staged[path] = text

    # Integrate selected CC0 2K material colour maps into the live SSG track loader.
    path = engine / "src/modules/graphic/ssggraph/grloadac.h"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        "\\tvoid addTextureMapping(const char* pszSrcFileName, const char* pszTgtFileName);\\n",
        "\\tvoid addTextureMapping(const char* pszSrcFileName, const char* pszTgtFileName);\\n"
        "\\tvoid enableEnhancedTrackMaterials(bool enabled = true);\\n",
    )
    text = replace_exact(
        path,
        text,
        "\\tbool _bTextureMapping;\\n",
        "\\tbool _bTextureMapping;\\n"
        "\\tbool _bEnhancedTrackMaterials;\\n"
        "\\tmutable std::string _autoMappedTexture;\\n",
    )
    staged[path] = text

    path = engine / "src/modules/graphic/ssggraph/grloadac.cpp"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        ": ssgLoaderOptions(), _bTextureMipMap(bTextureMipMap), _bTextureMapping(false)",
        ": ssgLoaderOptions(), _bTextureMipMap(bTextureMipMap), _bTextureMapping(false),\\n"
        "  _bEnhancedTrackMaterials(false), _autoMappedTexture()",
    )
    text = replace_exact(
        path,
        text,
        "void grssgLoaderOptions::addTextureMapping(const char* pszSrcFileName, const char* pszTgtFileName)\\n"
        "{\\n"
        "    _mapTextures[pszSrcFileName] = pszTgtFileName;\\n"
        "    _bTextureMapping = true;\\n"
        "}\\n\\n"
        "bool grssgLoaderOptions::textureMapping() const",
        "void grssgLoaderOptions::addTextureMapping(const char* pszSrcFileName, const char* pszTgtFileName)\\n"
        "{\\n"
        "    _mapTextures[pszSrcFileName] = pszTgtFileName;\\n"
        "    _bTextureMapping = true;\\n"
        "}\\n\\n"
        "void grssgLoaderOptions::enableEnhancedTrackMaterials(bool enabled)\\n"
        "{\\n"
        "    _bEnhancedTrackMaterials = enabled;\\n"
        "    _bTextureMapping = enabled || !_mapTextures.empty();\\n"
        "}\\n\\n"
        "bool grssgLoaderOptions::textureMapping() const",
    )
    text = replace_exact(
        path,
        text,
        "const char* grssgLoaderOptions::mapTexture(const char* pszSrcFileName) const\\n"
        "{\\n"
        "    const std::map<std::string, std::string>::const_iterator iterTex =\\n"
        "        _mapTextures.find(pszSrcFileName);\\n"
        "    return iterTex != _mapTextures.end() ? iterTex->second.c_str() : pszSrcFileName;\\n"
        "}",
        "const char* grssgLoaderOptions::mapTexture(const char* pszSrcFileName) const\\n"
        "{\\n"
        "    const std::map<std::string, std::string>::const_iterator iterTex =\\n"
        "        _mapTextures.find(pszSrcFileName);\\n"
        "    if (iterTex != _mapTextures.end())\\n"
        "        return iterTex->second.c_str();\\n"
        "    if (!_bEnhancedTrackMaterials || !pszSrcFileName)\\n"
        "        return pszSrcFileName;\\n\\n"
        "    std::string source(pszSrcFileName);\\n"
        "    for (std::string::size_type i = 0; i < source.size(); ++i)\\n"
        "        source[i] = static_cast<char>(std::tolower(static_cast<unsigned char>(source[i])));\\n\\n"
        "    const char* target = 0;\\n"
        "    if (source.find(\"asphalt\") != std::string::npos || source.find(\"tarmac\") != std::string::npos || source.find(\"road\") != std::string::npos)\\n"
        "        target = \"sd-enhanced/ambientcg-asphalt/Asphalt004/2K-JPG/Asphalt004_2K-JPG_Color.jpg\";\\n"
        "    else if (source.find(\"metal\") != std::string::npos || source.find(\"steel\") != std::string::npos || source.find(\"barrier\") != std::string::npos || source.find(\"guardrail\") != std::string::npos || source.find(\"fence\") != std::string::npos)\\n"
        "        target = \"sd-enhanced/ambientcg-painted-metal/PaintedMetal003/2K-JPG/PaintedMetal003_2K-JPG_Color.jpg\";\\n"
        "    else if (source.find(\"tile\") != std::string::npos || source.find(\"concrete\") != std::string::npos || source.find(\"pavement\") != std::string::npos || source.find(\"sidewalk\") != std::string::npos || source.find(\"curb\") != std::string::npos || source.find(\"kerb\") != std::string::npos)\\n"
        "        target = \"sd-enhanced/ambientcg-tiles/Tiles005/2K-JPG/Tiles005_2K-JPG_Color.jpg\";\\n"
        "    else if (source.find(\"mud\") != std::string::npos)\\n"
        "        target = \"sd-enhanced/polyhaven-ground-terrain/muddy_tracks/2k/muddy_tracks_diff_2k.jpg\";\\n"
        "    else if (source.find(\"gravel\") != std::string::npos || source.find(\"rock\") != std::string::npos || source.find(\"terrain\") != std::string::npos)\\n"
        "        target = \"sd-enhanced/polyhaven-ground-terrain/rocky_gravel/2k/rocky_gravel_diff_2k.jpg\";\\n"
        "    else if (source.find(\"dirt\") != std::string::npos || source.find(\"sand\") != std::string::npos || source.find(\"soil\") != std::string::npos)\\n"
        "        target = \"sd-enhanced/polyhaven-ground-terrain/park_dirt/2k/park_dirt_diff_2k.jpg\";\\n"
        "    else if (source.find(\"grass\") != std::string::npos || source.find(\"ground\") != std::string::npos)\\n"
        "        target = \"sd-enhanced/polyhaven-ground-terrain/mud_forest/2k/mud_forest_diff_2k.jpg\";\\n\\n"
        "    if (!target)\\n"
        "        return pszSrcFileName;\\n"
        "    _autoMappedTexture = target;\\n"
        "    return _autoMappedTexture.c_str();\\n"
        "}",
    )
    staged[path] = text

    path = engine / "src/modules/graphic/ssggraph/grmain.cpp"
    text = path.read_text(encoding="utf-8")
    text = replace_exact(
        path,
        text,
        "    grssgSetCurrentOptions(&options);",
        "#if defined(__ANDROID__)\\n"
        "    // Use the enhanced CC0 material set for track surfaces on Android.\\n"
        "    options.enableEnhancedTrackMaterials();\\n"
        "#endif\\n\\n"
        "    grssgSetCurrentOptions(&options);",
    )
    staged[path] = text

    # All replacements are validated before any source file is written.
    for path, text in staged.items():
        path.write_text(text, encoding="utf-8", newline="\n")

    print("Applied Android GLES2 + GL4ES compatibility edits.")
    print("Engine revision:", revision)
    print("Changed files:", len(staged))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
