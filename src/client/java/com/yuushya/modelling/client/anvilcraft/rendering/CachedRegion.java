package com.yuushya.modelling.client.anvilcraft.rendering;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.yuushya.modelling.blockentity.itemblock.ItemBlockEntity;
import com.yuushya.modelling.blockentity.renderstate.ItemBlockEntityRenderState;
import com.yuushya.modelling.blockentity.renderstate.SlotRenderState;
import com.yuushya.modelling.blockentity.textblock.TextBlockEntityRender;
import com.yuushya.modelling.blockentity.transformData.TransformItemData;
import com.yuushya.modelling.utils.YuushyaPoseUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.PreparedRenderType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4fStack;

/**
 * Fase 5: regiao cacheada (um chunk) do pipeline de render do itemblock,
 * reescrita para a API 26.3 (renderpearl). O original NeoForge capturava
 * via FeatureRenderDispatcher + MultiBufferSource proprio e desenhava com
 * RenderPass manual; MultiBufferSource nao existe mais e o dispatcher novo
 * escreve num StagedVertexBuffer por frame com PreparedRenderType de
 * dynamicTransforms congelados no prepare (camera anda = geometria cola na
 * tela). Entao a captura aqui e manual: quads das camadas (item/bloco)
 * escritos com putBakedQuad em BufferBuilder por RenderType, upload para
 * GpuBuffer proprio, e desenho por frame com renderType.prepare() (que
 * recalcula dynamicTransforms/texturas) + PreparedRenderType.drawFromBuffer.
 *
 * Camada com special renderer ou foil (glint) nao e cacheavel: o BE inteiro
 * fica fora do cache e o BER comum desenha (fallback fase 2.7).
 * Cor da camada (TransformItemData.color) entra multiplicando o tint do
 * quad — era o item "cor por quad" perdido na adaptacao do BakedQuad.
 */
public class CachedRegion {
   private static final Direction[] DIRECTIONS = Direction.values();

   private final ChunkPos chunkPos;
   private final Set<BlockEntity> blockEntities = new HashSet<>();
   private final Map<RenderType, GpuBuffer> buffers = new HashMap<>();
   private final Map<RenderType, Integer> indexCounts = new HashMap<>();
   /** BEs cuja geometria esta no mesh atual (so esses podem ser suprimidos). */
   private final Set<BlockPos> meshedPositions = new HashSet<>();
   private boolean dirty = true;
   private boolean empty = true;
   /**
    * Desenhos preparados FORA do render pass (fase5.0.4, ver prepareDraws):
    * fase solid/translucent -> lista pronta para drawFromBuffer puro.
    * Preparado a cada frame em BEFORE_RENDER_PASS e consumido nos eventos
    * AFTER_SOLID/AFTER_TRANSLUCENT, dentro do passe principal.
    */
   private final Map<Boolean, List<PreparedDraw>> preparedDraws = new HashMap<>();
   /** prepareDraws rodou neste frame (mesmo se cull por distancia). */
   private boolean preparedThisFrame = false;

   private record PreparedDraw(PreparedRenderType prepared, StagedVertexBuffer.ExecuteInfo info) {
   }

   public CachedRegion(ChunkPos chunkPos) {
      this.chunkPos = chunkPos;
   }

   public ChunkPos chunkPos() {
      return this.chunkPos;
   }

   public boolean isDirty() {
      return this.dirty;
   }

   public void markDirty() {
      this.dirty = true;
   }

   public boolean isMeshed(BlockPos pos) {
      return !this.dirty && this.meshedPositions.contains(pos);
   }

   public void addIfPossible(BlockEntity be) {
      if (this.blockEntities.add(be)) {
         this.dirty = true;
      }
   }

   public void blockRemoved(BlockEntity be) {
      if (this.blockEntities.remove(be) || this.meshedPositions.remove(be.getBlockPos())) {
         this.dirty = true;
      }
   }

   public void forcedUpdate() {
      this.dirty = true;
   }

   public void releaseBuffers() {
      this.buffers.values().forEach(GpuBuffer::close);
      this.buffers.clear();
      this.indexCounts.clear();
      this.meshedPositions.clear();
      this.preparedDraws.clear();
      this.empty = true;
      this.dirty = true;
   }

   /**
    * Reconstroi o mesh a partir dos BEs conhecidos da regiao. Roda na render
    * thread no fim do tick do cliente (fase5.0.3), FORA de qualquer render
    * pass — o upload (writeToBuffer) dentro do passe principal lanca
    * IllegalStateException no renderpearl. Sincrono: regiao e um chunk,
    * poucos BEs.
    * Qualquer excecao propaga para o pipeline, que desliga o cache inteiro
    * e volta pro BER (nunca bloco invisivel por falha do cache).
    */
   public void rebuild(Vec3 cameraPosition) {
      this.dirty = false;
      this.blockEntities.removeIf(BlockEntity::isRemoved);
      Map<RenderType, BufferBuilder> builders = new HashMap<>();
      Map<RenderType, ByteBufferBuilder> byteBuffers = new HashMap<>();
      Set<BlockPos> meshed = new HashSet<>();
      Minecraft minecraft = Minecraft.getInstance();
      BlockEntityRenderDispatcher dispatcher = minecraft.getBlockEntityRenderDispatcher();

      for (BlockEntity be : new ArrayList<>(this.blockEntities)) {
         if (!(be instanceof ItemBlockEntity) || !be.hasLevel()) {
            continue;
         }
         BlockEntityRenderer<BlockEntity, BlockEntityRenderState> renderer = dispatcher.getRenderer(be);
         if (renderer == null) {
            continue;
         }
         BlockEntityRenderState renderState = renderer.createRenderState();
         renderer.extractRenderState(be, renderState, 0.0F, cameraPosition, null);
         if (!(renderState instanceof ItemBlockEntityRenderState itemState)) {
            continue;
         }
         if (this.captureBlockEntity(be, itemState, builders, byteBuffers)) {
            meshed.add(be.getBlockPos());
         }
      }

      // Upload: troca os buffers antigos pelos novos.
      Map<RenderType, GpuBuffer> newBuffers = new HashMap<>();
      Map<RenderType, Integer> newIndexCounts = new HashMap<>();
      for (Map.Entry<RenderType, BufferBuilder> entry : builders.entrySet()) {
         RenderType renderType = entry.getKey();
         MeshData mesh = entry.getValue().build();
         if (mesh == null) {
            continue;
         }
         int indexCount = mesh.drawState().indexCount();
         if (indexCount > 0) {
            GpuBuffer buffer = RenderSystem.getDevice().createBuffer(
               () -> "yuushya cached " + renderType,
               GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST,
               mesh.vertexBuffer().remaining()
            );
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(buffer.slice(), mesh.vertexBuffer());
            newBuffers.put(renderType, buffer);
            newIndexCounts.put(renderType, indexCount);
         }
         mesh.close();
      }
      byteBuffers.values().forEach(ByteBufferBuilder::close);
      this.buffers.values().forEach(GpuBuffer::close);
      this.buffers.clear();
      this.buffers.putAll(newBuffers);
      this.indexCounts.clear();
      this.indexCounts.putAll(newIndexCounts);
      this.meshedPositions.clear();
      this.meshedPositions.addAll(meshed);
      this.empty = newBuffers.isEmpty();
   }

   /** @return true se todas as camadas visiveis couberam no cache. */
   private boolean captureBlockEntity(
      BlockEntity be,
      ItemBlockEntityRenderState state,
      Map<RenderType, BufferBuilder> builders,
      Map<RenderType, ByteBufferBuilder> byteBuffers
   ) {
      List<TransformItemData> transformData = state.transformData;
      List<SlotRenderState> renderData = state.renderData;
      if (transformData == null || renderData == null || transformData.size() != renderData.size()) {
         return false;
      }
      // Pre-checagem: special renderer/foil em qualquer camada visivel tira
      // o BE inteiro do cache (nada de mesh parcial + BER por cima).
      for (int i = 0; i < transformData.size(); i++) {
         TransformItemData datum = transformData.get(i);
         if (!datum.isShown || datum.itemStack.isEmpty()) {
            continue;
         }
         SlotRenderState slot = renderData.get(i);
         if (slot.isBlock) {
            if (slot.blockState != null && slot.blockState.specialRenderer != null) {
               return false;
            }
         } else if (slot.itemState != null) {
            for (int layer = 0; layer < slot.itemState.activeLayerCount; layer++) {
               ItemStackRenderState.LayerRenderState layerState = slot.itemState.layers[layer];
               if (layerState.specialRenderer != null || layerState.foilType != ItemStackRenderState.FoilType.NONE) {
                  return false;
               }
            }
         }
      }

      BlockPos pos = be.getBlockPos();
      PoseStack poseStack = new PoseStack();
      poseStack.translate(pos.getX() - this.chunkPos.getMinBlockX(), pos.getY(), pos.getZ() - this.chunkPos.getMinBlockZ());
      QuadInstance quadInstance = new QuadInstance();
      quadInstance.setOverlayCoords(OverlayTexture.NO_OVERLAY);

      for (int i = 0; i < transformData.size(); i++) {
         TransformItemData datum = transformData.get(i);
         if (!datum.isShown || datum.itemStack.isEmpty()) {
            continue;
         }
         SlotRenderState slot = renderData.get(i);
         poseStack.pushPose();
         // Mesma cadeia do BER (ItemBlockEntityRender.renderItemBlock).
         poseStack.translate(0.5, 0.5, 0.5);
         TextBlockEntityRender.scale(poseStack, datum.scales);
         YuushyaPoseUtils.translate(poseStack, datum.pos);
         TextBlockEntityRender.rotate(poseStack, datum.rot);
         if (slot.isBlock && slot.blockState != null) {
            this.captureBlockSlot(slot.blockState, state, datum, poseStack, quadInstance, builders, byteBuffers);
         } else if (!slot.isBlock && slot.itemState != null) {
            this.captureItemSlot(slot.itemState, state, datum, poseStack, quadInstance, builders, byteBuffers);
         }
         poseStack.popPose();
      }
      return true;
   }

   private void captureBlockSlot(
      BlockModelRenderState blockState,
      ItemBlockEntityRenderState state,
      TransformItemData datum,
      PoseStack poseStack,
      QuadInstance quadInstance,
      Map<RenderType, BufferBuilder> builders,
      Map<RenderType, ByteBufferBuilder> byteBuffers
   ) {
      if (blockState.modelParts == null || blockState.modelParts.isEmpty() || blockState.renderType == null) {
         return;
      }
      int lightCoords = LightCoordsUtil.max(state.lightCoords, blockState.blockLightCoords);
      quadInstance.setLightCoords(lightCoords);
      int[] tints = blockState.tintLayers().toArray(BlockModelRenderState.EMPTY_TINTS);
      BufferBuilder builder = this.builderFor(blockState.renderType, builders, byteBuffers);
      poseStack.pushPose();
      if (blockState.transformation != null) {
         poseStack.mulPose(blockState.transformation);
      }
      for (var part : blockState.modelParts) {
         for (Direction direction : DIRECTIONS) {
            for (BakedQuad quad : part.getQuads(direction)) {
               quadInstance.setColor(this.quadColor(datum.color, tints, quad));
               builder.putBakedQuad(poseStack.last(), quad, quadInstance);
            }
         }
         for (BakedQuad quad : part.getQuads(null)) {
            quadInstance.setColor(this.quadColor(datum.color, tints, quad));
            builder.putBakedQuad(poseStack.last(), quad, quadInstance);
         }
      }
      poseStack.popPose();
   }

   private void captureItemSlot(
      ItemStackRenderState itemState,
      ItemBlockEntityRenderState state,
      TransformItemData datum,
      PoseStack poseStack,
      QuadInstance quadInstance,
      Map<RenderType, BufferBuilder> builders,
      Map<RenderType, ByteBufferBuilder> byteBuffers
   ) {
      quadInstance.setLightCoords(state.lightCoords);
      for (int layer = 0; layer < itemState.activeLayerCount; layer++) {
         ItemStackRenderState.LayerRenderState layerState = itemState.layers[layer];
         int[] tints = layerState.tintLayers().toArray(ItemStackRenderState.LayerRenderState.EMPTY_TINTS);
         poseStack.pushPose();
         // applyTransform do LayerRenderState: itemTransform + localTransform.
         layerState.itemTransform.apply(itemState.displayContext.leftHand(), poseStack.last());
         poseStack.last().mulPose(layerState.localTransform);
         for (BakedQuad quad : layerState.quads.all()) {
            RenderType renderType = quad.materialInfo().itemRenderType();
            quadInstance.setColor(this.quadColor(datum.color, tints, quad));
            this.builderFor(renderType, builders, byteBuffers).putBakedQuad(poseStack.last(), quad, quadInstance);
         }
         poseStack.popPose();
      }
   }

   private int quadColor(int layerColor, int[] tints, BakedQuad quad) {
      int tintIndex = quad.materialInfo().tintIndex();
      int base = layerColor == 0 ? -1 : layerColor;
      return quad.materialInfo().isTinted() && tintIndex >= 0 && tintIndex < tints.length
         ? ARGB.multiply(base, tints[tintIndex])
         : base;
   }

   private BufferBuilder builderFor(
      RenderType renderType, Map<RenderType, BufferBuilder> builders, Map<RenderType, ByteBufferBuilder> byteBuffers
   ) {
      return builders.computeIfAbsent(
         renderType,
         type -> new BufferBuilder(
            byteBuffers.computeIfAbsent(type, t -> new ByteBufferBuilder(786432)), type.primitiveTopology(), type.format()
         )
      );
   }

   /**
    * Fase5.0.4: prepara TODOS os desenhos do frame FORA de qualquer render
    * pass (chamado em LevelRenderEvents.BEFORE_RENDER_PASS, antes do
    * createRenderPass principal, com a camera/modelView do frame ja
    * definidos — mesmo ponto em que o vanilla prepara os PreparedFrame).
    *
    * Auditoria do caminho de desenho (o que era ilegal dentro do passe):
    * - Lighting.updateLevel -> writeToBuffer: movido pro pipeline, fora do
    *   passe, so quando o tipo cardinal da dimensao muda.
    * - createRenderPass aninhado: proibido; o desenho usa o passe principal
    *   capturado pelo LevelRendererMixin (ou passe proprio so no caminho
    *   OIT, onde o evento dispara fora de passe).
    * - RenderType.prepare(): escreve dynamic transforms em memoria mapeada
    *   (sem comando de encoder), mas prepareTextures pode carregar textura
    *   (upload) e criar sampler; fica fora do passe por seguranca.
    * - AutoStorageIndexBuffer.requestIndexCount/getBuffer: ensureStorage
    *   pode criar buffer de indices novo; fora do passe.
    * - RenderSystem.getCompiledPipeline (dentro do drawFromBuffer):
    *   compila shader sob demanda na primeira vez; pre-aquecido aqui fora.
    * Fog/projecao/globals sao apenas vinculados (bindDefaultUniforms le
    * slices que o vanilla ja enviou); nao atualizamos nenhum deles.
    * Classificacao solid/translucent por hasBlending, igual ao
    * SubmitNodeCollection vanilla. Sem sorting de translucidos por
    * distancia (o original resortava no movimento da camera).
    */
   public void prepareDraws(Vec3 cameraPosition) {
      this.preparedDraws.clear();
      this.preparedThisFrame = true;
      if (this.empty || this.dirty) {
         return;
      }
      Minecraft minecraft = Minecraft.getInstance();
      int renderDistance = minecraft.options.getEffectiveRenderDistance() * 16;
      if (cameraPosition.distanceTo(new Vec3(this.chunkPos.getMinBlockX(), cameraPosition.y, this.chunkPos.getMinBlockZ())) > renderDistance) {
         return;
      }
      Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
      modelViewStack.pushMatrix();
      modelViewStack.translate(
         -((float) cameraPosition.x) + this.chunkPos.getMinBlockX(),
         -((float) cameraPosition.y),
         -((float) cameraPosition.z) + this.chunkPos.getMinBlockZ()
      );
      try {
         for (Map.Entry<RenderType, GpuBuffer> entry : this.buffers.entrySet()) {
            RenderType renderType = entry.getKey();
            int indexCount = this.indexCounts.getOrDefault(renderType, 0);
            if (indexCount <= 0) {
               continue;
            }
            // Pre-aquece/compila o pipeline fora do passe; dentro do passe
            // o getCompiledPipeline do drawFromBuffer vira so consulta.
            RenderSystem.getCompiledPipeline(renderType.pipeline());
            RenderSystem.AutoStorageIndexBuffer autoIndices = RenderSystem.getSequentialBuffer(renderType.primitiveTopology());
            autoIndices.requestIndexCount(indexCount);
            StagedVertexBuffer.ExecuteInfo info = new StagedVertexBuffer.ExecuteInfo(
               entry.getValue(), null, autoIndices.type(), 0, 0, indexCount, renderType.primitiveTopology()
            );
            this.preparedDraws
               .computeIfAbsent(renderType.hasBlending(), k -> new ArrayList<>())
               .add(new PreparedDraw(renderType.prepare(), info));
         }
      } finally {
         modelViewStack.popMatrix();
      }
   }

   public boolean wasPreparedThisFrame() {
      return this.preparedThisFrame;
   }

   /** Chamado pelo pipeline apos a fase translucent: proximo frame reprepara. */
   public void clearPrepared() {
      this.preparedDraws.clear();
      this.preparedThisFrame = false;
   }

   /**
    * Desenho PURO dentro do passe: so drawFromBuffer com estado ja
    * preparado fora do passe (prepareDraws) + setupFor (so troca a slice
    * de luz referenciada, CPU). Nenhum writeToBuffer, createRenderPass,
    * prepare, resize de indice ou compilacao aqui dentro.
    *
    * @param pass passe principal capturado; null so no caminho OIT (evento
    *             fora de passe), onde abrir passe proprio no main target e
    *             legal.
    */
   public void render(boolean translucent, RenderPass pass) {
      List<PreparedDraw> draws = this.preparedDraws.get(translucent);
      if (draws == null || draws.isEmpty()) {
         return;
      }
      Minecraft minecraft = Minecraft.getInstance();
      minecraft.gameRenderer.lighting().setupFor(Lighting.Entry.LEVEL);
      if (pass != null) {
         for (PreparedDraw draw : draws) {
            draw.prepared().drawFromBuffer(draw.info(), pass);
         }
      } else {
         var renderTarget = minecraft.gameRenderer.mainRenderTarget();
         try (RenderPass ownPass = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(
               () -> "yuushya cached region",
               renderTarget.getColorTextureView(),
               java.util.Optional.empty(),
               renderTarget.getDepthTextureView(),
               java.util.OptionalDouble.empty()
            )) {
            for (PreparedDraw draw : draws) {
               draw.prepared().drawFromBuffer(draw.info(), ownPass);
            }
         }
      }
   }
}
