/*
 * 作者: 黑山大叔
 * 主页: https://space.bilibili.com/19428259
 * github: https://github.com/heiheids
 */
package com.heishandashu.ironfarm.neoforge2641.mixin;

import com.heishandashu.ironfarm.neoforge2641.gui.MerchantStatusButton;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 交易界面：布局重排结束时把「村民状态」按钮对齐好。
 *
 * <p>26.4 删除了 {@code MerchantScreen.init()}，新增了
 * {@code repositionElements()}（窗口缩放、交易列表刷新都会走）。
 * 首次打开由 {@link AbstractContainerScreenMixin} 负责，
 * 这里只负责"重排后跟随位置"。</p>
 */
@Mixin(MerchantScreen.class)
public abstract class MerchantScreenMixin {

    @Inject(method = "repositionElements", at = @At("RETURN"))
    private void ironfarm$repositionStatusButton(CallbackInfo ci) {
        MerchantStatusButton.ensure((MerchantScreen) (Object) this);
    }
}
