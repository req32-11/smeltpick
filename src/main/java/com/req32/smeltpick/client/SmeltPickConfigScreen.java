package com.req32.smeltpick.client;

import com.req32.smeltpick.config.SmeltPickConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * 设置界面：列表式，一行一个开关，右侧按钮点一下就切。
 *
 * <p>三行分别是 熔炼附魔（挖矿）/ 配方模式 / 火烧附魔（击杀），底下是保存、重置、完成。
 * 界面上的改动只在内存里，点保存（或直接关掉界面）才写进 config/smeltpick.json。</p>
 */
public class SmeltPickConfigScreen extends Screen {

    private static final int ROW_H = 34;
    private static final int BTN_W = 132;
    private static final int BTN_H = 20;
    private static final int PANEL_W = 360;

    private Button miningButton;
    private Button modeButton;
    private Button cookButton;
    private Button saveButton;
    private Button resetButton;
    private Button doneButton;

    private long statusAt = 0L;
    private String statusText = "";

    public SmeltPickConfigScreen() {
        super(Component.literal("熔炼附魔 · 设置"));
    }

    private int listTop() {
        return this.height / 2 - 72;
    }

    private int rowY(int index) {
        return listTop() + index * ROW_H;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int labelX = centerX - PANEL_W / 2;
        int btnX = labelX + PANEL_W - BTN_W;

        miningButton = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            SmeltPickConfig cfg = SmeltPickConfig.get();
            cfg.enableMiningSmelt = !cfg.enableMiningSmelt;
            refreshLabels();
        }).bounds(btnX, rowY(0) + 6, BTN_W, BTN_H).build());

        modeButton = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            SmeltPickConfig cfg = SmeltPickConfig.get();
            cfg.useBlastFurnace = !cfg.useBlastFurnace;
            refreshLabels();
        }).bounds(btnX, rowY(1) + 6, BTN_W, BTN_H).build());

        cookButton = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
            SmeltPickConfig cfg = SmeltPickConfig.get();
            cfg.enableCookKill = !cfg.enableCookKill;
            refreshLabels();
        }).bounds(btnX, rowY(2) + 6, BTN_W, BTN_H).build());

        int footY = rowY(3) + 16;
        int thirdW = 88;
        int gap = 8;
        int totalW = thirdW * 3 + gap * 2;
        int left = centerX - totalW / 2;

        saveButton = this.addRenderableWidget(Button.builder(Component.literal("保存"), b -> {
            SmeltPickConfig.get().save();
            statusText = "✔ 已保存到 config/smeltpick.json";
            statusAt = System.currentTimeMillis();
        }).bounds(left, footY, thirdW, BTN_H).build());

        resetButton = this.addRenderableWidget(Button.builder(Component.literal("重置"), b -> {
            // 重置 = 把内置默认值写成一份新配置，直接覆盖硬盘上的文件
            SmeltPickConfig.reset();
            refreshLabels();
            statusText = "✔ 已重置：熔炼开、火烧开、熔炉模式";
            statusAt = System.currentTimeMillis();
        }).bounds(left + thirdW + gap, footY, thirdW, BTN_H).build());

        doneButton = this.addRenderableWidget(Button.builder(Component.literal("完成"),
                b -> this.onClose())
                .bounds(left + (thirdW + gap) * 2, footY, thirdW, BTN_H).build());

        refreshLabels();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int labelX = centerX - PANEL_W / 2;

        g.text(this.font, this.title, (this.width - this.font.width(this.title)) / 2,
                28, 0xFFFFFFFF, true);

        SmeltPickConfig cfg = SmeltPickConfig.get();

        drawRow(g, labelX, rowY(0), "熔炼附魔（挖矿）",
                cfg.enableMiningSmelt
                        ? "挖矿石掉锭、挖圆石变石头；关掉后一律掉原物"
                        : "已关闭：挖矿掉原矿，原木不再变木炭");
        drawRow(g, labelX, rowY(1), "配方模式",
                cfg.useBlastFurnace
                        ? "高炉优先：只烧得出矿物的才烧，其余不动"
                        : "熔炉全量：范围最大，原木、仙人掌也会被烧");
        drawRow(g, labelX, rowY(2), "火烧附魔（击杀）",
                cfg.enableCookKill
                        ? "剑/斧近战砍死家畜，生肉直接变熟肉"
                        : "已关闭：砍死家畜仍掉生肉");

        String hint = "快捷键 G 打开（选项 → 控制 → 按键绑定 可改）    配置文件 config/smeltpick.json";
        Component hintComponent = Component.literal(hint);
        g.text(this.font, hintComponent,
                (this.width - this.font.width(hintComponent)) / 2,
                this.height - 22, 0xFF9AA3B2, false);

        if (!statusText.isEmpty() && System.currentTimeMillis() - statusAt < 2500L) {
            Component status = Component.literal(statusText);
            g.text(this.font, status,
                    (this.width - this.font.width(status)) / 2,
                    this.height - 40, 0xFF7FE3A8, true);
        }
    }

    private void drawRow(GuiGraphicsExtractor g, int labelX, int y, String label, String detail) {
        g.text(this.font, Component.literal(label), labelX, y + 2, 0xFFFFFFFF, true);
        g.text(this.font, Component.literal(detail), labelX, y + 14, 0xFF9AA3B2, false);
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
        if (miningButton == null) {
            return;
        }
        SmeltPickConfig cfg = SmeltPickConfig.get();
        miningButton.setMessage(toggleLabel(cfg.enableMiningSmelt));
        cookButton.setMessage(toggleLabel(cfg.enableCookKill));
        modeButton.setMessage(Component.literal(
                cfg.useBlastFurnace ? "高炉优先" : "熔炉全量"));
    }

    private static Component toggleLabel(boolean enabled) {
        return Component.literal(enabled ? "已启用 ✔" : "已关闭 ✘");
    }
}
