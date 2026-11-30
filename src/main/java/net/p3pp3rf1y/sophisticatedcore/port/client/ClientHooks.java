package net.p3pp3rf1y.sophisticatedcore.port.client;

import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.locale.Language;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

/**
 * The tooltip helpers of NeoForge ClientHooks. NeoForge's GatherComponents / font hooks have no Fabric
 * counterpart, so they do not fire; custom TooltipComponents are converted by Fabric's TooltipComponentCallback.
 */
public final class ClientHooks {
	private ClientHooks() {
	}

	public static Font getTooltipFont(ItemStack stack, Font fallbackFont) {
		return fallbackFont;
	}

	public static List<ClientTooltipComponent> gatherTooltipComponents(ItemStack stack, List<? extends FormattedText> textElements, int mouseX,
			int screenWidth, int screenHeight, Font fallbackFont) {
		return gatherTooltipComponents(stack, textElements, Optional.empty(), mouseX, screenWidth, screenHeight, fallbackFont);
	}

	public static List<ClientTooltipComponent> gatherTooltipComponents(ItemStack stack, List<? extends FormattedText> textElements,
			Optional<TooltipComponent> itemComponent, int mouseX, int screenWidth, int screenHeight, Font fallbackFont) {
		List<Either<FormattedText, TooltipComponent>> elements = textElements.stream()
				.map((Function<FormattedText, Either<FormattedText, TooltipComponent>>) Either::left)
				.collect(Collectors.toCollection(ArrayList::new));
		itemComponent.ifPresent(c -> elements.add(elements.isEmpty() ? 0 : 1, Either.right(c)));
		return gatherTooltipComponentsFromElements(stack, elements, mouseX, screenWidth, screenHeight, fallbackFont);
	}

	public static List<ClientTooltipComponent> gatherTooltipComponentsFromElements(ItemStack stack, List<Either<FormattedText, TooltipComponent>> elements,
			int mouseX, int screenWidth, int screenHeight, Font fallbackFont) {
		Font font = getTooltipFont(stack, fallbackFont);

		// text wrapping
		int tooltipTextWidth = elements.stream().mapToInt(either -> either.map(font::width, component -> 0)).max().orElse(0);

		boolean needsWrap = false;

		int tooltipX = mouseX + 12;
		if (tooltipX + tooltipTextWidth + 4 > screenWidth) {
			tooltipX = mouseX - 16 - tooltipTextWidth;
			if (tooltipX < 4) { // if the tooltip does not fit on the screen
				if (mouseX > screenWidth / 2) {
					tooltipTextWidth = mouseX - 12 - 8;
				} else {
					tooltipTextWidth = screenWidth - 16 - mouseX;
				}
				needsWrap = true;
			}
		}

		int tooltipTextWidthF = tooltipTextWidth;
		if (needsWrap) {
			return elements.stream().flatMap(either -> either.map(text -> splitLine(text, font, tooltipTextWidthF),
					component -> Stream.of(ClientTooltipComponent.create(component)))).toList();
		}
		return elements.stream().map(either -> either.map(
				text -> ClientTooltipComponent.create(text instanceof Component ? ((Component) text).getVisualOrderText() : Language.getInstance().getVisualOrder(text)),
				ClientTooltipComponent::create)).toList();
	}

	private static Stream<ClientTooltipComponent> splitLine(FormattedText text, Font font, int maxWidth) {
		if (text instanceof Component component && component.getString().isEmpty()) {
			return Stream.of(component.getVisualOrderText()).map(ClientTooltipComponent::create);
		}
		return font.split(text, maxWidth).stream().map(ClientTooltipComponent::create);
	}
}
