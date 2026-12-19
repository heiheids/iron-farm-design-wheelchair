/*
 * 作者: 黑山大叔
 * 主页: https://space.bilibili.com/19428259
 * github: https://github.com/heiheids
 */
package com.heishandashu.ironfarm.neoforge2641.gui;

import com.heishandashu.ironfarm.engine.eval.VillagerReport;
import com.heishandashu.ironfarm.neoforge2641.IronFarmClientState;
import com.heishandashu.ironfarm.neoforge2641.mixin.ScreenInvoker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.villager.Villager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * 交易界面底部「查看村民状态」按钮的装配逻辑（NeoForge 端）。
 *
 * <p>与 fabric-26.4 的同名类逐行一致，唯一差别是：
 * 往界面里加控件走 {@link ScreenInvoker#ironfarm$addRenderableWidget}，
 * 因为 NeoForge 的 AccessTransformer 无法给被泛型覆写的
 * {@code Screen.addRenderableWidget} 提权。</p>
 *
 * <p>26.4 把 {@code MerchantScreen.init()} 删了（改用布局系统），
 * 所以按钮的创建时机改为父类 {@code AbstractContainerScreen.init()} 的尾部，
 * 见 {@code AbstractContainerScreenMixin}。</p>
 */
public final class MerchantStatusButton {

    private static final Logger LOG = LoggerFactory.getLogger("ironfarm");

    /** 每个交易界面一个按钮；界面销毁后自动回收，不泄漏。 */
    private static final Map<MerchantScreen, AbstractWidget> BUTTONS = new WeakHashMap<>();

    private MerchantStatusButton() {
    }

    /**
     * 保证该交易界面有按钮，并把位置对齐到面板下方。
     *
     * @param screen 当前交易界面
     */
    public static void ensure(MerchantScreen screen) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        IronFarmClientState state = IronFarmClientState.get();
        // 交易界面的「看状态」按钮同样受右键开关控制，
        // 否则关掉右键后按钮还在，行为不一致。
        if (!state.settings().canRightClickVillager()) {
            return;
        }

        int vid = findVillager(mc);
        if (vid < 0) {
            return;
        }
        // 只有在引擎里真的扫到过这只村民才给按钮，否则点开是空的
        VillagerReport report = state.reportOf(vid);
        if (report == null) {
            return;
        }

        int bx = screen.leftPos + screen.imageWidth / 2 - 40;
        int by = screen.topPos + screen.imageHeight + 2;

        AbstractWidget existing = BUTTONS.get(screen);
        if (existing != null) {
            existing.setX(bx);
            existing.setY(by);
            return;
        }

        AbstractWidget button = Button.builder(
                        Component.translatable("ironfarm.gui.villager_status"),
                        b -> mc.gui.setScreen(new VillagerStatusScreen(screen, vid)))
                .bounds(bx, by, 80, 16)
                .build();
        BUTTONS.put(screen, button);
        ((ScreenInvoker) screen).ironfarm$addRenderableWidget(button);
        LOG.info("[ironfarm] merchant status button added at ({}, {})", bx, by);
    }

    /** 找最近的、在 8 格内的村民。 */
    private static int findVillager(Minecraft mc) {
        Villager nearest = null;
        double best = Double.MAX_VALUE;
        for (Villager v : mc.level.getEntitiesOfClass(
                Villager.class, mc.player.getBoundingBox().inflate(8.0))) {
            double d = v.distanceToSqr(mc.player);
            if (d < best) {
                best = d;
                nearest = v;
            }
        }
        return nearest == null ? -1 : nearest.getId();
    }
}
