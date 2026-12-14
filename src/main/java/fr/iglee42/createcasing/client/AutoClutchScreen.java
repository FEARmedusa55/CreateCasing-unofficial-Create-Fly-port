package fr.iglee42.createcasing.client;

import com.zurrtum.create.client.catnip.gui.AbstractSimiScreen;
import com.zurrtum.create.client.catnip.gui.element.GuiGameElement;
import com.zurrtum.create.client.catnip.gui.element.GuiGameElement.GuiItemRenderBuilder;
import com.zurrtum.create.client.catnip.gui.widget.ElementWidget;
import com.zurrtum.create.client.foundation.gui.AllIcons;
import com.zurrtum.create.client.foundation.gui.widget.IconButton;
import com.zurrtum.create.client.foundation.gui.widget.Label;
import com.zurrtum.create.client.foundation.gui.widget.ScrollInput;
import com.zurrtum.create.client.foundation.gui.widget.SelectionScrollInput;
import fr.iglee42.createcasing.CreateCasing;
import fr.iglee42.createcasing.block.AutoClutchBlockEntity;
import fr.iglee42.createcasing.block.ConfigureAutoClutchPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class AutoClutchScreen extends AbstractSimiScreen {
    private static final Identifier BACKGROUND = CreateCasing.asResource("textures/gui/automatic_clutch.png");
    private static final int WIDTH = 254;
    private static final int HEIGHT = 104;

    private final AutoClutchBlockEntity be;
    private GuiItemRenderBuilder renderedItem;
    private ScrollInput value;
    private ScrollInput mode;
    private ScrollInput operation;

    public AutoClutchScreen(AutoClutchBlockEntity be) {
        super(be.getBlockState().getBlock().getName());
        this.be = be;
    }

    private static MutableComponent text(String key) {
        return Component.translatable(CreateCasing.MODID + ".auto_clutch." + key);
    }

    private static <E extends Enum<E>> List<Component> options(String key, E[] values) {
        return Arrays.stream(values)
            .<Component>map(v -> text(key + "." + v.name().toLowerCase(Locale.ROOT))).toList();
    }

    @Override
    protected void init() {
        renderedItem = GuiGameElement.of(new ItemStack(be.getBlockState().getBlock())).scale(5);
        setWindowSize(WIDTH, HEIGHT);
        super.init();
        int x = guiLeft;
        int y = guiTop;

        Label modeLabel = new Label(x + 53, y + 29, Component.empty()).withShadow();
        mode = new SelectionScrollInput(x + 51, y + 25, 145, 18)
            .forOptions(options("mode", AutoClutchBlockEntity.Mode.values()))
            .titled(text("mode"))
            .writingTo(modeLabel)
            .setState(be.getMode().ordinal());

        Label operationLabel = new Label(x + 80, y + 52, Component.empty()).withShadow();
        operation = new SelectionScrollInput(x + 75, y + 48, 24, 18)
            .forOptions(options("operation", AutoClutchBlockEntity.Operation.values()))
            .titled(text("operation"))
            .format(i -> Component.literal(" " + AutoClutchBlockEntity.Operation.values()[i].symbol))
            .writingTo(operationLabel)
            .setState(be.getOperation().ordinal());

        Label valueLabel = new Label(x + 105, y + 52, Component.empty()).withShadow();
        value = new ScrollInput(x + 104, y + 48, 91, 18)
            .withRange(0, Integer.MAX_VALUE)
            .writingTo(valueLabel)
            .withStepFunction(c -> c.control ? c.shift ? 1024 : 512 : c.shift ? 128 : 1)
            .titled(text("configured_value"))
            .format(i -> Component.literal(String.format(Locale.ROOT, "%,d", i).replace(',', ' ')))
            .setState(be.getConfiguredValue());
        mode.onChanged();
        operation.onChanged();
        value.onChanged();

        addRenderableWidgets(modeLabel, mode, operationLabel, operation, valueLabel, value);
        IconButton confirm = new IconButton(x + WIDTH - 33, y + HEIGHT - 24, AllIcons.I_CONFIRM);
        confirm.withCallback(this::onClose);
        addRenderableWidget(confirm);
        addRenderableWidget(new ElementWidget(x + WIDTH + 6, y + HEIGHT - 56).showingElement(renderedItem));
    }

    @Override
    protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, guiLeft, guiTop, 0, 0, WIDTH, HEIGHT, 256, 256);
        graphics.text(font, title, guiLeft + (WIDTH - 8) / 2 - font.width(title) / 2, guiTop + 4, 0xFF592424, false);
    }

    @Override
    public void removed() {
        ClientPlayNetworking.send(new ConfigureAutoClutchPacket(be.getBlockPos(), value.getState(), mode.getState(),
            operation.getState()));
        renderedItem.clear();
    }
}
