package com.req32.smeltpick.client;

import com.req32.smeltpick.config.SmeltPickConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * 设置界面：一个配方模式开关 + 保存 / 重置 / 完成。
 *
 * <p>用原版 Button + Screen，所以点击音效、Tab 焦点、高 GUI 缩放都是原版手感。</p>
 */
public class SmeltPickConfigScreen extends Screen {

    private static final int BTN_W = 240;
    private static final int BTN_H = 20;

    private Button modeButton;
    private Button saveButton;
    private Button resetButton;
    private Button doneButton;

    private long savedAt = 0L;
    private String statusText = "";

    public SmeltPickConfigScreen() {
        super(Component.literal("熔炼附魔 · 设置"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = this.height / 2 - 56;

        modeButton = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            SmeltPickConfig cfg = SmeltPickConfig.get();
            cfg.useBlastFurnace = !cfg.useBlastFurnace;
            refreshLabels();
        }).bounds(centerX - BTN_W / 2, top, BTN_W, BTN_H + 4).build());

        int rowY = top + BTN_H + 34;
        int thirdW = (BTN_W - 16) / 3;

        saveButton = this.addRenderableWidget(Button.builder(Component.literal("保存"), b -> {
            SmeltPickConfig.get().save();
            statusText = "✔ 已保存到 config/smeltpick.json";
            savedAt = System.currentTimeMillis();
        }).bounds(centerX - BTN_W / 2, rowY, thirdW, BTN_H).build());

        resetButton = this.addRenderableWidget(Button.builder(Component.literal("重置"), b -> {
            // 重置 = 用内置默认值生成一份新配置，并直接覆盖硬盘上的文件
            SmeltPickConfig.reset();
            refreshLabels();
            statusText = "✔ 已重置为默认配置（熔炉模式）";
            savedAt = System.currentTimeMillis();
        }).bounds(centerX - BTN_W / 2 + thirdW + 8, rowY, thirdW, BTN_H).build());

        doneButton = this.addRenderableWidget(Button.builder(Component.literal("完成"),
                b -> this.onClose())
                .bounds(centerX - BTN_W / 2 + (thirdW + 8) * 2, rowY, thirdW, BTN_H).build());

        refreshLabels();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);

        g.text(this.font, this.title, (this.width - this.font.width(this.title)) / 2,
                32, 0xFFFFFFFF, true);

        String desc = SmeltPickConfig.get().useBlastFurnace
                ? "只烧矿物/金属/石类，原木、仙人掌之类不会被误烧"
                : "范围最大，原木会变木炭；不想烧的方块加到 no_smelt 标签里";
        g.text(this.font, Component.literal(desc),
                (this.width - this.font.width(desc)) / 2, this.height / 2 - 26, 0xFF9AA3B2, false);

        String hint = "快捷键 G 打开（可在 选项 → 控制 → 按键绑定 修改）；配置文件：config/smeltpick.json";
        g.text(this.font, Component.literal(hint),
                (this.width - this.font.width(hint)) / 2, this.height - 24, 0xFF9AA3B2, false);

        if (!statusText.isEmpty() && System.currentTimeMillis() - savedAt < 2500L) {
            g.text(this.font, Component.literal(statusText),
                    (this.width - this.font.width(statusText)) / 2, this.height - 42, 0xFF7FE3A8, true);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        // 关界面时兜一次底，避免有改动没落盘
        SmeltPickConfig.get().save();
        super.onClose();
    }

    private void refreshLabels() {
        if (modeButton == null) {
            return;
        }
        boolean blast = SmeltPickConfig.get().useBlastFurnace;
        modeButton.setMessage(Component.literal("配方模式：" + (blast ? "高炉（Blasting）" : "熔炉（Smelting）")));
    }
}
