package org.speed_dreams.android;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * Original procedural 3D avatar preview for the Festival character menu.
 *
 * It is deliberately self-contained and uses OpenGL ES 2.0 already required by
 * the app. It is a menu preview, not a player controller or a world NPC.
 */
public final class CharacterPreviewView extends GLSurfaceView {
    private final AvatarRenderer avatarRenderer;

    public CharacterPreviewView(Context context) {
        super(context);
        setEGLContextClientVersion(2);
        avatarRenderer = new AvatarRenderer();
        setRenderer(avatarRenderer);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        setFocusable(false);
    }

    public void setCharacter(String gender) {
        avatarRenderer.setFemale("female".equalsIgnoreCase(gender));
    }

    /** 0 idle, 1 walk, 2 exit vehicle, 3 run, 4 look around, 5 celebrate. */
    public void setAnimation(int animation) {
        avatarRenderer.setAnimation(animation);
    }

    private static final class AvatarRenderer implements GLSurfaceView.Renderer {
        private static final String VERTEX_SHADER =
            "attribute vec3 aPosition;\n" +
            "attribute vec3 aNormal;\n" +
            "uniform mat4 uMvpMatrix;\n" +
            "uniform mat4 uModelMatrix;\n" +
            "varying float vLight;\n" +
            "void main(){\n" +
            " vec3 n=normalize((uModelMatrix*vec4(aNormal,0.0)).xyz);\n" +
            " vec3 l=normalize(vec3(-0.45,0.85,0.55));\n" +
            " vLight=0.34+0.66*max(dot(n,l),0.0);\n" +
            " gl_Position=uMvpMatrix*vec4(aPosition,1.0);\n" +
            "}";

        private static final String FRAGMENT_SHADER =
            "precision mediump float;\n" +
            "uniform vec4 uColor;\n" +
            "varying float vLight;\n" +
            "void main(){ gl_FragColor=vec4(uColor.rgb*vLight,uColor.a); }";

        private final float[] projection = new float[16];
        private final float[] view = new float[16];
        private final float[] model = new float[16];
        private final float[] viewModel = new float[16];
        private final float[] mvp = new float[16];
        private FloatBuffer sphereBuffer;
        private int sphereVertexCount;
        private int program;
        private int positionHandle;
        private int normalHandle;
        private int mvpHandle;
        private int modelHandle;
        private int colorHandle;
        private volatile boolean female;
        private volatile int animation;
        private long startTime;

        void setFemale(boolean value) { female = value; }
        void setAnimation(int value) { animation = Math.max(0, Math.min(5, value)); }

        @Override
        public void onSurfaceCreated(javax.microedition.khronos.opengles.GL10 unused,
                                     javax.microedition.khronos.egl.EGLConfig config) {
            GLES20.glClearColor(0.035f, 0.075f, 0.105f, 1.0f);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            GLES20.glEnable(GLES20.GL_CULL_FACE);
            GLES20.glCullFace(GLES20.GL_BACK);
            program = buildProgram(VERTEX_SHADER, FRAGMENT_SHADER);
            positionHandle = GLES20.glGetAttribLocation(program, "aPosition");
            normalHandle = GLES20.glGetAttribLocation(program, "aNormal");
            mvpHandle = GLES20.glGetUniformLocation(program, "uMvpMatrix");
            modelHandle = GLES20.glGetUniformLocation(program, "uModelMatrix");
            colorHandle = GLES20.glGetUniformLocation(program, "uColor");
            createSphere();
            startTime = System.nanoTime();
        }

        @Override
        public void onSurfaceChanged(javax.microedition.khronos.opengles.GL10 unused,
                                     int width, int height) {
            GLES20.glViewport(0, 0, width, height);
            float aspect = Math.max(0.45f, (float) width / (float) Math.max(1, height));
            Matrix.perspectiveM(projection, 0, 31.0f, aspect, 0.1f, 30.0f);
        }

        @Override
        public void onDrawFrame(javax.microedition.khronos.opengles.GL10 unused) {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
            if (program == 0 || sphereBuffer == null) return;
            GLES20.glUseProgram(program);
            Matrix.setLookAtM(view, 0, 3.25f, 2.65f, 7.2f,
                0.0f, 1.15f, 0.0f, 0.0f, 1.0f, 0.0f);

            float seconds = (System.nanoTime() - startTime) / 1_000_000_000.0f;
            int mode = animation;
            float cycle = (float) Math.sin(seconds * (mode == 3 ? 9.0f : 5.0f));
            float bob;
            float swing;
            float torsoTurn;
            if (mode == 1) {
                bob = 0.025f + (float) Math.abs(cycle) * 0.035f;
                swing = cycle * 23.0f;
                torsoTurn = 0.0f;
            } else if (mode == 2) {
                bob = (float) Math.sin(seconds * 1.6f) * 0.07f;
                swing = (float) Math.sin(seconds * 1.6f) * 28.0f;
                torsoTurn = (float) Math.sin(seconds * 1.6f) * 10.0f;
            } else if (mode == 3) {
                bob = 0.045f + (float) Math.abs(cycle) * 0.065f;
                swing = cycle * 48.0f;
                torsoTurn = (float) Math.sin(seconds * 4.5f) * 5.0f;
            } else if (mode == 4) {
                bob = (float) Math.sin(seconds * 2.0f) * 0.012f;
                swing = (float) Math.sin(seconds * 1.2f) * 4.0f;
                torsoTurn = (float) Math.sin(seconds * 1.15f) * 24.0f;
            } else if (mode == 5) {
                bob = 0.025f + (float) Math.abs(Math.sin(seconds * 4.0f)) * 0.055f;
                swing = (float) Math.sin(seconds * 4.0f) * 34.0f;
                torsoTurn = (float) Math.sin(seconds * 2.0f) * 7.0f;
            } else {
                bob = (float) Math.sin(seconds * 2.2f) * 0.018f;
                swing = (float) Math.sin(seconds * 2.0f) * 3.0f;
                torsoTurn = 0.0f;
            }
            boolean isFemale = female;

            // Ground disc and a soft-edged stage marker.
            draw(0.0f, 0.015f, 0.0f, 0.88f, 0.025f, 0.62f, 0, 0xff173342);
            draw(0.0f, 0.045f, 0.0f, 0.50f, 0.012f, 0.34f, 0, 0xff294c5b);

            float shoulder = isFemale ? 0.33f : 0.39f;
            float hip = isFemale ? 0.30f : 0.27f;
            float torsoWidth = isFemale ? 0.32f : 0.36f;

            // Black trousers and black shirt are the fixed default outfit.
            draw(0.0f, 0.98f + bob, 0.0f, hip, 0.25f, 0.19f, torsoTurn, 0xff101216);
            draw(0.0f, 1.43f + bob, 0.0f, torsoWidth, 0.45f, 0.205f,
                torsoTurn, 0xff090b0f);
            draw(0.0f, 1.83f + bob, 0.0f, 0.115f, 0.14f, 0.115f,
                torsoTurn, 0xffb98668);

            // Head and hair.
            float headHeight = isFemale ? 0.235f : 0.245f;
            draw(0.0f, 2.105f + bob, 0.015f, 0.195f, headHeight, 0.185f,
                torsoTurn, 0xffc99473);
            draw(0.0f, 2.275f + bob, -0.005f, 0.205f, 0.105f, 0.195f,
                torsoTurn, isFemale ? 0xff20202a : 0xff171a20);
            draw(-0.192f, 2.12f + bob, 0.0f, 0.035f, 0.060f, 0.04f,
                0, 0xffbd896b);
            draw(0.192f, 2.12f + bob, 0.0f, 0.035f, 0.060f, 0.04f,
                0, 0xffbd896b);

            // Face details are intentionally minimal and stylized.
            draw(-0.071f, 2.125f + bob, 0.183f, 0.014f, 0.014f, 0.008f,
                0, 0xff25252a);
            draw(0.071f, 2.125f + bob, 0.183f, 0.014f, 0.014f, 0.008f,
                0, 0xff25252a);

            // Upper arms, forearms and hands.
            draw(-shoulder, 1.49f + bob, 0.0f, 0.125f, 0.285f, 0.13f,
                -swing * 0.35f - 8.0f, 0xff090b0f);
            draw(shoulder, 1.49f + bob, 0.0f, 0.125f, 0.285f, 0.13f,
                swing * 0.35f + 8.0f, 0xff090b0f);
            draw(-shoulder - 0.045f, 1.155f + bob, 0.015f,
                0.09f, 0.235f, 0.095f, -swing * 0.55f - 8.0f, 0xffbd896b);
            draw(shoulder + 0.045f, 1.155f + bob, 0.015f,
                0.09f, 0.235f, 0.095f, swing * 0.55f + 8.0f, 0xffbd896b);
            draw(-shoulder - 0.075f, 0.91f + bob, 0.02f,
                0.085f, 0.105f, 0.085f, 0, 0xffbd896b);
            draw(shoulder + 0.075f, 0.91f + bob, 0.02f,
                0.085f, 0.105f, 0.085f, 0, 0xffbd896b);

            // Legs and dark trainers.
            draw(-0.15f, 0.56f + bob, 0.0f, 0.145f, 0.43f, 0.15f,
                swing, 0xff101216);
            draw(0.15f, 0.56f + bob, 0.0f, 0.145f, 0.43f, 0.15f,
                -swing, 0xff101216);
            draw(-0.15f, 0.12f + bob, 0.085f, 0.15f, 0.105f, 0.245f,
                swing * 0.4f, 0xff17191e);
            draw(0.15f, 0.12f + bob, 0.085f, 0.15f, 0.105f, 0.245f,
                -swing * 0.4f, 0xff17191e);
        }

        private void createSphere() {
            final int stacks = 12;
            final int slices = 16;
            float[] vertices = new float[stacks * slices * 6 * 6];
            int cursor = 0;
            for (int stack = 0; stack < stacks; stack++) {
                float v0 = (float) stack / stacks;
                float v1 = (float) (stack + 1) / stacks;
                for (int slice = 0; slice < slices; slice++) {
                    float u0 = (float) slice / slices;
                    float u1 = (float) (slice + 1) / slices;
                    float[] p00 = spherePoint(u0, v0);
                    float[] p10 = spherePoint(u1, v0);
                    float[] p01 = spherePoint(u0, v1);
                    float[] p11 = spherePoint(u1, v1);
                    cursor = putVertex(vertices, cursor, p00);
                    cursor = putVertex(vertices, cursor, p10);
                    cursor = putVertex(vertices, cursor, p11);
                    cursor = putVertex(vertices, cursor, p00);
                    cursor = putVertex(vertices, cursor, p11);
                    cursor = putVertex(vertices, cursor, p01);
                }
            }
            sphereVertexCount = cursor / 6;
            sphereBuffer = ByteBuffer.allocateDirect(cursor * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();
            sphereBuffer.put(vertices, 0, cursor);
            sphereBuffer.position(0);
        }

        private float[] spherePoint(float u, float v) {
            double theta = u * Math.PI * 2.0;
            double phi = (v - 0.5) * Math.PI;
            float x = (float) (Math.cos(phi) * Math.cos(theta));
            float y = (float) Math.sin(phi);
            float z = (float) (Math.cos(phi) * Math.sin(theta));
            return new float[] {x, y, z};
        }

        private int putVertex(float[] target, int offset, float[] p) {
            target[offset++] = p[0];
            target[offset++] = p[1];
            target[offset++] = p[2];
            target[offset++] = p[0];
            target[offset++] = p[1];
            target[offset++] = p[2];
            return offset;
        }

        private void draw(float x, float y, float z, float sx, float sy, float sz,
                          float rotationZ, int color) {
            Matrix.setIdentityM(model, 0);
            Matrix.translateM(model, 0, x, y, z);
            if (rotationZ != 0.0f) Matrix.rotateM(model, 0, rotationZ, 0, 0, 1);
            Matrix.scaleM(model, 0, sx, sy, sz);
            Matrix.multiplyMM(viewModel, 0, view, 0, model, 0);
            Matrix.multiplyMM(mvp, 0, projection, 0, viewModel, 0);

            GLES20.glUniformMatrix4fv(mvpHandle, 1, false, mvp, 0);
            GLES20.glUniformMatrix4fv(modelHandle, 1, false, model, 0);
            GLES20.glUniform4f(colorHandle,
                ((color >> 16) & 255) / 255.0f,
                ((color >> 8) & 255) / 255.0f,
                (color & 255) / 255.0f, 1.0f);

            sphereBuffer.position(0);
            GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT,
                false, 24, sphereBuffer);
            GLES20.glEnableVertexAttribArray(positionHandle);
            sphereBuffer.position(3);
            GLES20.glVertexAttribPointer(normalHandle, 3, GLES20.GL_FLOAT,
                false, 24, sphereBuffer);
            GLES20.glEnableVertexAttribArray(normalHandle);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, sphereVertexCount);
        }

        private int buildProgram(String vertexSource, String fragmentSource) {
            int vertex = compileShader(GLES20.GL_VERTEX_SHADER, vertexSource);
            int fragment = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource);
            int linked = GLES20.glCreateProgram();
            GLES20.glAttachShader(linked, vertex);
            GLES20.glAttachShader(linked, fragment);
            GLES20.glBindAttribLocation(linked, 0, "aPosition");
            GLES20.glBindAttribLocation(linked, 1, "aNormal");
            GLES20.glLinkProgram(linked);
            int[] status = new int[1];
            GLES20.glGetProgramiv(linked, GLES20.GL_LINK_STATUS, status, 0);
            if (status[0] == 0) {
                String log = GLES20.glGetProgramInfoLog(linked);
                GLES20.glDeleteProgram(linked);
                throw new IllegalStateException("Avatar shader link failed: " + log);
            }
            GLES20.glDeleteShader(vertex);
            GLES20.glDeleteShader(fragment);
            return linked;
        }

        private int compileShader(int type, String source) {
            int shader = GLES20.glCreateShader(type);
            GLES20.glShaderSource(shader, source);
            GLES20.glCompileShader(shader);
            int[] status = new int[1];
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0);
            if (status[0] == 0) {
                String log = GLES20.glGetShaderInfoLog(shader);
                GLES20.glDeleteShader(shader);
                throw new IllegalStateException("Avatar shader compile failed: " + log);
            }
            return shader;
        }
    }
}
