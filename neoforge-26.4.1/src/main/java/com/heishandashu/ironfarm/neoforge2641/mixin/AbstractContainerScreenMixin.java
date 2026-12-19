/*
 * 作者: 黑山大叔
 * 主页: https://space.bilibili.com/19428259
 * github: https://github.com/heiheids
 */
package com.heishandashu.ironfarm.neoforge2641.mixin;

import com.heishandashu.ironfarm.neoforge2641.gui.MerchantStatusButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 所有容器界面 {@code init()} 结束时挂按钮（只对交易界面生效）。
 *
 * <p>MC 26.4 删除了 {@code MerchantScreen.init()}，界面首次打开只走
 * {@code AbstractContainerScreen.init()}。若继续注入子类的 {@code init}，
 * Mixin 会抛 {@code InvalidInjectionException: could not find any targets
 * matching 'init'}，客户端在 Bootstrap 阶段直接崩溃。</p>
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Inject(method = "init", at = @At("RETURN"))
    private void ironfarm$afterContainerInit(CallbackInfo ci) {
        if ((Object) this instanceof MerchantScreen merchantScreen) {
            MerchantStatusButton.ensure(merchantScreen);
        }
    }
}
