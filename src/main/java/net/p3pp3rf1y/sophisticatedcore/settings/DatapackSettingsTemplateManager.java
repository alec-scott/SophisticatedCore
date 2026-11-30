package net.p3pp3rf1y.sophisticatedcore.settings;

import com.google.common.collect.Maps;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Pair;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.packs.resources.ResourceManager;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.p3pp3rf1y.sophisticatedcore.SophisticatedCore;
import net.p3pp3rf1y.sophisticatedcore.inventory.ContainerContents;
import org.apache.commons.io.IOUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class DatapackSettingsTemplateManager {
	private DatapackSettingsTemplateManager() {
	}

	private static final Map<String, Map<String, ContainerContents.SettingsData>> TEMPLATES = Maps.newHashMap();

	public static void putTemplate(String datapackName, String templateName, ContainerContents.SettingsData data) {
		templateName = templateName.replace('_', ' ');
		templateName = capitalizeFirstLetterOfEachWord(templateName);

		TEMPLATES.computeIfAbsent(datapackName, n -> Maps.newTreeMap()).put(templateName, data);
	}

	private static String capitalizeFirstLetterOfEachWord(String input) {
		String[] words = input.split("\\s+"); // Split the string by one or more spaces
		StringBuilder builder = new StringBuilder();

		for (String word : words) {
			if (!word.isEmpty()) {
				// Capitalize the first letter and add the rest of the word
				String capitalizedWord = word.substring(0, 1).toUpperCase() + word.substring(1);
				builder.append(capitalizedWord).append(" ");
			}
		}

		return builder.toString().trim(); // Trim the trailing space
	}

	public static Map<String, Map<String, ContainerContents.SettingsData>> getTemplates() {
		return TEMPLATES;
	}

	public static Optional<ContainerContents.SettingsData> getTemplateData(String datapackName, String templateName) {
		Map<String, ContainerContents.SettingsData> datapackTemplates = TEMPLATES.get(datapackName);
		if (datapackTemplates == null) {
			return Optional.empty();
		}

		return Optional.ofNullable(datapackTemplates.get(templateName));
	}

	@SuppressWarnings("java:S6548")
	public static class Loader implements PreparableReloadListener {
		public static final Identifier KEY = SophisticatedCore.getIdentifier("settings_templates");
		public static final Loader INSTANCE = new Loader();
		private static final String DIRECTORY = "sophisticated_settingstemplates";
		private static final String SUFFIX = ".snbt";
		private static final int PATH_SUFFIX_LENGTH = SUFFIX.length();

		private Loader() {
		}

		// stand-in for SimplePreparableReloadListener with the registry lookup of the reload (NeoForge ContextAwareReloadListener#getRegistryLookup)
		@Override
		public CompletableFuture<Void> reload(SharedState sharedState, Executor backgroundExecutor, PreparationBarrier barrier, Executor gameExecutor) {
			HolderLookup.Provider registryLookup = sharedState.get(ResourceLoader.REGISTRY_LOOKUP_KEY);
			ResourceManager resourceManager = sharedState.resourceManager();
			return CompletableFuture.supplyAsync(() -> prepare(resourceManager, registryLookup), backgroundExecutor).thenCompose(barrier::wait)
					.thenAcceptAsync(templates -> apply(templates), gameExecutor);
		}

		protected Map<Identifier, ContainerContents.SettingsData> prepare(ResourceManager resourceManager, HolderLookup.Provider registryLookup) {
			Map<Identifier, ContainerContents.SettingsData> map = Maps.newHashMap();
			int i = DIRECTORY.length() + 1;

			resourceManager.listResources(DIRECTORY, fileName -> fileName.getPath().endsWith(SUFFIX)).forEach((identifier, resource) -> {
				String s = identifier.getPath();
				Identifier identifierWithoutSuffix = Identifier.fromNamespaceAndPath(identifier.getNamespace(),
						s.substring(i, s.length() - PATH_SUFFIX_LENGTH));

				try (InputStream inputstream = resource.open();
						Reader reader = new BufferedReader(new InputStreamReader(inputstream, StandardCharsets.UTF_8))) {
					String fileContents = IOUtils.toString(reader);

					RegistryOps<Tag> ops = registryLookup.createSerializationContext(NbtOps.INSTANCE);
					Pair<ContainerContents.SettingsData, Tag> decodeResult = ContainerContents.SettingsData.CODEC
							.decode(ops, TagParser.parseCompoundFully(fileContents)).getOrThrow();
					if (map.put(identifierWithoutSuffix, decodeResult.getFirst()) != null) {
						throw new IllegalStateException("Duplicate data file ignored with ID " + identifierWithoutSuffix);
					}
				} catch (IllegalArgumentException | IllegalStateException | IOException | CommandSyntaxException ex) {
					SophisticatedCore.LOGGER.error("Couldn't parse data file {} from {}", identifierWithoutSuffix, identifier, ex);
				}
			});

			return map;
		}

		protected void apply(Map<Identifier, ContainerContents.SettingsData> templates) {
			templates.forEach((identifier, data) -> {
				String datapackName = identifier.getNamespace();
				String templateName = identifier.getPath().substring(identifier.getPath().lastIndexOf('/') + 1);
				putTemplate(datapackName, templateName, data);
			});
		}
	}
}
