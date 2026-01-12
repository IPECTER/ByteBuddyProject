package kr.rtustudio.bbp.agent;

import com.google.common.io.ByteStreams;
import kr.rtustudio.bbp.ByteBuddyProject;
import net.bytebuddy.agent.ByteBuddyAgent;
import net.bytebuddy.dynamic.loading.ClassReloadingStrategy;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.instrument.Instrumentation;
import java.util.logging.Level;

public class Agent {
    private static final String NAME = "kr.rtustudio.bbp.agent.Installer";
    public static final File AGENT_JAR = new File(ByteBuddyProject.instance.getDataFolder(), "agent.jar");

    public static ClassReloadingStrategy installed() {
        return ClassReloadingStrategy.of(getInstrumentation());
    }

    public static Instrumentation getInstrumentation() {
        Instrumentation instrumentation = doGetInstrumentation();
        if (instrumentation == null) throw new IllegalStateException("The agent is not initialized or unavailable");
        return instrumentation;
    }

    public static boolean install() {
        if (doGetInstrumentation() != null)
            return true;
        try {
            if (!copy("agent.jar")) {
                ByteBuddyProject.instance.getLogger().warning("Agent jar copy failed");
                return false;
            }
            ByteBuddyProject.instance.getLogger().info("Installing Java Agent...");
            ByteBuddyAgent.attach(AGENT_JAR, ByteBuddyAgent.ProcessProvider.ForCurrentVm.INSTANCE);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return doGetInstrumentation() != null;
    }

    private static boolean copy(String file) {
        File folder = ByteBuddyProject.instance.getDataFolder();
        if (!folder.exists()) {
            try {
                folder.mkdirs();
            } catch (Exception e) {
                ByteBuddyProject.instance.getLogger().log(Level.WARNING, "Error creating folder " + folder, e);
                return false;
            }
        }
        File result = new File(folder, file);
        if (!result.exists()) {
            try {
                result.createNewFile();
                InputStream in = ByteBuddyProject.instance.getResource(file);
                OutputStream out = new FileOutputStream(result);
                ByteStreams.copy(in, out);
                out.close();
                in.close();
            } catch (Exception e) {
                ByteBuddyProject.instance.getLogger().log(Level.WARNING, "Error copying content " + file, e);
                return false;
            }
        }
        return true;
    }

    private static Instrumentation doGetInstrumentation() {
        try {
            return (Instrumentation) Class.forName(NAME, true, ClassLoader.getSystemClassLoader()).getMethod("getInstrumentation").invoke(null);
        } catch (Exception ex) {
            return null;
        }
    }
}