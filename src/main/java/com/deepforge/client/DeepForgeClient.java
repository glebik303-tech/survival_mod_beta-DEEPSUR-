package com.deepforge.client;

import com.deepforge.DeepForge;
import com.deepforge.ModBlocks;
import com.deepforge.ModEntities;
import com.deepforge.entity.CaveCrawlerEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.SpiderEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.ZombieEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Identifier;

public class DeepForgeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), ModBlocks.PEBBLE, ModBlocks.TWIG);
        EntityRendererRegistry.register(ModEntities.CAVE_STALKER, ctx -> new BipedRenderer<>(ctx, "cave_stalker", 1.0f, 0.5f));
        EntityRendererRegistry.register(ModEntities.CRYPT_LORD, ctx -> new BipedRenderer<>(ctx, "crypt_lord", 1.6f, 0.9f));
        EntityRendererRegistry.register(ModEntities.CAVE_CRAWLER, CrawlerRenderer::new);
    }

    static class BipedRenderer<T extends HostileEntity> extends BipedEntityRenderer<T, ZombieEntityModel<T>> {
        private final Identifier texture;
        private final float scale;

        BipedRenderer(EntityRendererFactory.Context ctx, String name, float scale, float shadow) {
            super(ctx, new ZombieEntityModel<>(ctx.getPart(EntityModelLayers.ZOMBIE)), shadow);
            this.texture = new Identifier(DeepForge.MOD_ID, "textures/entity/" + name + ".png");
            this.scale = scale;
        }

        @Override
        public Identifier getTexture(T entity) {
            return texture;
        }

        @Override
        protected void scale(T entity, MatrixStack matrices, float amount) {
            matrices.scale(scale, scale, scale);
        }
    }

    static class CrawlerRenderer extends SpiderEntityRenderer<CaveCrawlerEntity> {
        private static final Identifier TEXTURE = new Identifier(DeepForge.MOD_ID, "textures/entity/cave_crawler.png");

        CrawlerRenderer(EntityRendererFactory.Context ctx) {
            super(ctx);
        }

        @Override
        public Identifier getTexture(CaveCrawlerEntity entity) {
            return TEXTURE;
        }
    }
}
