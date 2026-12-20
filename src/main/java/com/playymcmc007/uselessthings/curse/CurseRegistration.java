package com.playymcmc007.uselessthings.curse;

import com.playymcmc007.uselessthings.ModItems;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * 把 {@link CurseRule} 注册到 Curios API。
 * <p>
 * 本类是"隔离层"：它自己不含任何 Curios 类型，注册动作整段通过反射完成。
 * 原因很微妙——这个 Forge 模组类加载器会在类定义阶段就把常量池里的类型解析掉，
 * 所以只要某个类的字节码里出现 Curios 的类型引用，缺前置时就会抛
 * {@code NoClassDefFoundError}，哪怕那段代码永远执行不到。
 * 反射拿到的 {@code Class}/{@code MethodHandle} 不产生编译期类型引用，因此是安全的。
 */
public final class CurseRegistration {

    private CurseRegistration() {
    }

    /** 是否存在 Curios API。 */
    public static boolean curiosPresent() {
        return CurseCuriosCompat.isCuriosLoaded();
    }

    /** 在 FMLCommonSetupEvent 里调用（必须在主线程上执行，调用点已经包在 enqueueWork 内）。 */
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        registerCurio();
    }

    private static void registerCurio() {
        if (!curiosPresent()) {
            return;
        }
        try {
            // CuriosApi.class 必须用类名字符串取，不能写成 CuriosApi.class 字面量
            Class<?> api = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            Class<?> curioItem = Class.forName("top.theillusivec4.curios.api.type.capability.ICurioItem");
            Class<?> ruleClass = Class.forName(
                    "com.playymcmc007.uselessthings.curse.CurseRule");
            Object rule = ruleClass.getDeclaredConstructor().newInstance();
            MethodHandle register = MethodHandles.publicLookup().findStatic(
                    api, "registerCurio",
                    MethodType.methodType(void.class, net.minecraft.world.item.Item.class, curioItem));
            register.invoke(ModItems.CONTRADICTION_CURSE.get(), rule);
            com.playymcmc007.uselessthings.UselessThings.LOGGER.info(
                    "[Curse] contradiction_curse registered as a curio (any slot)");
        } catch (Throwable t) {
            // 注册失败只影响"能不能戴上"，绝不能让整个模组加载失败
            com.playymcmc007.uselessthings.UselessThings.LOGGER.error(
                    "Failed to register the Curse of Contradiction as a curio", t);
        }
    }
}
