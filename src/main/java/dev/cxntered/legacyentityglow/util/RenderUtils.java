package dev.cxntered.legacyentityglow.util;

import net.minecraft.client.render.platform.GLX;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;

public final class RenderUtils {
    private static final FloatBuffer COLOR_BUFFER = BufferUtils.createFloatBuffer(4);
    private static boolean solidRendering;

    private RenderUtils() {
    }

    public static void setupSolidRenderingTextureCombine(int color) {
        COLOR_BUFFER.put(0, (color >> 16 & 0xFF) / 255.0F);
        COLOR_BUFFER.put(1, (color >> 8 & 0xFF) / 255.0F);
        COLOR_BUFFER.put(2, (color & 0xFF) / 255.0F);
        COLOR_BUFFER.put(3, (color >> 24 & 0xFF) / 255.0F);
        GL11.glTexEnv(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_COLOR, COLOR_BUFFER);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GLX.GL_COMBINE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GLX.GL_COMBINE_RGB, GL11.GL_REPLACE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GLX.GL_SOURCE0_RGB, GLX.GL_CONSTANT);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GLX.GL_OPERAND0_RGB, GL11.GL_SRC_COLOR);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GLX.GL_COMBINE_ALPHA, GL11.GL_REPLACE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GLX.GL_SOURCE0_ALPHA, GLX.GL_TEXTURE0);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GLX.GL_OPERAND0_ALPHA, GL11.GL_SRC_ALPHA);
    }

    public static void tearDownSolidRenderingTextureCombine() {
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GLX.GL_COMBINE_RGB, GL11.GL_MODULATE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GLX.GL_COMBINE_ALPHA, GL11.GL_MODULATE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GLX.GL_SOURCE0_RGB, GLX.GL_TEXTURE0);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GLX.GL_SOURCE0_ALPHA, GLX.GL_TEXTURE0);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GLX.GL_OPERAND0_RGB, GL11.GL_SRC_COLOR);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GLX.GL_OPERAND0_ALPHA, GL11.GL_SRC_ALPHA);
    }

    public static boolean isSolidRendering() {
        return solidRendering;
    }

    public static void setSolidRendering(boolean solidRendering) {
        RenderUtils.solidRendering = solidRendering;
    }
}
