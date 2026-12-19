/*
 * 作者: 黑山大叔
 * 主页: https://space.bilibili.com/19428259
 * github: https://github.com/heiheids
 */
package com.heishandashu.ironfarm.fabric2641.mixin;

import com.heishandashu.ironfarm.fabric2641.gui.MerchantStatusButton;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 所有容器界面 {@code init()} 结束时挂按钮（只对交易界面生效）。
 *
 * <p><b>为什么注在父类：</b>MC 26.4 把 {@code MerchantScreen.init()} 删了，
 * 界面首次打开只会走 {@code AbstractContainerScreen.init()}。
 * 若只注入子类，Mixin 会报"找不到 targets matching 'init'"。
 * 注入父类后按 {@code instanceof MerchantScreen} 过滤，
 * 其它容器界面完全不受影响。</p>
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
