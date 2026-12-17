package com.yuushya.modelling.gui.engrave;

import com.yuushya.modelling.Yuushya;
import com.yuushya.modelling.utils.YuushyaPaths;
import com.yuushya.modelling.utils.ShareUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.RegistryAccess;

public class EngraveItemResultLoader {
   public static final Map<String, EngraveItemResult> ITEMBLOCK_ITEM_MAP = new HashMap<>();

   public static void load(RegistryAccess registryAccess) {
      if (Files.exists(YuushyaPaths.ITEM_PATH)) {
         try {
            load(YuushyaPaths.ITEM_PATH, registryAccess);
         } catch (IOException var2) {
            Yuushya.LOG_LOGGER.error(var2);
         }
      }
   }

   public static boolean isZip(Path basePath) {
      return basePath.toString().endsWith(".zip");
   }

   private static void loadZip(Path path, RegistryAccess registryAccess) {
      try (FileSystem fileSystem = FileSystems.newFileSystem(path)) {
         load(fileSystem.getPath("."), registryAccess);
      } catch (IOException var7) {
         Yuushya.LOG_LOGGER.error(var7);
      }
   }

   private static void load(final Path path, final RegistryAccess registryAccess) throws IOException {
      Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
         public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
            if (EngraveItemResultLoader.isZip(file)) {
               EngraveItemResultLoader.loadZip(file, registryAccess);
            } else if (file.getFileName().toString().endsWith(".json")) {
               String name = path.relativize(file).toString().replaceAll(".json", "");
               String fileString = Files.readString(file);

               try {
                  ShareUtils.ShareItemInformation information = ShareUtils.fromItems(fileString);
                  EngraveItemResultLoader.ITEMBLOCK_ITEM_MAP.put(name, new EngraveItemResult(name, information, registryAccess));
               } catch (Exception var6) {
                  var6.printStackTrace();
               }
            }

            return FileVisitResult.CONTINUE;
         }
      });
   }

   public static void saveItem(String string, String name, RegistryAccess registryAccess) throws IOException {
      ShareUtils.ShareItemInformation information = ShareUtils.fromItems(string);
      ITEMBLOCK_ITEM_MAP.put(name, new EngraveItemResult(name, information, registryAccess));
      Path out = YuushyaPaths.ITEM_PATH.resolve(name + ".json");
      if (!Files.exists(out)) {
         if (!Files.exists(out.getParent())) {
            Files.createDirectories(out.getParent());
         }

         Files.createFile(out);
      }

      if (Files.exists(out)) {
         Files.writeString(out, string, StandardCharsets.UTF_8);
      }
   }
}
