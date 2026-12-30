package com.github.arrivedbog593.borderlesswindow.config;

import com.github.arrivedbog593.borderlesswindow.distance.AlwaysDrawnList;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Text box for AlwaysDrawnList, one entry per line, opened from the
 * Distances options of both UIs. What is typed is checked as it is typed:
 * the line below the box says how much it matches and names the entries
 * that match nothing. Leaving saves, like everywhere else in the mod.
 */
public class AlwaysDrawnScreen extends Screen {

    private static final int BOX_WIDTH = 310;
    private static final int BOX_TOP = 60;
    /** Below the box: the matches, the unknown entries and Done. */
    private static final int BOTTOM_SPACE = 74;

    private static final int GRAY = 0xFFA0A0A0;
    private static final int RED = 0xFFFF5555;

    private final Screen parent;

    /** Kept outside the box: a resize builds a new one. */
    private String text = String.join("\n", AlwaysDrawnList.getEntries());

    private Component matched = CommonComponents.EMPTY;
    private List<FormattedCharSequence> unknown = List.of();

    public AlwaysDrawnScreen(Screen parent) {
        super(Component.translatable("borderlesswindow.options.always_drawn.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int boxWidth = Math.min(BOX_WIDTH, this.width - 20);
        MultiLineEditBox box = MultiLineEditBox.builder()
                .setX((this.width - boxWidth) / 2)
                .setY(BOX_TOP)
                .setPlaceholder(Component.literal("minecraft:ghast\ncreate:*"))
                .build(this.font, boxWidth, Math.max(30, this.height - BOX_TOP - BOTTOM_SPACE), this.title);
        box.setValue(this.text);
        box.setValueListener(this::onTextChanged);
        this.addRenderableWidget(box);
        this.setInitialFocus(box);

        this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_DONE, _ -> this.onClose())
                        .bounds(this.width / 2 - 100, this.height - 26, 200, 20)
                        .build());
        this.updateStatus();
    }

    private void onTextChanged(String newText) {
        this.text = newText;
        this.updateStatus();
    }

    private void updateStatus() {
        AlwaysDrawnList.Matches matches = AlwaysDrawnList.resolve(AlwaysDrawnList.parse(this.text));
        this.matched = Component.translatable("borderlesswindow.options.always_drawn.matches",
                matches.entities().size(), matches.blocks().size());
        // Two lines at most: that is all the room there is.
        this.unknown = matches.unknown().isEmpty() ? List.of()
                : this.font.split(Component.translatable("borderlesswindow.options.always_drawn.unknown",
                        String.join(", ", matches.unknown())), this.width - 20)
                .stream().limit(2).toList();
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        int center = this.width / 2;
        guiGraphics.centeredText(this.font, this.title, center, 12, 0xFFFFFFFF);
        int y = 28;
        for (FormattedCharSequence line : this.font.split(
                Component.translatable("borderlesswindow.options.always_drawn.help"), this.width - 20)) {
            guiGraphics.centeredText(this.font, line, center, y, GRAY);
            y += 10;
        }
        y = this.height - BOTTOM_SPACE + 6;
        guiGraphics.centeredText(this.font, this.matched, center, y, GRAY);
        for (FormattedCharSequence line : this.unknown) {
            y += 11;
            guiGraphics.centeredText(this.font, line, center, y, RED);
        }
    }

    @Override
    public void onClose() {
        AlwaysDrawnList.set(AlwaysDrawnList.parse(this.text));
        this.minecraft.gui.setScreen(this.parent);
    }
}
