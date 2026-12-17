package com.yuushya.modelling.compat;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fase 5 / correcao fase5.0.1: deteccao de Iris/Oculus e Sodium SEM
 * dependencia de compilacao neles (nenhum jar dos dois esta no cache de
 * build; baixar dependencia nova geraria dominio novo).
 *
 * O gate do pipeline cacheado NAO e mais "Iris presente = cache desligado"
 * (fase5.0: no pack com Iris instalado o cache nunca ativava, mesmo sem
 * shaderpack). O gate correto e o mesmo do original NeoForge
 * (IrisSupport.isShaderEnabled): shaderpack EM USO desliga o cache; Iris
 * presente mas sem shaderpack permite o cache (opt-in continua
 * obrigatorio, ver CachedBERenderingPipeline).
 *
 * A consulta usa, por reflexao, a API publica que o original usava
 * diretamente: net.irisshaders.iris.api.v0.IrisApi.getInstance()
 * .isShaderPackInUse(). Os Method sao resolvidos uma vez (lazy, na
 * primeira consulta) e o resultado fica em cache por
 * {@link #SHADER_STATE_TTL_MS} ms, para isActive() poder consultar a cada
 * frame/BE sem reflexao pesada repetida — e ainda assim enxergar troca de
 * shaderpack no meio da sessao (a troca no Iris passa por tela de reload,
 * bem mais longa que o TTL; no pior caso o estado fica velho por ate
 * 100 ms).
 *
 * Postura conservadora em qualquer falha: se a reflexao nao resolver ou a
 * chamada falhar, isShaderPackInUse() retorna true (cache desligado, BER
 * comum desenha) e nunca lanca excecao. Falha de resolucao (classe/metodo
 * ausente: a API mudou de forma) trava pelo resto da sessao; falha de
 * chamada (ex.: getInstance() ainda null na inicializacao) e re-tentada
 * depois do TTL. isShaderPackStateKnown() distingue "shaderpack em uso"
 * de "nao deu para saber" para o log.
 */
public class IrisSupport {
   private static final Logger LOGGER = LoggerFactory.getLogger("yuushya_modelling");
   private static final boolean IRIS_PRESENT =
      FabricLoader.getInstance().isModLoaded("iris") || FabricLoader.getInstance().isModLoaded("oculus");
   private static final boolean SODIUM_PRESENT = FabricLoader.getInstance().isModLoaded("sodium");

   /** Validade do estado de shaderpack em cache; ver javadoc da classe. */
   private static final long SHADER_STATE_TTL_MS = 100L;

   // Reflexao resolvida uma vez; null ate a primeira consulta com Iris presente.
   private static volatile Method irisApiGetInstance;
   private static volatile Method irisApiIsShaderPackInUse;
   /** Resolucao falhou de forma definitiva (API ausente/mudou): nao re-tentar. */
   private static volatile boolean reflectionBroken = false;
   private static volatile boolean reflectionFailureLogged = false;

   // Ultimo estado conhecido; comeca conservador (em uso / desconhecido).
   private static volatile boolean cachedShaderPackInUse = true;
   private static volatile boolean cachedShaderStateKnown = false;
   private static volatile long cachedShaderStateAtMs = 0L;

   public static boolean isIrisPresent() {
      return IRIS_PRESENT;
   }

   public static boolean isSodiumPresent() {
      return SODIUM_PRESENT;
   }

   /**
    * Shaderpack em uso agora? Sem Iris: false. Com Iris: consulta a API
    * publica por reflexao (cache de {@link #SHADER_STATE_TTL_MS} ms).
    * Qualquer falha retorna true (conservador: cache desligado).
    */
   public static boolean isShaderPackInUse() {
      if (!IRIS_PRESENT) {
         return false;
      }
      refreshShaderStateIfStale();
      return cachedShaderPackInUse;
   }

   /**
    * O ultimo estado de shaderpack veio de uma consulta que funcionou?
    * Sem Iris: true (sabidamente sem shaderpack). Com Iris e reflexao
    * falhando: false — isShaderPackInUse() esta no conservador true.
    */
   public static boolean isShaderPackStateKnown() {
      if (!IRIS_PRESENT) {
         return true;
      }
      refreshShaderStateIfStale();
      return cachedShaderStateKnown;
   }

   /** Estado do shaderpack em texto curto, para log. */
   public static String shaderPackStateForLog() {
      if (!IRIS_PRESENT) {
         return "iris-absent";
      }
      refreshShaderStateIfStale();
      if (!cachedShaderStateKnown) {
         return "unknown(reflection-failed,treated-as-in-use)";
      }
      return cachedShaderPackInUse ? "in-use" : "not-in-use";
   }

   private static void refreshShaderStateIfStale() {
      long now = System.currentTimeMillis();
      if (now - cachedShaderStateAtMs < SHADER_STATE_TTL_MS) {
         return;
      }
      synchronized (IrisSupport.class) {
         now = System.currentTimeMillis();
         if (now - cachedShaderStateAtMs < SHADER_STATE_TTL_MS) {
            return;
         }
         // Marca antes de consultar: mesmo falhando, so re-tenta apos o TTL.
         cachedShaderStateAtMs = now;
         if (reflectionBroken) {
            cachedShaderPackInUse = true;
            cachedShaderStateKnown = false;
            return;
         }
         try {
            if (irisApiGetInstance == null) {
               resolveIrisApi();
            }
            Object api = irisApiGetInstance.invoke(null);
            if (api == null) {
               // Iris ainda inicializando: desconhecido por ora, re-tenta
               // depois do TTL (nao trava a sessao).
               cachedShaderPackInUse = true;
               cachedShaderStateKnown = false;
               logReflectionFailureOnce("IrisApi.getInstance() retornou null");
               return;
            }
            Object inUse = irisApiIsShaderPackInUse.invoke(api);
            if (!(inUse instanceof Boolean)) {
               cachedShaderPackInUse = true;
               cachedShaderStateKnown = false;
               logReflectionFailureOnce("IrisApi.isShaderPackInUse() retornou " + inUse);
               return;
            }
            cachedShaderPackInUse = (Boolean) inUse;
            cachedShaderStateKnown = true;
         } catch (Throwable t) {
            // Conservador sempre; nunca crash por causa do gate.
            cachedShaderPackInUse = true;
            cachedShaderStateKnown = false;
            Throwable cause = t instanceof InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
            logReflectionFailureOnce(cause.toString());
            if (t instanceof ClassNotFoundException
               || t instanceof NoSuchMethodException
               || t instanceof LinkageError) {
               // A API nao esta onde o original a usava: nao vai aparecer
               // no meio da sessao. Trava no conservador.
               reflectionBroken = true;
            }
         }
      }
   }

   private static void resolveIrisApi() throws ClassNotFoundException, NoSuchMethodException {
      Class<?> irisApi = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
      Method getInstance = irisApi.getMethod("getInstance");
      Method isShaderPackInUse = irisApi.getMethod("isShaderPackInUse");
      // API publica: normalmente nao precisa; se falhar, o invoke decide.
      try {
         getInstance.setAccessible(true);
         isShaderPackInUse.setAccessible(true);
      } catch (Throwable ignored) {
      }
      irisApiIsShaderPackInUse = isShaderPackInUse;
      irisApiGetInstance = getInstance;
   }

   private static void logReflectionFailureOnce(String detail) {
      if (!reflectionFailureLogged) {
         reflectionFailureLogged = true;
         LOGGER.warn(
            "Yuushya cached render: nao consegui consultar o shaderpack do Iris por reflexao ({}); "
               + "tratando como shaderpack em uso (cache desligado, BER comum desenha)",
            detail
         );
      }
   }
}
