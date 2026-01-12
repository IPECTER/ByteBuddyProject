package kr.rtustudio.bbp;

import kr.rtustudio.bbp.agent.Agent;
import net.bytebuddy.ByteBuddy;
import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.agent.builder.ResettableClassFileTransformer;
import net.bytebuddy.asm.Advice;
import net.bytebuddy.matcher.ElementMatchers;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.logging.Level;

import static net.bytebuddy.matcher.ElementMatchers.takesArguments;

public class ByteBuddyProject extends JavaPlugin {

    public static volatile ByteBuddyProject instance;

    private final ByteBuddy buddy = new ByteBuddy();
    private ResettableClassFileTransformer transformer;

    @Override
    public void onLoad() {
        instance = this;
    }

    @Override
    public void onEnable() {
        boolean installed = Agent.install();
        if (!installed) {
            getLogger().warning("Failed to install ByteBuddy agent");
            return;
        }
        try {
            System.out.println("Injecting Bukkit");
            buddy.redefine(ServerLevel.class)
                    .visit(Advice.to(ServerLevelAdvice.class).on(ElementMatchers.isConstructor().and(takesArguments(
                            MinecraftServer.class, Executor.class, LevelStorageSource.LevelStorageAccess.class, PrimaryLevelData.class,
                            ResourceKey.class, LevelStem.class, ChunkProgressListener.class, boolean.class, long.class, List.class,
                            boolean.class, RandomSequences.class, World.Environment.class, ChunkGenerator.class, BiomeProvider.class))))
                    .make()
                    .load(ServerLevel.class.getClassLoader(), Agent.installed());
//            buddy.redefine(Bukkit.class)
//                    .visit(Advice.to(BukkitAdvice.class).on(named("getEntity").and(takesArguments(UUID.class))))
//                    .make()
//                    .load(Bukkit.class.getClassLoader(), Agent.installed());
        } catch (Throwable e) {
            getLogger().warning("Failed to inject Bukkit");
            e.printStackTrace();
        }

        System.out.println("Injected Bukkit.");
    }

    @Override
    public void onDisable() {
        if (transformer != null) {
            transformer.reset(Agent.getInstrumentation(), AgentBuilder.RedefinitionStrategy.RETRANSFORMATION);
            transformer = null;
        }
    }

    private static class ServerLevelAdvice {
        @Advice.OnMethodEnter
        static void enter(
                @Advice.Argument(0) MinecraftServer server,
                @Advice.Argument(3) PrimaryLevelData levelData,
                @Advice.Argument(value = 5, readOnly = false) LevelStem levelStem,
                @Advice.Argument(12) World.Environment env,
                @Advice.Argument(value = 13) ChunkGenerator gen
        ) {
            Bukkit.getLogger().log(Level.INFO, () -> "[ByteBuddy] ServerLevel constructor called: " + server + ", " + levelData + ", " + levelStem + ", " + env + ", " + gen);
        }
    }

    private static class BukkitAdvice {
        @Advice.OnMethodEnter
        static void enter(@Advice.Argument(0) UUID uuid) {

        }
    }

}