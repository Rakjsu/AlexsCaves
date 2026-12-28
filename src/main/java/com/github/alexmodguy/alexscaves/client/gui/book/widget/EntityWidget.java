package com.github.alexmodguy.alexscaves.client.gui.book.widget;

import net.minecraft.world.entity.EntitySpawnRequest;
import com.github.alexmodguy.alexscaves.server.entity.util.ACMultipartEntity;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.github.alexmodguy.alexscaves.client.render.entity.CustomBookEntityRenderer;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.math.Axis;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import com.github.alexmodguy.alexscaves.lib.client.model.basic.BasicEntityModel;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.ClassicEntities;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.EntityRenderer;
import com.github.alexmodguy.alexscaves.lib.client.render.classic.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class EntityWidget extends BookWidget {

    @Expose
    @SerializedName("entity_id")
    private String entityId;
    @Expose
    private String nbt;
    @Expose
    private boolean sepia;
    @Expose
    @SerializedName("rot_x")
    private float rotX;
    @Expose
    @SerializedName("rot_y")
    private float rotY;
    @Expose
    @SerializedName("rot_z")
    private float rotZ;

    @Expose(serialize = false, deserialize = false)
    private Entity actualRenderEntity = null;

    public EntityWidget(int displayPage, String entityId, boolean sepia, String entityNBT, int x, int y, float scale) {
        this(displayPage, Type.ENTITY, entityId, sepia, entityNBT, x, y, scale);
    }

    public EntityWidget(int displayPage, Type type, String entityId, boolean sepia, String entityNBT, int x, int y, float scale) {
        super(displayPage, type, x, y, scale);
        this.entityId = entityId;
        this.sepia = sepia;
        this.nbt = entityNBT;
    }


    public void render(PoseStack poseStack, MultiBufferSource bufferSource, float partialTicks, boolean onFlippingPage) {
        if (actualRenderEntity == null) {
            EntityType type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(entityId));
            if (type != null) {
                actualRenderEntity = type.create(Minecraft.getInstance().level, new EntitySpawnRequest(EntitySpawnReason.LOAD, true));
                ACMultipartEntity.assignClientId(actualRenderEntity);
                if (actualRenderEntity instanceof LivingEntity living && nbt != null && !nbt.isEmpty()) {
                    try {
                        living.load(TagValueInput.create(ProblemReporter.DISCARDING, living.registryAccess(), TagParser.parseCompoundFully(nbt)));
                    } catch (CommandSyntaxException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
        float entityScale = 100.0F * getScale();
        float entityBBSize = Math.max(actualRenderEntity.getBbWidth(), actualRenderEntity.getBbHeight());
        if ((double) entityBBSize > 1.0D) {
            entityScale /= entityBBSize * 1.5F;
        }
        poseStack.pushPose();
        poseStack.translate(getX(), getY(), 120);
        poseStack.scale(entityScale, entityScale, entityScale);
        poseStack.mulPose(Axis.XP.rotationDegrees(rotX));
        poseStack.mulPose(Axis.YP.rotationDegrees(rotY));
        poseStack.mulPose(Axis.ZP.rotationDegrees(rotZ));
        renderEntityInSepia(actualRenderEntity, 0, partialTicks, poseStack, bufferSource, 240);
        poseStack.popPose();
    }


    protected boolean isSepia() {
        return sepia;
    }


    private void renderEntityInSepia(Entity entityIn, float yaw, float partialTicks, PoseStack matrixStack, MultiBufferSource bufferIn, int packedLight) {
        net.minecraft.client.renderer.entity.EntityRenderer render = null;
        EntityRenderDispatcher manager = Minecraft.getInstance().getEntityRenderDispatcher();
        try {
            render = manager.getRenderer(entityIn);
            if (entityIn instanceof LivingEntity living) {
                if(render instanceof CustomBookEntityRenderer customBookEntityRenderer){
                    if(sepia){
                        customBookEntityRenderer.setSepiaFlag(true);
                    }
                    matrixStack.mulPose(Axis.YP.rotationDegrees(180));
                    matrixStack.mulPose(Axis.ZP.rotationDegrees(180));
                    ClassicEntities.render(entityIn, 0.0F, matrixStack, bufferIn, packedLight);
                    if(sepia) {
                        customBookEntityRenderer.setSepiaFlag(false);
                    }
                }else if (render instanceof LivingEntityRenderer<?, ?> renderer) {
                    BasicEntityModel model = renderer.getModel();
                    VertexConsumer ivertexbuilder = bufferIn.getBuffer(ACRenderTypes.getBookWidget(((EntityRenderer) render).getTextureLocation(entityIn), sepia));
                    matrixStack.pushPose();
                    boolean shouldSit = entityIn.isPassenger() && (entityIn.getVehicle() != null && entityIn.getVehicle().shouldRiderSit());
                    model.young = living.isBaby();
                    model.riding = shouldSit;
                    model.setupAnim(living, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F);
                    matrixStack.scale(living.getScale(), living.getScale(), living.getScale());
                    model.renderToBuffer(matrixStack, ivertexbuilder, packedLight, OverlayTexture.NO_OVERLAY, -1);
                    matrixStack.popPose();
                }
            }
        } catch (Throwable throwable3) {
            CrashReport crashreport = CrashReport.forThrowable(throwable3, "Rendering entity in world");
            CrashReportCategory crashreportcategory = crashreport.addCategory("Entity being rendered");
            entityIn.fillCrashReportCategory(crashreportcategory);
            CrashReportCategory crashreportcategory1 = crashreport.addCategory("Renderer details");
            crashreportcategory1.setDetail("Assigned renderer", render);
            crashreportcategory1.setDetail("Rotation", Float.valueOf(yaw));
            crashreportcategory1.setDetail("Delta", Float.valueOf(partialTicks));
            throw new ReportedException(crashreport);
        }
    }

}
