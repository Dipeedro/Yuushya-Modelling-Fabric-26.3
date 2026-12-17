package com.yuushya.modelling.client.anvilcraft.rendering;

import com.yuushya.modelling.blockentity.itemblock.ItemBlockEntity;
import com.yuushya.modelling.blockentity.transformData.TransformItemData;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.yuushya.modelling.compat.IrisSupport;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fase 5: pipeline de render cacheado do itemblock (regioes por chunk,
 * geometria capturada uma vez e redesenhada de GpuBuffer proprio; ver
 * CachedRegion). No original NeoForge ele era o caminho default
 * (enableSpecialRender=false) e a invalidacao vinha do
 * AddSectionGeometryEvent; aqui a invalidacao e por hash dos dados da
 * camada conferido no extract de cada frame + safeSet das telas.
 *
 * Fase 5.1 (2.4.2+fabric.1): cache LIGADO por padrao, validado no pack
 * do Pedro (gate active, visual OK); -Dyuushya.cachedRender=false desliga.
 * Continua exigindo nenhum shaderpack do Iris EM USO (fase5.0.1:
 * Iris presente mas sem shaderpack permite o cache — a fase5.0 desligava
 * com Iris apenas presente, entao no pack com Iris o opt-in nunca
 * ativava), e (sem Sodium ou com o mixin de supressao do Sodium
 * confirmado rodando). O gate de shaderpack e consultado em isActive()
 * (estado com cache de 100 ms em IrisSupport), nao congelado no
 * updateLevel: ligar shaderpack no meio da sessao desliga o cache e o BER
 * comum volta a desenhar; desligar reabre o gate e as regioes sao
 * marcadas sujas para recapturar (BER cobre os frames de transicao). BER
 * so e suprimido para BE ja presente no mesh e sem mudanca de dados;
 * qualquer excecao desliga o pipeline na hora e o BER volta no frame
 * seguinte. Bloco invisivel por causa do cache nao e um estado possivel
 * por construcao: supressao e desenho andam juntos (so desenha regiao com
 * BE suprimido neste frame).
 */
public class CachedBERenderingPipeline {
   private static final Logger LOGGER = LoggerFactory.getLogger("yuushya_modelling");
   private static final boolean ENABLED = !"false".equalsIgnoreCase(System.getProperty("yuushya.cachedRender"));
   private static @Nullable CachedBERenderingPipeline instance;
   /** Ligado pelo SodiumMixin quando ele de fato roda no pack. */
   public static volatile boolean sodiumSuppressionConfirmed = false;
   /**
    * Passe principal do nivel, capturado pelo LevelRendererMixin em
    * executeSolid/executeClassicTransparency (fase5.0.4). Null fora do
    * passe (ex.: AFTER_TRANSLUCENT_FEATURES no RETURN do executeOit).
    */
   private static @Nullable RenderPass currentPass = null;

   public static void setCurrentPass(RenderPass pass) {
      currentPass = pass;
   }

   public static void clearCurrentPass(RenderPass pass) {
      if (currentPass == pass) {
         currentPass = null;
      }
   }

   private final ClientLevel level;
   private final Map<ChunkPos, CachedRegion> regions = new HashMap<>();
   private final Map<BlockPos, Integer> dataHashes = new HashMap<>();
   private final Set<BlockPos> suppressedThisFrame = new HashSet<>();
   private boolean failed = false;
   /** Ultimo tipo cardinal aplicado ao Lighting (fase5.0.4). */
   private @Nullable CardinalLighting.Type lastLightingType = null;
   /** Ultimo motivo do gate logado; log so quando muda (sem spam por frame). */
   private @Nullable String lastGateReason = null;

   private CachedBERenderingPipeline(ClientLevel level) {
      this.level = level;
   }

   public static void create() {
      // Uma linha por abertura do jogo, para conferir no latest.log.
      // Nao consulta shaderpack aqui: o Iris pode ainda estar
      // inicializando; a consulta comeca no updateLevel/isActive.
      LOGGER.info(
         "Yuushya cached render: enabled={} (default on; -Dyuushya.cachedRender=false desliga), irisPresent={}, sodiumPresent={}{}",
         ENABLED,
         IrisSupport.isIrisPresent(),
         IrisSupport.isSodiumPresent(),
         ENABLED ? "" : " — cache desligado via -Dyuushya.cachedRender=false, BER comum desenha; overlay dentro do bloco continua ativo"
      );
   }

   public static void updateLevel(@Nullable ClientLevel level) {
      if (instance != null) {
         instance.releaseBuffers();
         instance = null;
      }
      if (level == null) {
         if (ENABLED) {
            LOGGER.info("Yuushya cached render: sem nivel, pipeline liberado");
         }
         return;
      }
      if (!ENABLED) {
         LOGGER.info("Yuushya cached render: pipeline nao instanciado (cache desligado via propriedade), BER comum desenha");
         return;
      }
      // fase5.0.1: instancia mesmo com Iris presente e mesmo com
      // shaderpack em uso — quem decide desenhar/suprimir e o gate de
      // isActive(), consultado continuamente. Assim trocar o shaderpack
      // no meio da sessao liga/desliga o cache sem relogar, e os eventos
      // de chunk/remocao continuam alimentando as regioes.
      instance = new CachedBERenderingPipeline(level);
      LOGGER.info(
         "Yuushya cached render: pipeline instanciado (enabled=true, irisPresent={}, shaderPack={}, sodiumPresent={}, sodiumSuppressionConfirmed={})",
         IrisSupport.isIrisPresent(),
         IrisSupport.shaderPackStateForLog(),
         IrisSupport.isSodiumPresent(),
         sodiumSuppressionConfirmed
      );
      instance.isActive();
   }

   public static @Nullable CachedBERenderingPipeline getInstance() {
      return instance;
   }

   /**
    * Cache pode desenhar/suprimir agora? Gate completo, consultado no
    * extract de cada BE e em cada fase de desenho:
    * nao falhou + sem shaderpack em uso (Iris presente sem shaderpack
    * passa; estado desconhecido por falha de reflexao nao passa) +
    * (sem Sodium ou supressao do Sodium confirmada). Loga so quando o
    * motivo muda. Ao reabrir depois de shaderpack, marca as regioes
    * sujas: recaptura no estado atual, BER cobre a transicao.
    */
   public boolean isActive() {
      String reason;
      if (this.failed) {
         reason = "failed";
      } else if (IrisSupport.isShaderPackInUse()) {
         reason = IrisSupport.isShaderPackStateKnown() ? "shaderpack-in-use" : "shaderpack-unknown";
      } else if (IrisSupport.isSodiumPresent() && !sodiumSuppressionConfirmed) {
         reason = "sodium-suppression-unconfirmed";
      } else {
         reason = "active";
      }
      if (!reason.equals(this.lastGateReason)) {
         String previous = this.lastGateReason;
         this.lastGateReason = reason;
         LOGGER.info(
            "Yuushya cached render: gate {} (irisPresent={}, shaderPack={}, sodiumPresent={}, sodiumSuppressionConfirmed={})",
            reason,
            IrisSupport.isIrisPresent(),
            IrisSupport.shaderPackStateForLog(),
            IrisSupport.isSodiumPresent(),
            sodiumSuppressionConfirmed
         );
         if ("active".equals(reason)
            && ("shaderpack-in-use".equals(previous) || "shaderpack-unknown".equals(previous))) {
            this.regions.values().forEach(CachedRegion::forcedUpdate);
         }
      }
      return "active".equals(reason);
   }

   public CachedRegion getRenderRegion(ChunkPos chunkPos) {
      return this.regions.computeIfAbsent(chunkPos, CachedRegion::new);
   }

   /**
    * Chamado no extract (vanilla ou Sodium) para cada itemblock em modo
    * cacheado. Retorna true se o BER deve ser suprimido neste frame (BE ja
    * esta no mesh, dados inalterados) — e so entao a regiao desenha.
    */
   public boolean trySuppress(BlockEntity be) {
      if (!this.isActive() || !(be instanceof ItemBlockEntity itemBlock)) {
         return false;
      }
      try {
         CachedRegion region = this.getRenderRegion(ChunkPos.containing(be.getBlockPos()));
         region.addIfPossible(be);
         int hash = dataHash(itemBlock);
         Integer previous = this.dataHashes.put(be.getBlockPos(), hash);
         if (previous == null || previous != hash) {
            region.markDirty();
         }
         if (region.isMeshed(be.getBlockPos())) {
            this.suppressedThisFrame.add(be.getBlockPos());
            return true;
         }
         return false;
      } catch (Throwable t) {
         this.fail(t);
         return false;
      }
   }

   private static int dataHash(ItemBlockEntity be) {
      int hash = be.getBlockState().hashCode();
      for (TransformItemData datum : be.getTransformData()) {
         ItemStack stack = datum.itemStack;
         hash = Objects.hash(
            hash,
            datum.pos.x, datum.pos.y, datum.pos.z,
            datum.rot.x, datum.rot.y, datum.rot.z,
            datum.scales.x, datum.scales.y, datum.scales.z,
            datum.color, datum.isShown, datum.enableBlock,
            stack.getItem(), stack.getComponents()
         );
      }
      return hash;
   }

   public void blockRemoved(BlockEntity be) {
      this.dataHashes.remove(be.getBlockPos());
      CachedRegion region = this.regions.get(ChunkPos.containing(be.getBlockPos()));
      if (region != null) {
         region.blockRemoved(be);
      }
   }

   public void update(BlockEntity be) {
      this.getRenderRegion(ChunkPos.containing(be.getBlockPos())).addIfPossible(be);
      this.forcedUpdate(be.getBlockPos());
   }

   public void updateFromNetwork(ChunkPos chunkPos, Collection<BlockPos> entityPos) {
      CachedRegion region = this.getRenderRegion(chunkPos);
      for (BlockPos pos : entityPos) {
         BlockEntity be = this.level.getBlockEntity(pos);
         if (be != null) {
            region.addIfPossible(be);
         }
      }
      region.markDirty();
   }

   public void forcedUpdate(BlockPos pos) {
      this.getRenderRegion(ChunkPos.containing(pos)).forcedUpdate();
   }

   public void forcedUpdate() {
      this.regions.values().forEach(CachedRegion::forcedUpdate);
   }

   /** Drena o safeSet das telas (edicao fechada = regiao suja). */
   public void runTasks() {
      Set<ChunkPos> safeSet = CachedModeClient.INSTANCE.safeSet;
      if (!safeSet.isEmpty()) {
         safeSet.forEach(chunkPos -> this.getRenderRegion(chunkPos).markDirty());
         safeSet.clear();
      }
   }

   /**
    * fase5.0.3: rebuild (upload via writeToBuffer) FORA de qualquer render
    * pass, no fim do tick do cliente (ClientTickEvents.END_CLIENT_TICK,
    * render thread, nenhum passe aberto). Antes o rebuild rodava dentro de
    * render(false), chamado por AFTER_SOLID_FEATURES dentro do passe
    * principal do nivel, e o renderpearl lancava IllegalStateException
    * ("Close the existing render pass before performing additional
    * commands") no primeiro frame com regiao suja — gate active seguido de
    * falha imediata no log do Pedro. Regiao suja aguardando rebuild nao
    * suprime BER (isMeshed exige !dirty), entao o BER comum desenha ate o
    * upload completar: sem invisivel, sem dobrado.
    */
   public void rebuildDirtyRegions() {
      if (!this.isActive()) {
         return;
      }
      try {
         this.runTasks();
         Vec3 cameraPosition = Minecraft.getInstance().gameRenderer.mainCamera().position();
         for (CachedRegion region : this.regions.values()) {
            if (region.isDirty()) {
               region.rebuild(cameraPosition);
            }
         }
      } catch (Throwable t) {
         this.fail(t);
      }
   }

   /**
    * Fase5.0.4: tudo que escreve buffer/uniform ou cria recurso roda aqui,
    * FORA de qualquer render pass, a cada frame em
    * LevelRenderEvents.BEFORE_RENDER_PASS (antes do createRenderPass
    * principal, camera/modelView do frame ja definidos):
    * - Lighting.updateLevel (writeToBuffer ilegal dentro do passe — foi o
    *   crash da fase5.0.3): os valores so dependem do tipo cardinal da
    *   dimensao, entao atualiza so quando ele muda; checado todo frame
    *   aqui fora, sem perda de frescor.
    * - CachedRegion.prepareDraws: RenderType.prepare, indice sequencial e
    *   pre-aquecimento de pipeline compilado das regioes com BE suprimido
    *   neste frame (extract ja rodou quando este evento dispara).
    */
   public void prepareFrame() {
      if (!this.isActive()) {
         return;
      }
      try {
         this.runTasks();
         Minecraft minecraft = Minecraft.getInstance();
         CardinalLighting.Type lightingType = this.level.dimensionType().cardinalLightType();
         if (lightingType != this.lastLightingType) {
            Lighting lighting = minecraft.gameRenderer.lighting();
            lighting.setupFor(Lighting.Entry.LEVEL);
            lighting.updateLevel(lightingType);
            this.lastLightingType = lightingType;
         }
         Vec3 cameraPosition = minecraft.gameRenderer.mainCamera().position();
         Set<ChunkPos> chunks = new HashSet<>();
         for (BlockPos pos : this.suppressedThisFrame) {
            chunks.add(ChunkPos.containing(pos));
         }
         for (ChunkPos chunkPos : chunks) {
            CachedRegion region = this.regions.get(chunkPos);
            if (region != null && !region.isDirty()) {
               region.prepareDraws(cameraPosition);
            }
         }
      } catch (Throwable t) {
         this.fail(t);
      }
   }

   /**
    * Desenha a fase (solid/translucent) com drawFromBuffer PURO no passe
    * principal capturado. NUNCA reconstroi nem prepara aqui: este metodo
    * roda dentro do passe principal do nivel
    * (AFTER_SOLID_FEATURES/AFTER_TRANSLUCENT_FEATURES) e writeToBuffer,
    * createRenderPass aninhado e criacao de recurso nesse ponto sao
    * ilegais no renderpearl (fases 5.0.3/5.0.4). So desenha regiao que
    * teve BE suprimido neste frame — se nenhum mixin de extract rodou
    * (ex.: Sodium sem supressao), nada desenha e o BER, que nao foi
    * suprimido, ja cuidou da geometria. Se havia BE suprimido mas nada
    * foi preparado (BEFORE_RENDER_PASS nao disparou), falha o pipeline:
    * BER volta no frame seguinte em vez de bloco invisivel repetido.
    * Com OIT, AFTER_TRANSLUCENT_FEATURES dispara fora de passe
    * (currentPass null) e a regiao abre passe proprio, legal ali.
    */
   public void render(boolean translucent) {
      if (!this.isActive()) {
         this.suppressedThisFrame.clear();
         return;
      }
      try {
         Set<ChunkPos> chunks = new HashSet<>();
         for (BlockPos pos : this.suppressedThisFrame) {
            chunks.add(ChunkPos.containing(pos));
         }
         boolean anyPrepared = false;
         for (ChunkPos chunkPos : chunks) {
            CachedRegion region = this.regions.get(chunkPos);
            if (region != null && !region.isDirty()) {
               anyPrepared |= region.wasPreparedThisFrame();
               region.render(translucent, currentPass);
            }
         }
         if (!translucent && !chunks.isEmpty() && !anyPrepared) {
            throw new IllegalStateException(
               "BE suprimido mas nenhum desenho preparado (BEFORE_RENDER_PASS nao disparou?)"
            );
         }
      } catch (Throwable t) {
         this.fail(t);
      } finally {
         if (translucent) {
            this.suppressedThisFrame.clear();
            this.regions.values().forEach(CachedRegion::clearPrepared);
         }
      }
   }

   private void fail(Throwable t) {
      if (!this.failed) {
         this.failed = true;
         LOGGER.error("Yuushya cached render falhou; desligando o cache e voltando pro BER comum", t);
      }
      this.suppressedThisFrame.clear();
   }

   public void releaseBuffers() {
      this.regions.values().forEach(CachedRegion::releaseBuffers);
      this.regions.clear();
      this.dataHashes.clear();
      this.suppressedThisFrame.clear();
   }

   public static void onCameraPos(Vec3 pos) {
      // Original: resort de translucidos no movimento da camera. Sem sorting
      // nesta etapa, nada a fazer.
   }

   public static void onFramePre() {
      if (instance != null) {
         instance.runTasks();
      }
   }

   public static void onSectionGeometry(Level level, BlockPos sectionOrigin) {
      if (instance != null && level == instance.level) {
         instance.getRenderRegion(ChunkPos.containing(sectionOrigin)).markDirty();
      }
   }
}
