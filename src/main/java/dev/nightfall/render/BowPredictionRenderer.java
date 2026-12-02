package dev.nightfall.render;

import dev.nightfall.module.ModuleManager;
import dev.nightfall.modules.BowPrediction;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.class_12249;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_243;
import org.joml.Matrix4f;

public final class BowPredictionRenderer {
   private BowPredictionRenderer() {}

   public static void register() {
      WorldRenderEvents.AFTER_ENTITIES.register(BowPredictionRenderer::render);
   }

   private static void render(WorldRenderContext context) {
      class_310 mc = class_310.method_1551();
      if (mc.field_1687 == null || mc.field_1724 == null || context.matrices() == null || context.consumers() == null) {
         return;
      }

      BowPrediction module;
      try {
         module = ModuleManager.get(BowPrediction.class);
      } catch (Throwable ignored) {
         return;
      }

      if (!module.isEnabled() || !module.isBowDrawn()) {
         return;
      }

      class_4184 camera = mc.field_1773.method_19418();
      if (camera == null || camera.method_71156() == null) {
         return;
      }

      class_243 cameraPos = camera.method_71156();
      class_4587 matrices = context.matrices();
      class_4588 consumer = context.consumers().method_73477(class_12249.method_76019());

      class_243 pos = module.start();
      class_243 velocity = module.direction().method_1021(3.0);

      matrices.method_22903();
      matrices.method_22904(-cameraPos.field_1352, -cameraPos.field_1351, -cameraPos.field_1350);

      try {
         for (int i = 0; i < 80; i++) {
            double half = 0.045;
            drawCube(matrices, consumer, pos.field_1352, pos.field_1351, pos.field_1350,
               half, 0.56F, 0.18F, 1.0F, Math.max(0.10F, 0.85F - i * 0.009F));

            class_243 next = pos.method_1019(velocity);
            class_243 movement = next.method_1023(pos);

            if (mc.field_1687.method_17742(new net.minecraft.class_3959(
               pos, next,
               net.minecraft.class_3959.class_3960.field_17558,
               net.minecraft.class_3959.class_242.field_1348,
               mc.field_1724
            )).method_17783() != net.minecraft.class_239.class_240.field_1333) {
               break;
            }

            pos = next;
            velocity = velocity.method_1021(0.99).method_1019(new class_243(0.0, -0.05, 0.0));
            if (movement.method_1026() < 0.0001) {
               break;
            }
         }
      } finally {
         matrices.method_22909();
      }
   }

   private static void drawCube(class_4587 matrices, class_4588 consumer,
                                double x, double y, double z, double half,
                                float red, float green, float blue, float alpha) {
      Matrix4f matrix = matrices.method_23760().method_23761();
      float x0 = (float)(x - half), x1 = (float)(x + half);
      float y0 = (float)(y - half), y1 = (float)(y + half);
      float z0 = (float)(z - half), z1 = (float)(z + half);

      quad(consumer, matrix, red, green, blue, alpha, x0,y0,z0, x0,y0,z1, x0,y1,z1, x0,y1,z0);
      quad(consumer, matrix, red, green, blue, alpha, x1,y0,z1, x1,y0,z0, x1,y1,z0, x1,y1,z1);
      quad(consumer, matrix, red, green, blue, alpha, x0,y0,z0, x1,y0,z0, x1,y0,z1, x0,y0,z1);
      quad(consumer, matrix, red, green, blue, alpha, x0,y1,z1, x1,y1,z1, x1,y1,z0, x0,y1,z0);
      quad(consumer, matrix, red, green, blue, alpha, x0,y0,z0, x0,y1,z0, x1,y1,z0, x1,y0,z0);
      quad(consumer, matrix, red, green, blue, alpha, x1,y0,z1, x1,y1,z1, x0,y1,z1, x0,y0,z1);
   }

   private static void quad(class_4588 consumer, Matrix4f matrix,
                            float red, float green, float blue, float alpha,
                            float x0, float y0, float z0,
                            float x1, float y1, float z1,
                            float x2, float y2, float z2,
                            float x3, float y3, float z3) {
      consumer.method_22918(matrix, x0, y0, z0).method_22915(red, green, blue, alpha);
      consumer.method_22918(matrix, x1, y1, z1).method_22915(red, green, blue, alpha);
      consumer.method_22918(matrix, x2, y2, z2).method_22915(red, green, blue, alpha);
      consumer.method_22918(matrix, x3, y3, z3).method_22915(red, green, blue, alpha);
   }
}
