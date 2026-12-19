/*
 * 作者: 黑山大叔
 * 主页: https://space.bilibili.com/19428259
 * github: https://github.com/heiheids
 */
package com.heishandashu.ironfarm.fabric2641.mixin;

import com.heishandashu.ironfarm.fabric2641.gui.MerchantStatusButton;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 交易界面：在布局重排结束时把「村民状态」按钮对齐好。
 *
 * <p><b>26.4 的坑：</b>26.3 的 {@code MerchantScreen} 自己覆写了 {@code init()}，
 * 26.4 删掉了它（改用 {@code ScrollableLayout} 布局系统）。
 * 继续写 {@code @Inject(method = "init")} 会让 Mixin 在客户端 Bootstrap 阶段抛</p>
 *
 * <pre>
 * InvalidInjectionException: Critical injection failure: @Inject annotation on
 * ironfarm$addStatusButton could not find any targets matching 'init'
 * </pre>
 *
 * <p>而 {@code init} 并没有消失，只是上移到了 {@code AbstractContainerScreen}，
 * 见 {@link AbstractContainerScreenMixin}。本类只负责"重排后跟随位置"。</p>
 */
@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin {

    @Inject(method = "repositionElements", at = @At("RETURN"))
    private void ironfarm$repositionStatusButton(CallbackInfo ci) {
        MerchantStatusButton.ensure((MerchantScreen) (Object) this);
    }
}
