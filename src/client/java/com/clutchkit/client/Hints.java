package com.clutchkit.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;

public final class Hints {
	private static final int GREEN = ARGB.colorFromFloat(0.65f, 0.25f, 0.95f, 0.55f);
	private static final int RED = ARGB.colorFromFloat(0.65f, 0.95f, 0.30f, 0.30f);

	static BlockPos wallTop = null;
	static int wallRise = 0;

	private Hints() {
	}

	static void tick(Minecraft mc) {
		wallTop = null;
		wallRise = 0;

		LocalPlayer player = mc.player;
		ClientLevel level = mc.level;

		if (!Settings.hints || player == null || level == null) {
			return;
		}

		BlockPos feet = player.blockPosition();
		Direction facing = player.getDirection();
		BlockPos wallFoot = feet.relative(facing);

		if (!BlockUtil.solid(level, wallFoot) && !BlockUtil.solid(level, wallFoot.above())) {
			return;
		}

		for (int dy = 0; dy <= 24; dy++) {
			BlockPos stand = wallFoot.above(dy);

			if (BlockUtil.solid(level, stand.below()) && !BlockUtil.solid(level, stand) && !BlockUtil.solid(level, stand.above())) {
				int rise = stand.getY() - feet.getY();

				if (rise >= 1) {
					wallTop = stand;
					wallRise = rise;
				}

				return;
			}
		}
	}

	static void render(WorldRenderContext context) {
		if (!Settings.hints) {
			return;
		}

		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		ClientLevel level = mc.level;

		if (player == null || level == null || mc.options.hideGui) {
			return;
		}

		if (!(player.getMainHandItem().getItem() instanceof BlockItem)) {
			return;
		}

		if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
			return;
		}

		BlockPos target = hit.getBlockPos().relative(hit.getDirection());
		if (!BlockUtil.replaceable(level, target)) {
			return;
		}

		boolean insideSelf = player.getBoundingBox().intersects(new AABB(target));
		AABB box = new AABB(target).inflate(0.002);
		int color = insideSelf ? RED : GREEN;

		Vec3 camera = context.worldState().cameraRenderState.pos;
		PoseStack matrices = context.matrices();

		matrices.pushPose();
		matrices.translate(-camera.x, -camera.y, -camera.z);

		VertexConsumer consumer = context.consumers().getBuffer(RenderTypes.debugFilledBox());
		drawCornerEdges(matrices, consumer, box, color);

		matrices.popPose();
	}

	private static void drawCornerEdges(PoseStack matrices, VertexConsumer consumer, AABB box, int color) {
		double len = 0.22;
		double t = 0.018;

		double x0 = box.minX, y0 = box.minY, z0 = box.minZ;
		double x1 = box.maxX, y1 = box.maxY, z1 = box.maxZ;

		List<AABB> segments = new ArrayList<>(24);

		for (double y : new double[]{y0, y1 - t}) {
			for (double z : new double[]{z0, z1 - t}) {
				segments.add(new AABB(x0, y, z, x0 + len, y + t, z + t));
				segments.add(new AABB(x1 - len, y, z, x1, y + t, z + t));
			}
		}

		for (double x : new double[]{x0, x1 - t}) {
			for (double z : new double[]{z0, z1 - t}) {
				segments.add(new AABB(x, y0, z, x + t, y0 + len, z + t));
				segments.add(new AABB(x, y1 - len, z, x + t, y1, z + t));
			}
		}

		for (double x : new double[]{x0, x1 - t}) {
			for (double y : new double[]{y0, y1 - t}) {
				segments.add(new AABB(x, y, z0, x + t, y + t, z0 + len));
				segments.add(new AABB(x, y, z1 - len, x + t, y + t, z1));
			}
		}

		for (AABB seg : segments) {
			drawFilledBox(matrices, consumer, seg, color);
		}
	}

	private static void drawFilledBox(PoseStack matrices, VertexConsumer vertexConsumers, AABB box, int color) {
		Matrix4f matrix4f = matrices.last().pose();

		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.minZ).setColor(color);

		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.maxZ).setColor(color);

		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.maxZ).setColor(color);

		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.minZ).setColor(color);

		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.maxY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.maxY, (float) box.maxZ).setColor(color);

		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.maxZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.maxX, (float) box.minY, (float) box.minZ).setColor(color);
		vertexConsumers.addVertex(matrix4f, (float) box.minX, (float) box.minY, (float) box.minZ).setColor(color);
	}
}
```[cite: 63]
